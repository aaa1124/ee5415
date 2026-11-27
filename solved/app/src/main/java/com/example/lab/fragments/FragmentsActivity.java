package com.example.lab.fragments;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.lab.R;

public class FragmentsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragments);

        findViewById(R.id.fragments_replace).setOnClickListener(v -> {
            Fragment fragment = new DemoFragment();
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragments_dynamic, fragment)
                    .addToBackStack(null)
                    .commit();
        });
    }
}
