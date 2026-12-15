package org.example.notesbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:notes-test",
        "notes.auth.file=./target/test-data/admin-password"
})
class NotesBackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
