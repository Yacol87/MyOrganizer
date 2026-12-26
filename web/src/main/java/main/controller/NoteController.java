package main.controller;

import Constants.NoteType;
import entities.Note;
import main.requests.CreateNoteRequest;
import org.springframework.web.bind.annotation.*;
import repository.NoteRepository;

import java.util.ArrayList;
import java.util.List;

@RestController
public class NoteController {

    private final NoteRepository noteRepository;

    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }


    @PostMapping("/notes")
    public List<Note> createNote(@RequestBody CreateNoteRequest requestNote) {
        Note note = new Note(requestNote.noteContent, requestNote.noteType, null);
        noteRepository.createNote(note);
        return noteRepository.getAllNotes();
    }

    @GetMapping("/notes")
    public List<Note> getNote() {
        return noteRepository.getAllNotes();
    }

    @DeleteMapping("/notes")
    public void deleteNote(@RequestBody Note note) {
        noteRepository.deleteNotes();
    }
}
