import React, { useState, useEffect, useCallback } from 'react';
import ReactMarkdown from 'react-markdown';
import SearchBar from './components/SearchBar.js';
import ThemeToggle from './components/ThemeToggle.js';
import { saveTheme, loadTheme } from './utils/localStorage.js';
import AuthForm from './components/AuthForm.js';
import './App.css';

const API_URL = process.env.NODE_ENV === 'development' ? 'http://127.0.0.1:8080' : '';
const NOTES_PATH = '/notes';

function basicAuthorization(username, password) {
  const bytes = new TextEncoder().encode(username + ':' + password);
  return 'Basic ' + btoa(Array.from(bytes, byte => String.fromCharCode(byte)).join(''));
}

async function authRequest(path, authorization, options = {}) {
  try {
    return await fetch(API_URL + path, {
      ...options,
      credentials: 'omit',
      headers: { ...options.headers, Authorization: authorization }
    });
  } catch {
    throw new Error('Could not connect to Spring on port 8080.');
  }
}

function App() {
  const [authorization, setAuthorization] = useState(null);
  const [changingPassword, setChangingPassword] = useState(false);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', loadTheme());
  }, []);

  const signOut = useCallback((message) => {
    setNotice(message);
    setChangingPassword(false);
    setAuthorization(null);
  }, []);

  const signIn = async (username, password) => {
    const header = basicAuthorization(username, password);
    const response = await authRequest('/auth/login', header);
    if (response.status === 401) throw new Error('Incorrect username or password.');
    if (!response.ok) throw new Error('Could not sign in.');
    setAuthorization(header);
    setNotice('');
  };

  const changePassword = async (currentPassword, newPassword) => {
    const response = await authRequest('/auth/password', authorization, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ currentPassword, newPassword })
    });
    if (response.status === 401) {
      signOut('Sign in again to continue.');
      return;
    }
    if (response.status === 403) throw new Error('The current password is incorrect.');
    if (response.status === 400) throw new Error('Enter a nonblank new password of up to 128 characters.');
    if (!response.ok) throw new Error('Could not change the password.');
    signOut('Password changed. Sign in with your new password.');
  };

  if (!authorization) {
    return <AuthForm key="login" onSubmit={signIn} notice={notice} />;
  }

  return (
    <>
      <div hidden={changingPassword}>
        <NotesApp authorization={authorization} onSignOut={signOut}
          onChangePassword={() => setChangingPassword(true)} />
      </div>
      {changingPassword && (
        <AuthForm key="password" changePassword onSubmit={changePassword}
          onCancel={() => setChangingPassword(false)} />
      )}
    </>
  );
}

