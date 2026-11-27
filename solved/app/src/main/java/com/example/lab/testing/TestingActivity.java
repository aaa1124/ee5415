package com.example.lab.testing;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.R;
import com.example.lab.core.SplitCalculator;

public class TestingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_testing);

        TextView result = findViewById(R.id.testing_result);
        result.setText(getString(R.string.testing_result,
                String.valueOf(SplitCalculator.perPerson(100, 4, 10))));
    }
}
