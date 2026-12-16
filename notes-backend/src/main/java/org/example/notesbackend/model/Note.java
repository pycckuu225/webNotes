package org.example.notesbackend.model;

import java.time.Instant;

public record Note(long id, String markdown, Tag tag, Instant timestamp) {}
