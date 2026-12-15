package org.example.notesbackend;

import java.time.Instant;

public record Note(long id, String markdown, String tag, Instant timestamp) {}
