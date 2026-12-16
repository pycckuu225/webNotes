package org.example.notesbackend.dto;

public record NoteRequest(String markdown, Long tagId) {}
