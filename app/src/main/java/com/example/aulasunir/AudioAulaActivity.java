package com.example.aulasunir;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
public class AudioAulaActivity extends AppCompatActivity {
    TextView textTituloAula;
    Button buttonEncerrar;

    TextView textTempoAtual;
    TextView textDuracao;
    ProgressBar progressBar;
    boolean iniciouReproducao = false;
    Handler handler = new Handler(Looper.getMainLooper());
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.audio_aula_activity);

        textTituloAula = findViewById(R.id.textTituloAula);

        String nomeAula = getIntent().getStringExtra("nomeAula");
        int audio = getIntent().getIntExtra("audio", 0);

        textTituloAula.setText(nomeAula);

        Intent intentService = new Intent(this, MyService.class);

        intentService.putExtra("nomeAula", nomeAula);
        intentService.putExtra("audio", audio);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intentService);
        }
        buttonEncerrar = findViewById(R.id.buttonEncerrar);

        buttonEncerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopService(intentService);
            }
        });

        textTempoAtual = findViewById(R.id.textTempoAtual);
        textDuracao = findViewById(R.id.textDuracao);
        progressBar = findViewById(R.id.progressBar);

        atualizarProgres();
    }

    public void atualizarProgres() {

        if (MyService.aulaEmReproducao()) {
            iniciouReproducao = true;
        }

        if (iniciouReproducao && !MyService.aulaEmReproducao()) {
            finish();
            return;
        }

        int tempoAtual = MyService.getTempoAtual();
        int duracao = MyService.getDuracao();

        textTempoAtual.setText(formatarTempo(tempoAtual));
        textDuracao.setText(formatarTempo(duracao));

        progressBar.setMax(duracao);
        progressBar.setProgress(tempoAtual);

        handler.postDelayed(() -> atualizarProgres(), 1000);
    }

    public String formatarTempo(int tempo) {

        int minutos = tempo/60000;
        int segundos = (tempo   /1000) % 60;

        return String.format("%02d:%02d", minutos, segundos);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
