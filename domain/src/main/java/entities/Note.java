package entities;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Note {

    private String id = UUID.randomUUID().toString();
    private String note;
    private User user;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Note(String note, User user) {
        this.note = note;
        this.user = user;
    }
}
