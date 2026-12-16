package org.example.notesbackend.controller;

import java.net.URI;
import java.util.List;
import org.example.notesbackend.dto.NoteRequest;
import org.example.notesbackend.dto.NoteResponse;
import org.example.notesbackend.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notes")
public class NotesController {
    private final NoteService service;

    public NotesController(NoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<NoteResponse> list() {
        return service.list().stream().map(NoteResponse::from).toList();
    }

    @GetMapping("/{id}")
    public NoteResponse get(@PathVariable long id) {
        return NoteResponse.from(service.get(id));
    }

    @PostMapping
    public ResponseEntity<NoteResponse> create(@RequestBody NoteRequest input) {
        NoteResponse result = NoteResponse.from(service.create(input));
        return ResponseEntity.created(URI.create("/notes/" + result.id())).body(result);
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable long id, @RequestBody NoteRequest input) {
        return NoteResponse.from(service.update(id, input));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
