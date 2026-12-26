package repository;

import entities.Note;

import java.util.List;

public interface NoteRepository {

    public Note createNote(Note note);

    public List<Note> getAllNotes();

    public void deleteNotes();
}
