package persistance;

import entities.Note;
import repository.NoteRepository;

import java.util.ArrayList;
import java.util.List;

public class InMemoryNoteRepository implements NoteRepository {

    private final List<Note> notes = new ArrayList<>();

    @Override
    public Note createNote(Note note) {
        notes.add(note);
        return note;
    }
    @Override
    public List<Note> getAllNotes() {
        return notes;}

    @Override
    public void deleteNotes(){
        notes.clear();
    }
}
