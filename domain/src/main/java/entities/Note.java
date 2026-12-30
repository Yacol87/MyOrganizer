package entities;

import Constants.NoteType;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Data
public class Note {

    private String id = UUID.randomUUID().toString();
    private String noteContent;
    private User user;
    private NoteType noteType;
    private LocalDateTime createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

    public Note(String noteContent, NoteType noteType, User user) {
        this.noteContent = noteContent;
        this.user = user;
        this.noteType = noteType;
    }
}
