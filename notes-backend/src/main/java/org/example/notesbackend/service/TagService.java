package org.example.notesbackend.service;

import java.util.List;
import org.example.notesbackend.model.Tag;
import org.example.notesbackend.repository.TagRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TagService {
    private final TagRepository tags;

    public TagService(TagRepository tags) {
        this.tags = tags;
    }

    public List<Tag> list() {
        return tags.list();
    }

    private String validate(String name) {
        if (name == null || name.isBlank() || name.strip().length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag must contain 1 to 100 characters");
        return name.strip();
    }

    public Tag create(String name) {
        try {
            return tags.create(validate(name));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists");
        }
    }

    public Tag rename(long id, String name) {
        String value = validate(name);
        try {
            if (!tags.rename(id, value)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            return new Tag(id, value);
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists");
        }
    }

    public void delete(long id) {
        try {
            if (!tags.delete(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag is in use");
        }
    }
}
