package org.example.notesbackend;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/notes")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class NotesController {

    private final NotesRepository notes;

    public NotesController(NotesRepository notes) {
        this.notes = notes;
    }

    @GetMapping
    public List<Note> list() {
        return notes.list();
    }

    @GetMapping("/{id}")
    public Note get(@PathVariable long id) {
        return notes.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Note> create(@RequestBody NoteInput input) {
        validate(input);
        Note note = notes.create(input.markdown(), input.tag());
        return ResponseEntity.created(URI.create("/notes/" + note.id())).body(note);
    }

    @PutMapping("/{id}")
    public Note update(@PathVariable long id, @RequestBody NoteInput input) {
        validate(input);
        return notes.update(id, input.markdown(), input.tag())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!notes.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private void validate(NoteInput input) {
        if (input.markdown() == null || input.markdown().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Markdown is required");
        }
    }

    public record NoteInput(String markdown, String tag) {
        public NoteInput {
            tag = tag == null ? "" : tag;
        }
    }
}
