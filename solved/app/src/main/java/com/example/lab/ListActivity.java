package com.example.lab;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab.data.Note;
import com.example.lab.data.NoteDb;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private NoteDb db;
    private NoteAdapter adapter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        db = new NoteDb(this);
        empty = findViewById(R.id.empty);

        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(
                note -> Toast.makeText(this, note.body, Toast.LENGTH_SHORT).show(),
                this::confirmDelete);
        list.setAdapter(adapter);

        findViewById(R.id.add_sample).setOnClickListener(v -> addSample());
        reload();
    }

    private void addSample() {
        String body = "Sample " + (adapter.getItemCount() + 1);
        io.execute(() -> {
            db.insert(body);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void reload() {
        io.execute(() -> {
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void confirmDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete \"" + note.body + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> delete(note))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void delete(Note note) {
        io.execute(() -> {
            db.delete(note.id);
            List<Note> fresh = db.queryAll();
            main.post(() -> {
                adapter.submit(fresh);
                updateEmpty();
            });
        });
    }

    private void updateEmpty() {
        empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}
