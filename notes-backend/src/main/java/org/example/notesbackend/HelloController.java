package org.example.notesbackend;

import org.example.notesbackend.model.Note;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/anyNotes")
    public Note[] getAnyNotes(){
        return new Note[0];
    }

    @GetMapping("/hello")
    public String sayHello(){
        return "hello";
    }

}
