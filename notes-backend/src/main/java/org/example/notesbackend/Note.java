package org.example.notesbackend;

import java.util.Date;

public class Note {

    public int id;
    public String markdown;
    public String tag;
    public Date timestamp;

    public Note(int id, String markdown, String tag, Date timestamp) {
        this.id = id;
        this.markdown = markdown;
        this.tag = tag;
        this.timestamp = timestamp;
    }
}
