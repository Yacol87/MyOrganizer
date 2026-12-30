package repository;

import entities.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository {

    Note createNote(Note note);

    List<Note> getAllNotes();

    // Optional is empty when there is no note with this id
    Optional<Note> findNote(String id);

    // Saves the content and type of an existing note; false = no such note
    boolean updateNote(Note note);

    // false = no such note
    boolean deleteNote(String id);
}
