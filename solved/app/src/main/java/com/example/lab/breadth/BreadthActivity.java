package com.example.lab.breadth;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.R;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class BreadthActivity extends AppCompatActivity {
    private static final String FILE_NAME = "note.txt";

    private Spinner spinner;
    private RadioGroup radioGroup;
    private CheckBox checkBox;
    private EditText note;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breadth);

        spinner = findViewById(R.id.breadth_spinner);
        radioGroup = findViewById(R.id.breadth_radio_group);
        checkBox = findViewById(R.id.breadth_check);
        note = findViewById(R.id.breadth_note);
        status = findViewById(R.id.breadth_status);

        findViewById(R.id.breadth_show).setOnClickListener(v -> showWidgets());
        findViewById(R.id.breadth_save).setOnClickListener(v -> saveNote());
        findViewById(R.id.breadth_load).setOnClickListener(v -> loadNote());
    }

    private void showWidgets() {
        String spinnerValue = String.valueOf(spinner.getSelectedItem());
        int checkedId = radioGroup.getCheckedRadioButtonId();
        String radioValue = checkedId == R.id.breadth_radio_b ? "B" : "A";
        boolean checked = checkBox.isChecked();
        status.setText("Spinner: " + spinnerValue
                + "\nRadio: " + radioValue
                + "\nCheckBox: " + checked);
    }

    private void saveNote() {
        String text = note.getText().toString();
        try (FileOutputStream out = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            status.setText("Saved " + text.length() + " chars");
        } catch (IOException e) {
            status.setText("Save failed: " + e.getClass().getSimpleName());
        }
    }

    private void loadNote() {
        try (FileInputStream in = openFileInput(FILE_NAME)) {
            byte[] buffer = new byte[in.available()];
            int read = in.read(buffer);
            String text = new String(buffer, 0, Math.max(read, 0), StandardCharsets.UTF_8);
            note.setText(text);
            status.setText("Loaded " + text.length() + " chars");
        } catch (FileNotFoundException e) {
            status.setText("No file yet — save first");
        } catch (IOException e) {
            status.setText("Load failed: " + e.getClass().getSimpleName());
        }
    }
}
