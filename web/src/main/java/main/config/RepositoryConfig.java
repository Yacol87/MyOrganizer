package main.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import persistance.GoogleSheetsNoteRepository;
import repository.NoteRepository;


@Configuration
public class RepositoryConfig {
    @Bean
    public NoteRepository noteRepository(@Value("${SPREADSHEET_ID}") String spreadsheetId) {
        return new GoogleSheetsNoteRepository(spreadsheetId);
    }
}