function NotesApp({ authorization, onSignOut, onChangePassword }) {
  const [notes, setNotes] = useState([]);
  const [markdown, setMarkdown] = useState('# Welcome to Notes App\nType your Markdown here...');
  const [tags, setTags] = useState([]);
  const [tagId, setTagId] = useState('');
  const [filterId, setFilterId] = useState('');
  const [tagAction, setTagAction] = useState('');
  const [tagName, setTagName] = useState('');
  const [tagError, setTagError] = useState('');
  const [savingTag, setSavingTag] = useState(false);
  const selectedTag = tags.find(tag => String(tag.id) === tagId);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedNoteId, setSelectedNoteId] = useState(null);
  const [theme, setTheme] = useState('light');
  const [loadError, setLoadError] = useState(false);

  const loadNotes = useCallback(async () => {
    try {
      const [response, tagResponse] = await Promise.all([
        authRequest(NOTES_PATH, authorization),
        authRequest('/tags', authorization)
      ]);
      if (response.status === 401 || tagResponse.status === 401) {
        onSignOut('Sign in again to continue.');
        return;
      }
      if (!response.ok || !tagResponse.ok) throw new Error('Failed to fetch notes or tags');
      setTags(await tagResponse.json());
      setNotes(await response.json());
      setLoadError(false);
    } catch (error) {
      console.error('Error loading notes from server:', error);
      setLoadError(true);
    }
  }, [authorization, onSignOut]);

  useEffect(() => {
    const savedTheme = loadTheme();
    setTheme(savedTheme);
    document.documentElement.setAttribute('data-theme', savedTheme);
    loadNotes();
  }, [loadNotes]);

  const startTagAction = action => {
    setTagAction(action);
    setTagName(action === 'rename' ? selectedTag.name : '');
    setTagError('');
  };

  const submitTag = async event => {
    event.preventDefault();
    const deleting = tagAction === 'delete';
    const creating = tagAction === 'create';
    if (!deleting && !tagName.trim()) {
      setTagError('Enter a tag name.');
      return;
    }
    setSavingTag(true);
    try {
      const response = await authRequest(creating ? '/tags' : '/tags/' + tagId, authorization, {
        method: creating ? 'POST' : deleting ? 'DELETE' : 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: deleting ? undefined : JSON.stringify({ name: tagName.trim() })
      });
      if (response.status === 401) return onSignOut('Sign in again to continue.');
      if (response.status === 409) {
        setTagError(deleting ? 'This tag is in use. Reassign its notes first.' : 'This tag already exists.');
        return;
      }
      if (!response.ok) throw new Error('Could not update tags.');
      if (deleting) {
        setTags(items => items.filter(item => String(item.id) !== tagId));
        setTagId('');
        if (filterId === tagId) setFilterId('');
      } else {
        const saved = await response.json();
        setTags(items => [...items.filter(item => item.id !== saved.id), saved]
          .sort((a, b) => a.name.localeCompare(b.name)));
        setTagId(String(saved.id));
        setNotes(items => items.map(note => note.tag.id === saved.id ? { ...note, tag: saved } : note));
      }
      startTagAction('');
    } catch (error) {
      setTagError(error.message);
    } finally {
      setSavingTag(false);
    }
  };

  const saveNote = async () => {
    if (!selectedTag) return alert('Choose or create a tag first.');
    if (!markdown.trim()) {
      alert('Please write something before saving!');
      return;
    }

    const editing = selectedNoteId !== null;
    try {
      const response = await authRequest(editing ? `${NOTES_PATH}/${selectedNoteId}` : NOTES_PATH, authorization, {
        method: editing ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ markdown, tagId: selectedTag.id }),
      });
      if (response.status === 401) {
        onSignOut('Sign in again to continue.');
        return;
      }
      if (!response.ok) throw new Error(`Save failed: ${response.status}`);

      const savedNote = await response.json();
      setNotes(currentNotes => editing
        ? currentNotes.map(note => note.id === savedNote.id ? savedNote : note)
        : [...currentNotes, savedNote]);
      setSelectedNoteId(savedNote.id);
      if (filterId && filterId !== tagId) setFilterId('');
      if (loadError) {
        await loadNotes();
      }
      alert('✓ Note saved successfully!');
    } catch (error) {
      console.error('Error saving note:', error);
      alert('Could not save this note. Check that the Spring server is running.');
    }
  };

  const deleteNote = async (id) => {
    if (!window.confirm('Are you sure you want to delete this note?')) {
      return;
    }

    try {
      const response = await authRequest(`${NOTES_PATH}/${id}`, authorization, {
        method: 'DELETE',
      });
      if (response.status === 401) {
        onSignOut('Sign in again to continue.');
        return;
      }
      if (!response.ok) throw new Error(`Delete failed: ${response.status}`);
      setNotes(currentNotes => currentNotes.filter(note => note.id !== id));
      if (selectedNoteId === id) {
        resetEditor();
      }
    } catch (error) {
      console.error('Error deleting note:', error);
      alert('Could not delete this note. Check that the Spring server is running.');
    }
  };

  const selectNote = (note) => {
    setMarkdown(note.markdown);
    setTagId(String(note.tag.id));
    startTagAction('');
    setSelectedNoteId(note.id);
  };

  const resetEditor = () => {
    setMarkdown('# New Note\nType here...');
    setTagId(filterId);
    startTagAction('');
    setSelectedNoteId(null);
  };

  const exportNotes = () => {
    const dataStr = JSON.stringify(notes, null, 2);
    const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr);
    const exportFileDefaultName = `notes-export-${new Date().toISOString().split('T')[0]}.json`;
    const linkElement = document.createElement('a');
    linkElement.setAttribute('href', dataUri);
    linkElement.setAttribute('download', exportFileDefaultName);
    linkElement.click();
  };

  const toggleTheme = () => {
    const newTheme = theme === 'light' ? 'dark' : 'light';
    setTheme(newTheme);
    saveTheme(newTheme);
    document.documentElement.setAttribute('data-theme', newTheme);
  };

  const filteredNotes = notes.filter(note =>
    (!filterId || String(note.tag.id) === filterId) &&
    (note.markdown.toLowerCase().includes(searchTerm.toLowerCase()) ||
    note.tag.name.toLowerCase().includes(searchTerm.toLowerCase()))
  );

  return (
    <div className="app" data-theme={theme}>
      <ThemeToggle theme={theme} onToggle={toggleTheme} />
      
      <div className="sidebar">
        <div className="sidebar-header">
          <h2>📝 Notes ({notes.length})</h2>
        </div>
        
        <SearchBar searchTerm={searchTerm} onSearchChange={setSearchTerm} />
        
        <select className="tag-input" aria-label="Filter by tag" value={filterId}
          onChange={event => setFilterId(event.target.value)}>
          <option value="">All tags</option>
          {tags.map(tag => <option key={tag.id} value={tag.id}>{tag.name}</option>)}
        </select>
        <div className="action-buttons">
          <button onClick={resetEditor} className="btn btn-new">+ New Note</button>
          <button onClick={exportNotes} className="btn btn-export">📥 Export</button>
        </div>

        <div className="action-buttons">
          <button onClick={onChangePassword} className="btn btn-export">Change password</button>
          <button onClick={() => onSignOut('')} className="btn btn-export">Sign out</button>
        </div>

        <div className="notes-list">
          {loadError ? (
            <div className="no-notes" role="status">
              <p>Could not load notes. Start the Spring server on port 8080.</p>
              <button onClick={loadNotes} className="btn btn-export">Retry</button>
            </div>
          ) : filteredNotes.length === 0 ? (
            <p className="no-notes">No notes found. {searchTerm ? 'Try a different search.' : 'Create your first note!'}</p>
          ) : (
            filteredNotes.map(note => (
              <div 
                key={note.id} 
                className={`note-item ${selectedNoteId === note.id ? 'selected' : ''}`}
                onClick={() => selectNote(note)}
              >
                <h4>{note.markdown.split('\n')[0].replace('#', '').trim() || 'Untitled'}</h4>
                {note.tag && <span className="note-tag">🏷️ {note.tag.name}</span>}
                <small className="note-timestamp">{new Date(note.timestamp).toLocaleString()}</small>
                <button 
                  onClick={(e) => { e.stopPropagation(); deleteNote(note.id); }} 
                  className="btn-delete"
                  aria-label="Delete note"
                >
                  🗑️
                </button>
              </div>
            ))
          )}
        </div>
      </div>

      <div className="main-content">
        <div className="editor-section">
          <h3>✏️ Editor</h3>
          <textarea
            className="markdown-editor"
            value={markdown}
            onChange={(e) => setMarkdown(e.target.value)}
            placeholder="Type your Markdown here..."
          />
          <div className="tag-tools">
            <label htmlFor="note-tag">Tag (required)</label>
            <select id="note-tag" required className="tag-input" value={tagId} disabled={!!tagAction}
              onChange={event => setTagId(event.target.value)}>
              <option value="" disabled>Choose a tag</option>
              {tags.map(tag => <option key={tag.id} value={tag.id}>{tag.name}</option>)}
            </select>
            {tagAction ? (
              <form onSubmit={submitTag}>
                {tagAction === 'delete' ? <p>Delete “{selectedTag?.name}”?</p> : (
                  <input autoFocus required maxLength={100} className="tag-input" aria-label="Tag name"
                    placeholder="Tag name" value={tagName} onChange={event => setTagName(event.target.value)} />
                )}
                {tagError && <p role="alert">{tagError}</p>}
                <div className="tag-actions">
                  <button disabled={savingTag} className="btn btn-new" type="submit">
                    {{ create: 'Create tag', rename: 'Rename for all notes', delete: 'Delete tag' }[tagAction]}
                  </button>
                  <button disabled={savingTag} className="btn btn-export" type="button" onClick={() => startTagAction('')}>Cancel</button>
                </div>
              </form>
            ) : (
              <div className="tag-actions">
                <button className="btn btn-export" onClick={() => startTagAction('create')}>+ New tag</button>
                {selectedTag && <>
                  <button className="btn btn-export" onClick={() => startTagAction('rename')}>Rename</button>
                  <button className="btn btn-export" onClick={() => startTagAction('delete')}>Delete tag</button>
                </>}
              </div>
            )}
          </div>
          <button disabled={!selectedTag || !!tagAction || savingTag} onClick={saveNote} className="btn btn-save">💾 Save Note</button>
        </div>

        <div className="preview-section">
          <h3>👁️ Preview</h3>
          <div className="markdown-preview">
            <ReactMarkdown>{markdown}</ReactMarkdown>
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
