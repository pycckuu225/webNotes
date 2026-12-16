package org.example.notesbackend.repository;

import java.util.List;
import java.util.Optional;
import org.example.notesbackend.model.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TagRepository {
    private final JdbcTemplate jdbc;

    public TagRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Tag> list() {
        return jdbc.query("SELECT id, name FROM tags ORDER BY name",
                (row, i) -> new Tag(row.getLong("id"), row.getString("name")));
    }

    public Optional<Tag> lock(long id) {
        return jdbc.query("SELECT name FROM tags WHERE id = ? FOR UPDATE",
                (row, i) -> new Tag(id, row.getString("name")), id).stream().findFirst();
    }

    public Tag create(String name) {
        Long id = jdbc.queryForObject("SELECT id FROM FINAL TABLE (INSERT INTO tags(name) VALUES (?))", Long.class, name);
        return new Tag(id, name);
    }

    public boolean rename(long id, String name) {
        return jdbc.update("UPDATE tags SET name = ? WHERE id = ?", name, id) > 0;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM tags WHERE id = ?", id) > 0;
    }
}
