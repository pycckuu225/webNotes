package org.example.notesbackend.dto;

import java.time.Instant;
import org.example.notesbackend.model.Note;
import org.example.notesbackend.model.Tag;

public record NoteResponse(long id, String markdown, Tag tag, Instant timestamp) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.id(), note.markdown(), note.tag(), note.timestamp());
    }
}
