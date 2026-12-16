package org.example.notesbackend.repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.example.notesbackend.model.Note;
import org.example.notesbackend.model.Tag;

@Repository
public class NotesRepository {

    private static final String SELECT = """
            SELECT n.id, n.markdown, n.created_at, n.tag_id, t.name
            FROM notes n JOIN tags t ON t.id = n.tag_id
            """;
    private static final RowMapper<Note> NOTE_MAPPER = (row, index) -> new Note(
            row.getLong("id"),
            row.getString("markdown"),
            new Tag(row.getLong("tag_id"), row.getString("name")),
            row.getObject("created_at", OffsetDateTime.class).toInstant());

    private final JdbcTemplate jdbc;

    public NotesRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Note> list() {
        return jdbc.query(SELECT + " ORDER BY n.id", NOTE_MAPPER);
    }

    public Optional<Note> find(long id) {
        return jdbc.query(SELECT + " WHERE n.id = ?", NOTE_MAPPER, id)
                .stream().findFirst();
    }

    public Note create(String markdown, long tagId) {
        var key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO notes (markdown, tag_id, created_at) VALUES (?, ?, ?)", new String[]{"ID"});
            statement.setString(1, markdown);
            statement.setLong(2, tagId);
            statement.setObject(3, OffsetDateTime.now(ZoneOffset.UTC));
            return statement;
        }, key);
        return find(Objects.requireNonNull(key.getKey()).longValue()).orElseThrow();
    }

    public Optional<Note> update(long id, String markdown, long tagId) {
        int updated = jdbc.update("UPDATE notes SET markdown = ?, tag_id = ? WHERE id = ?", markdown, tagId, id);
        return updated == 0 ? Optional.empty() : find(id);
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM notes WHERE id = ?", id) > 0;
    }
}
