import React, { useState } from 'react';

export default function AuthForm({ changePassword = false, onSubmit, onCancel, notice }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);
  const title = changePassword ? 'Change password' : 'Sign in';

  const submit = async (event) => {
    event.preventDefault();
    if (pending) return;
    if (changePassword && newPassword !== confirmation) {
      setError('The new passwords do not match.');
      return;
    }
    setPending(true);
    setError('');
    try {
      await onSubmit(changePassword ? password : username, changePassword ? newPassword : password);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setPending(false);
    }
  };

  return (
    <main className="auth-page">
      <form className="auth-form" onSubmit={submit}>
        <h1>{title}</h1>
        {notice && <p role="status">{notice}</p>}
        {!changePassword && (
          <label>
            Username
            <input autoComplete="username" required value={username}
              onChange={event => setUsername(event.target.value)} />
          </label>
        )}
        <label>
          {changePassword ? 'Current password' : 'Password'}
          <input type="password" autoComplete="current-password" required maxLength={128}
            value={password} onChange={event => setPassword(event.target.value)} />
        </label>
        {changePassword && (
          <>
            <label>
              New password
              <input type="password" autoComplete="new-password" required maxLength={128}
                value={newPassword} onChange={event => setNewPassword(event.target.value)} />
            </label>
            <label>
              Confirm new password
              <input type="password" autoComplete="new-password" required maxLength={128}
                value={confirmation} onChange={event => setConfirmation(event.target.value)} />
            </label>
          </>
        )}
        {error && <p role="alert">{error}</p>}
        <div className="auth-actions">
          <button type="submit" className="btn btn-new" disabled={pending}>{title}</button>
          {onCancel && <button type="button" className="btn btn-export" disabled={pending} onClick={onCancel}>Cancel</button>}
        </div>
      </form>
    </main>
  );
}
