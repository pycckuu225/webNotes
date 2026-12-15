package org.example.notesbackend;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class NotesRepository {

    private static final RowMapper<Note> NOTE_MAPPER = (row, index) -> new Note(
            row.getLong("id"),
            row.getString("markdown"),
            row.getString("tag"),
            row.getObject("created_at", OffsetDateTime.class).toInstant());

    private final JdbcTemplate jdbc;

    public NotesRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Note> list() {
        return jdbc.query("SELECT id, markdown, tag, created_at FROM notes ORDER BY id", NOTE_MAPPER);
    }

    public Optional<Note> find(long id) {
        return jdbc.query("SELECT id, markdown, tag, created_at FROM notes WHERE id = ?", NOTE_MAPPER, id)
                .stream().findFirst();
    }

    @Transactional
    public Note create(String markdown, String tag) {
        var key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO notes (markdown, tag, created_at) VALUES (?, ?, ?)", new String[]{"ID"});
            statement.setString(1, markdown);
            statement.setString(2, tag);
            statement.setObject(3, OffsetDateTime.now(ZoneOffset.UTC));
            return statement;
        }, key);
        return find(Objects.requireNonNull(key.getKey()).longValue()).orElseThrow();
    }

    @Transactional
    public Optional<Note> update(long id, String markdown, String tag) {
        int updated = jdbc.update("UPDATE notes SET markdown = ?, tag = ? WHERE id = ?", markdown, tag, id);
        return updated == 0 ? Optional.empty() : find(id);
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM notes WHERE id = ?", id) > 0;
    }
}
