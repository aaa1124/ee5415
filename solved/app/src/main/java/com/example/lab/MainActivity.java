package com.example.lab;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab.background.BackgroundActivity;
import com.example.lab.breadth.BreadthActivity;
import com.example.lab.fragments.FragmentsActivity;
import com.example.lab.network.NetworkActivity;
import com.example.lab.testing.TestingActivity;
import com.example.lab.ui.UiActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.form_button).setOnClickListener(v ->
                startActivity(new Intent(this, FormActivity.class)));
        findViewById(R.id.list_button).setOnClickListener(v ->
                startActivity(new Intent(this, ListActivity.class)));
        findViewById(R.id.network_button).setOnClickListener(v ->
                startActivity(new Intent(this, NetworkActivity.class)));
        findViewById(R.id.fragments_button).setOnClickListener(v ->
                startActivity(new Intent(this, FragmentsActivity.class)));
        findViewById(R.id.ui_button).setOnClickListener(v ->
                startActivity(new Intent(this, UiActivity.class)));
        findViewById(R.id.background_button).setOnClickListener(v ->
                startActivity(new Intent(this, BackgroundActivity.class)));
        findViewById(R.id.breadth_button).setOnClickListener(v ->
                startActivity(new Intent(this, BreadthActivity.class)));
        findViewById(R.id.testing_button).setOnClickListener(v ->
                startActivity(new Intent(this, TestingActivity.class)));
    }
}
