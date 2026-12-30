package main.requests;

import Constants.NoteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateNoteRequest {
    @NotBlank
    public String noteContent;
    @NotNull
    public NoteType noteType;
}
