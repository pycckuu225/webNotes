package org.example.notesbackend.service;

import java.util.List;
import org.example.notesbackend.dto.NoteRequest;
import org.example.notesbackend.model.Note;
import org.example.notesbackend.repository.NotesRepository;
import org.example.notesbackend.repository.TagRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NoteService {
    private final NotesRepository notes;
    private final TagRepository tags;

    public NoteService(NotesRepository notes, TagRepository tags) {
        this.notes = notes;
        this.tags = tags;
    }

    public List<Note> list() {
        return notes.list();
    }

    public Note get(long id) {
        return notes.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void validate(NoteRequest input) {
        if (input.markdown() == null || input.markdown().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Markdown is required");
        if (input.tagId() == null || tags.lock(input.tagId()).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select an existing tag");
    }

    @Transactional
    public Note create(NoteRequest input) {
        validate(input);
        return notes.create(input.markdown(), input.tagId());
    }

    @Transactional
    public Note update(long id, NoteRequest input) {
        validate(input);
        return notes.update(id, input.markdown(), input.tagId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public void delete(long id) {
        if (!notes.delete(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
