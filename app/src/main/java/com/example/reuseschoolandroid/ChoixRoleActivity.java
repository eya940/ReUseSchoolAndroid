package com.example.reuseschoolandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ChoixRoleActivity extends AppCompatActivity {

    Button btnProposer, btnDemander;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choix_role);

        btnProposer = findViewById(R.id.btnProposer);
        btnDemander = findViewById(R.id.btnDemander);

        btnProposer.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChoixRoleActivity.this,
                    AfficheActivity.class
            );
            intent.putExtra("role", "proposer");
            startActivity(intent);
        });

        btnDemander.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChoixRoleActivity.this,
                    AfficheActivity.class
            );
            intent.putExtra("role", "demander");
            startActivity(intent);
        });
    }
}