package org.example.notesbackend;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class TagMigration {
    TagMigration(JdbcTemplate jdbc) {
        migrate(jdbc);
    }

    static void migrate(JdbcTemplate jdbc) {
        if (jdbc.queryForObject("""
                SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = 'NOTES' AND COLUMN_NAME = 'TAG'
                """, Integer.class) == 0) return;

        // H2 commits DDL separately. Keep the original column until every row is verified.
        if (jdbc.queryForObject("SELECT DATABASE_PATH()", String.class) != null) {
            jdbc.execute("SCRIPT TO 'data/pre-tags-" + UUID.randomUUID() + ".sql'");
        }
        jdbc.execute("ALTER TABLE notes ADD COLUMN IF NOT EXISTS tag_id BIGINT");
        jdbc.update("""
                INSERT INTO tags(name)
                SELECT DISTINCT COALESCE(NULLIF(TRIM(tag), ''), 'Без категории') FROM notes n
                WHERE NOT EXISTS (SELECT 1 FROM tags t
                    WHERE t.name = COALESCE(NULLIF(TRIM(n.tag), ''), 'Без категории'))
                """);
        jdbc.update("""
                UPDATE notes n SET tag_id = (SELECT id FROM tags t
                    WHERE t.name = COALESCE(NULLIF(TRIM(n.tag), ''), 'Без категории'))
                """);
        if (jdbc.queryForObject("""
                SELECT COUNT(*) FROM notes n LEFT JOIN tags t ON t.id = n.tag_id
                WHERE t.id IS NULL OR t.name <> COALESCE(NULLIF(TRIM(n.tag), ''), 'Без категории')
                """, Integer.class) != 0) {
            throw new IllegalStateException("Tag migration failed validation");
        }
        jdbc.execute("ALTER TABLE notes ALTER COLUMN tag_id SET NOT NULL");
        jdbc.execute("ALTER TABLE notes ADD CONSTRAINT IF NOT EXISTS fk_notes_tags FOREIGN KEY(tag_id) REFERENCES tags(id) ON DELETE RESTRICT");
        jdbc.execute("ALTER TABLE notes DROP COLUMN tag");
    }
}
