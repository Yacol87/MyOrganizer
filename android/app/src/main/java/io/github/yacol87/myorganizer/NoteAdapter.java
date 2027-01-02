package io.github.yacol87.myorganizer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.jetbrains.annotations.NotNull;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy, HH:mm");
    private List<Note> notes = new ArrayList<>();

    public void setNotes(List<Note> notes)  {
        this.notes = notes;
        notifyDataSetChanged();
    }

    //How many rows??
    @Override
    public int getItemCount() {
        return notes.size();
    }

    //Create empty row from item_note.xml model
    @NotNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(row);
    }

    //Fill row with note
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position){
        Note note = notes.get(position);
        holder.contentText.setText(note.getNoteContent());
        if (note.getCreatedAt() == null){
            holder.dateText.setText("no date set");
        }
        else {
            holder.dateText.setText(LocalDateTime.parse(note.getCreatedAt()).format(DATE_FORMAT));
        }
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        private final TextView contentText;
        private final TextView dateText;

        public NoteViewHolder(@NonNull View row){
            super(row);
            contentText = row.findViewById(R.id.contentText);
            dateText = row.findViewById(R.id.dateText);
        }
    }
}
