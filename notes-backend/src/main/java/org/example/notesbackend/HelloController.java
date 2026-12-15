package org.example.notesbackend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
public class HelloController {

    private final Map<Integer, Note> notes = new LinkedHashMap<>();

    public record Something(int id,String name) {}

    @GetMapping("/notes")
    public List<Note> getNotes(){
        List<Note> a = new ArrayList<>();
        for (Note note : notes.values()){
            a.add(note);
        }
        return a;
    }

    @GetMapping("/anyNotes")
    public Note[] getAnyNotes(){
        return new Note[0];
    }

    @GetMapping("/hello")
    public String sayHello(){
        return "hello";
    }

}
