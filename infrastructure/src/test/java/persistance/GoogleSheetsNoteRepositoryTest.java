package persistance;

import Constants.NoteType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GoogleSheetsNoteRepositoryTest {

    @Test
    void parseTypeReadsKnownType() {
        assertEquals(NoteType.EVENT, GoogleSheetsNoteRepository.parseType("EVENT"));
    }

    @Test
    void parseTypeIgnoresUpperAndLowerCase() {
        assertEquals(NoteType.SHOPPING, GoogleSheetsNoteRepository.parseType("shopping"));
    }

    @Test
    void parseTypeUsesNoteWhenEmpty() {
        assertEquals(NoteType.NOTE, GoogleSheetsNoteRepository.parseType(""));
    }

    @Test
    void parseTypeUsesNoteWhenUnknown() {
        assertEquals(NoteType.NOTE, GoogleSheetsNoteRepository.parseType("PARTY"));
    }

    @Test
    void parseDateReadsDateAndTime() {
        assertEquals(LocalDateTime.of(2026, 12, 28, 14, 27),
                GoogleSheetsNoteRepository.parseDate("2026-12-28T14:27"));
    }

    @Test
    void parseDateCutsSeconds() {
        assertEquals(LocalDateTime.of(2026, 12, 28, 14, 27),
                GoogleSheetsNoteRepository.parseDate("2026-12-28T14:27:52.7918533"));
    }

    @Test
    void parseDateReturnsNullWhenEmpty() {
        assertNull(GoogleSheetsNoteRepository.parseDate(""));
    }

    @Test
    void parseDateReturnsNullWhenInvalid() {
        assertNull(GoogleSheetsNoteRepository.parseDate("hello"));
    }
}
