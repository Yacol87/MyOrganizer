package main.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import persistance.InMemoryNoteRepository;
import repository.NoteRepository;

@Configuration
public class RepositoryConfig {
    @Bean
    public NoteRepository noteRepository() {
        return new InMemoryNoteRepository();
    }
}
