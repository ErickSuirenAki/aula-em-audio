package com.example.aulasunir;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

public class MyService extends Service {

    private static MediaPlayer mediaPlayer;
    private boolean isPlaying = true;

    public  int tempoAtual = 0;
    public  int duracao = 0;
    public static String nomeAula;
    public MyService() {
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId){
        nomeAula = intent.getStringExtra("nomeAula");
        int audio = intent.getIntExtra("audio", 0);

        if(isPlaying){
            mediaPlayer = MediaPlayer.create(this, audio);
            mediaPlayer.setLooping(false);
            tocarMusica();
            isPlaying= false;
        }

        final String CHANNELID = "Aulas em Audio";

        NotificationChannel notificationChannel =
                new NotificationChannel(CHANNELID, CHANNELID, NotificationManager.IMPORTANCE_LOW);

        getSystemService(NotificationManager.class).createNotificationChannel(notificationChannel);

        Notification.Builder notification = new Notification.Builder(this, CHANNELID)
                        .setContentTitle("Aulas UNIR")
                        .setContentText("Reproduzindo: " + nomeAula)
                        .setSmallIcon(android.R.drawable.ic_media_play)
                        .setOngoing(true);

        startForeground(1001, notification.build());

        return super.onStartCommand(intent, flags, startId);
    }


    public void tocarMusica(){

        if(mediaPlayer != null) {
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    stopSelf();
                }
            });

        }
    }

    @Override
    public void onDestroy(){

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isPlaying = true;
        tempoAtual = 0;
        duracao = 0;
        nomeAula = null;

        super.onDestroy();

    }

    public static int getTempoAtual() {
        if (mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }

        return 0;
    }

    public static int getDuracao() {
        if (mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }

        return 0;
    }

    public static boolean aulaEmReproducao() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }


    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
}