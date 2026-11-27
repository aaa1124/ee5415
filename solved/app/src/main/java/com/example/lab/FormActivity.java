package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FormActivity extends AppCompatActivity {
    private EditText bill;
    private EditText people;
    private EditText tip;
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        bill = findViewById(R.id.bill);
        people = findViewById(R.id.people);
        tip = findViewById(R.id.tip);
        output = findViewById(R.id.output);

        findViewById(R.id.calculate).setOnClickListener(v -> calculateAndShow());
    }

    private void calculateAndShow() {
        String billText = bill.getText().toString().trim();
        String peopleText = people.getText().toString().trim();
        String tipText = tip.getText().toString().trim();

        if (billText.isEmpty() || peopleText.isEmpty() || tipText.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double billValue;
        int peopleCount;
        double tipPercent;
        try {
            billValue = Double.parseDouble(billText);
            peopleCount = Integer.parseInt(peopleText);
            tipPercent = Double.parseDouble(tipText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Numbers only", Toast.LENGTH_SHORT).show();
            return;
        }

        if (peopleCount <= 0 || billValue < 0 || tipPercent < 0
                || Double.isNaN(billValue) || Double.isInfinite(billValue)
                || Double.isNaN(tipPercent) || Double.isInfinite(tipPercent)) {
            Toast.makeText(this, "Use positive values", Toast.LENGTH_SHORT).show();
            return;
        }

        double tipAmount = billValue * tipPercent / 100.0;
        double total = billValue + tipAmount;
        double perPerson = total / peopleCount;
        String summary = String.format(Locale.US,
                "Tip: %.2f\nTotal: %.2f\nPer person: %.2f",
                tipAmount, total, perPerson);

        output.setText(summary);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("result", summary);
        startActivity(intent);
    }
}
