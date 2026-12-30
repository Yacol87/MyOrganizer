package persistance;

import Constants.NoteType;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest;
import com.google.api.services.sheets.v4.model.BatchUpdateValuesRequest;
import com.google.api.services.sheets.v4.model.DeleteDimensionRequest;
import com.google.api.services.sheets.v4.model.DimensionRange;
import com.google.api.services.sheets.v4.model.Request;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import entities.Note;
import repository.NoteRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Public methods are synchronized: they work with row numbers, and two requests
// running at the same time could otherwise change or delete the wrong row.
public class GoogleSheetsNoteRepository implements NoteRepository {

    private static final System.Logger LOG =
            System.getLogger(GoogleSheetsNoteRepository.class.getName());

    private final Sheets sheets;
    private final String spreadsheetId;

    public GoogleSheetsNoteRepository(String spreadsheetId) {
        this.sheets = connect();
        this.spreadsheetId = spreadsheetId;
    }

    private static Sheets connect() {
        try {
            GoogleCredentials credentials = GoogleCredentials
                    .getApplicationDefault()
                    .createScoped(List.of(SheetsScopes.SPREADSHEETS));

            return new Sheets.Builder(
                    new NetHttpTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials))
                    .setApplicationName("MyOrganizer")
                    .build();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load Google login ", e);
        }
    }

    @Override
    public synchronized List<Note> getAllNotes() {
        try {
            ValueRange response = sheets.spreadsheets().values()
                    .get(spreadsheetId, "Notes!A2:D").execute();

            List<Note> notes = new ArrayList<>();
            List<List<Object>> rows = response.getValues();
            if (rows == null) {
                return notes;
            }

            List<ValueRange> newIds = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                if (getCell(row, 1).isEmpty()) {
                    continue;   // a row without text is not a note
                }
                Note note = getNoteFromSpreadsheetData(row);
                if (note.getId().isEmpty()) {
                    // typed by hand in the sheet, so it needs an id
                    note.setId(UUID.randomUUID().toString());
                    int rowNumber = i + 2;   // the first note is in row 2 of the sheet
                    newIds.add(new ValueRange()
                            .setRange("Notes!A" + rowNumber)
                            .setValues(List.of(List.of(note.getId()))));
                }
                notes.add(note);
            }
            if (!newIds.isEmpty()) {
                saveIds(newIds);
            }
            return notes;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to fetch notes from Google Sheets", e);
        }
    }

    @Override
    public Optional<Note> findNote(String id) {
        for (Note note : getAllNotes()) {
            if (note.getId().equals(id)) {
                return Optional.of(note);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized Note createNote(Note note) {
        try {
            ValueRange body = new ValueRange().setValues(List.of(toRow(note)));

            sheets.spreadsheets().values()
                    .append(spreadsheetId, "Notes!A:D", body)
                    .setValueInputOption("RAW")
                    .execute();
            return note;

        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the note", e);
        }
    }

    @Override
    public synchronized boolean updateNote(Note note) {
        try {
            int rowIndex = findRowIndex(note.getId());
            if (rowIndex == -1) {
                return false;
            }
            int rowNumber = rowIndex + 1;   // indexes start at 0, sheet rows at 1
            String range = "Notes!B" + rowNumber + ":C" + rowNumber;
            ValueRange body = new ValueRange().setValues(List.of(
                    List.of(note.getNoteContent(), note.getNoteType().name())));

            sheets.spreadsheets().values()
                    .update(spreadsheetId, range, body)
                    .setValueInputOption("RAW")
                    .execute();
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not update the note", e);
        }
    }

    @Override
    public synchronized boolean deleteNote(String id) {
        try {
            int rowIndex = findRowIndex(id);
            if (rowIndex == -1) {
                return false;
            }
            DimensionRange row = new DimensionRange()
                    .setSheetId(findNotesTabId())
                    .setDimension("ROWS")
                    .setStartIndex(rowIndex)
                    .setEndIndex(rowIndex + 1);   // the end is not included

            Request request = new Request()
                    .setDeleteDimension(new DeleteDimensionRequest().setRange(row));

            sheets.spreadsheets().batchUpdate(spreadsheetId,
                            new BatchUpdateSpreadsheetRequest().setRequests(List.of(request)))
                    .execute();
            return true;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete the note", e);
        }
    }

    private void saveIds(List<ValueRange> newIds) throws IOException {
        sheets.spreadsheets().values()
                .batchUpdate(spreadsheetId, new BatchUpdateValuesRequest()
                        .setValueInputOption("RAW")
                        .setData(newIds))
                .execute();
    }

    private int findRowIndex(String id) throws IOException {
        List<List<Object>> rows = sheets.spreadsheets().values()
                .get(spreadsheetId, "Notes!A:A").execute().getValues();
        if (rows == null) {
            return -1;
        }
        for (int i = 1; i < rows.size(); i++) { // Yo, row 0 is our header
            if (getCell(rows.get(i), 0).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private Integer findNotesTabId() throws IOException {
        List<Sheet> tabs = sheets.spreadsheets().get(spreadsheetId).execute().getSheets();
        for (Sheet tab : tabs) {
            if ("Notes".equals(tab.getProperties().getTitle())) {
                return tab.getProperties().getSheetId();
            }
        }
        throw new IllegalStateException("No tab named 'Notes' in the spreadsheet");
    }

    private static List<Object> toRow(Note note) {
        return List.of(
                note.getId(),
                note.getNoteContent(),
                note.getNoteType().name(),
                note.getCreatedAt().toString());
    }

    private static Note getNoteFromSpreadsheetData(List<Object> row) {
        String id = getCell(row, 0);
        String content = getCell(row, 1);
        String type = getCell(row, 2);
        String createdAt = getCell(row, 3);

        Note note = new Note(
                content,
                parseType(type),
                null);

        note.setId(id);
        note.setCreatedAt(parseDate(createdAt));
        return note;
    }

    // parseType and parseDate are not private, so the tests in this package can call them
    static NoteType parseType(String value) {
        if (value.isEmpty()) {
            return NoteType.NOTE;
        }
        try {
            return NoteType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            LOG.log(System.Logger.Level.WARNING, "Unknown note type in sheet: " + value);
            return NoteType.NOTE;
        }
    }

    static LocalDateTime parseDate(String value) {
        if (value.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value).truncatedTo(ChronoUnit.MINUTES);
        } catch (DateTimeParseException e) {
            LOG.log(System.Logger.Level.WARNING, "Invalid date in sheet: " + value);
            return null;
        }
    }

    private static String getCell(List<Object> row, int index) {
        //Read value from specific cell and accept empty value
        return index < row.size() ? row.get(index).toString().trim() : "";
    }
}
