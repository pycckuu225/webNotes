package org.example.notesbackend.controller;

import java.net.URI;
import java.util.List;
import org.example.notesbackend.dto.TagRequest;
import org.example.notesbackend.model.Tag;
import org.example.notesbackend.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tags")
public class TagController {
    private final TagService service;

    public TagController(TagService service) {
        this.service = service;
    }

    @GetMapping
    public List<Tag> list() {
        return service.list();
    }

    @PostMapping
    public ResponseEntity<Tag> create(@RequestBody TagRequest input) {
        Tag result = service.create(input.name());
        return ResponseEntity.created(URI.create("/tags/" + result.id())).body(result);
    }

    @PutMapping("/{id}")
    public Tag update(@PathVariable long id, @RequestBody TagRequest input) {
        return service.rename(id, input.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
