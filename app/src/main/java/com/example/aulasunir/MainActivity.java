package com.example.aulasunir;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private ImageButton imageButton;

    private RadioGroup radioGroup;

    RadioButton radioButton;



    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageButton = findViewById(R.id.imageButton);
        radioGroup= findViewById(R.id.radioGroup);

        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selecionado = radioGroup.getCheckedRadioButtonId();

                radioButton = findViewById(selecionado);

                String nomeAula = radioButton.getText().toString();

                int audio;

                if (selecionado == R.id.radioButton3) {
                    audio = R.raw.services;
                } else {
                    audio = R.raw.broadcast;
                }

                Intent intent = new Intent(MainActivity.this, AudioAulaActivity.class);

                intent.putExtra("nomeAula", nomeAula);
                intent.putExtra("audio", audio);
                startActivity(intent);
            }
        });

        if (Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }


    }

    protected void onResume() {
        super.onResume();

        if (MyService.aulaEmReproducao()) {

            Intent intent = new Intent(MainActivity.this, AudioAulaActivity.class);

            intent.putExtra("nomeAula", MyService.nomeAula);

            startActivity(intent);
        }
    }
}