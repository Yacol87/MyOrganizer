package main.controller;

import entities.Note;
import jakarta.validation.Valid;
import main.requests.CreateNoteRequest;
import main.requests.UpdateNoteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import repository.NoteRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/notes")
public class NoteController {

    private final NoteRepository noteRepository;

    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    // @Valid checks the rules in CreateNoteRequest and answers 400 if they are broken
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Note createNote(@Valid @RequestBody CreateNoteRequest request) {
        Note note = new Note(request.noteContent, request.noteType, null);
        return noteRepository.createNote(note);
    }

    @GetMapping
    public List<Note> getNotes() {
        return noteRepository.getAllNotes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNote(@PathVariable String id) {
        Optional<Note> note = noteRepository.findNote(id);
        if (note.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(note.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable String id,
                                           @Valid @RequestBody UpdateNoteRequest request) {
        Optional<Note> found = noteRepository.findNote(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Note note = found.get();
        note.setNoteContent(request.noteContent);
        note.setNoteType(request.noteType);

        // someone may have deleted the row in the sheet in the meantime
        if (!noteRepository.updateNote(note)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(note);
    }

    //ResponseEntity<Void> because delete don't return body. It either succeeds deletion 204 or didn't find note - 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        return noteRepository.deleteNote(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
