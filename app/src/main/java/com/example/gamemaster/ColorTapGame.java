package com.example.gamemaster;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.util.Random;
import androidx.appcompat.app.AppCompatActivity;

public class ColorTapGame extends AppCompatActivity {

    private TextView tvColorName, tvScore, tvTopScore;
    private Button btnRed, btnGreen, btnBlue;
    private final String[] colors = {"Red", "Green", "Blue"};
    private String currentColor = "";
    private int score = 0;
    private int topScore = 0;
    private final Random random = new Random();

    private MediaPlayer correctSound, wrongSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_tap_game);

        tvColorName = findViewById(R.id.tvColorName);
        tvScore = findViewById(R.id.tvScore);
        tvTopScore = findViewById(R.id.tvTopScore);
        btnRed = findViewById(R.id.btnRed);
        btnGreen = findViewById(R.id.btnGreen);
        btnBlue = findViewById(R.id.btnBlue);

        correctSound = MediaPlayer.create(this, R.raw.click);
        wrongSound = MediaPlayer.create(this, R.raw.loss);

        SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        topScore = prefs.getInt("TopScore", 0);
        tvTopScore.setText("Top Score: " + topScore);

        btnRed.setOnClickListener(v -> checkAnswer("Red"));
        btnGreen.setOnClickListener(v -> checkAnswer("Green"));
        btnBlue.setOnClickListener(v -> checkAnswer("Blue"));

        showNextColor();
    }

    private void showNextColor() {
        currentColor = colors[random.nextInt(colors.length)];
        tvColorName.setText("Tap: " + currentColor);
    }

    private void checkAnswer(String tappedColor) {
        if (tappedColor.equals(currentColor)) {
            score++;
            playSound(correctSound);
        } else {
            score = 0;
            playSound(wrongSound);
        }

        tvScore.setText("Score: " + score);

        if (score > topScore) {
            topScore = score;
            tvTopScore.setText("Top Score: " + topScore);

            SharedPreferences.Editor editor = getSharedPreferences("GamePrefs", MODE_PRIVATE).edit();
            editor.putInt("TopScore", topScore);
            editor.apply();
        }

        showNextColor();
    }

    private void playSound(MediaPlayer sound) {
        try {
            if (sound != null) {
                sound.seekTo(0);
                sound.start();
            }
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (correctSound != null) {
            correctSound.release();
            correctSound = null;
        }
        if (wrongSound != null) {
            wrongSound.release();
            wrongSound = null;
        }
    }
}