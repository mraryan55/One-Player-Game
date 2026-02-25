package com.example.gamemaster;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class MathQuiz extends AppCompatActivity {

    private TextView tvQuestion, tvScore, tvBestScore, tvMessage;
    private EditText etAnswer;
    private Button btnSubmit, btnRestart;
    private VideoView timerView;

    private int score = 0;
    private int bestScore = 0;
    private int correctAnswer = 0;

    private MediaPlayer tapSound, correctSound, wrongSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_math_quiz);

        tvQuestion = findViewById(R.id.tvQuestion);
        tvScore = findViewById(R.id.tvScore);
        tvBestScore = findViewById(R.id.tvBestScore);
        tvMessage = findViewById(R.id.tvMessage);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnRestart = findViewById(R.id.btnRestart);
        timerView = findViewById(R.id.timer);

        tapSound = MediaPlayer.create(this, R.raw.click);
        correctSound = MediaPlayer.create(this, R.raw.win);
        wrongSound = MediaPlayer.create(this, R.raw.loss);

        SharedPreferences prefs = getSharedPreferences("MathPrefs", MODE_PRIVATE);
        bestScore = prefs.getInt("BestScore", 0);
        tvBestScore.setText("Best Score: " + bestScore);

        btnSubmit.setOnClickListener(v -> {
            playSound(tapSound);

            String input = etAnswer.getText().toString().trim();
            if (input.isEmpty()) {
                etAnswer.setError("Enter your answer");
                return;
            }

            int userAnswer;
            try {
                userAnswer = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                etAnswer.setError("Invalid number");
                return;
            }

            if (userAnswer == correctAnswer) {
                playSound(correctSound);
                score += 5;
                tvScore.setText("Score: " + score);
                tvMessage.setText("✅ Correct!");
                generateQuestion();
            } else {
                playSound(wrongSound);
                tvMessage.setText("❌ Wrong! Game Over");
                btnSubmit.setEnabled(false);
                if (timerView != null) timerView.stopPlayback();

                if (score > bestScore) {
                    bestScore = score;
                    tvBestScore.setText("Best Score: " + bestScore);
                    SharedPreferences.Editor editor = getSharedPreferences("MathPrefs", MODE_PRIVATE).edit();
                    editor.putInt("BestScore", bestScore);
                    editor.apply();
                }
            }

            etAnswer.setText("");
        });

        btnRestart.setOnClickListener(v -> {
            score = 0;
            tvScore.setText("Score: 0");
            tvMessage.setText("");
            etAnswer.setText("");
            btnSubmit.setEnabled(true);
            if (timerView != null) timerView.stopPlayback();
            generateQuestion();
        });

        generateQuestion();
    }

    private void generateQuestion() {
        playTimerVideo();

        Random random = new Random();
        int level = score / 20 + 1;

        int a = random.nextInt(10 * level) + 1;
        int b = random.nextInt(10 * level) + 1;
        int op = random.nextInt(4);

        switch (op) {
            case 0:
                correctAnswer = a + b;
                tvQuestion.setText(a + " + " + b + " = ?");
                break;
            case 1:
                correctAnswer = a - b;
                tvQuestion.setText(a + " - " + b + " = ?");
                break;
            case 2:
                correctAnswer = a * b;
                tvQuestion.setText(a + " × " + b + " = ?");
                break;
            case 3:
                correctAnswer = a;
                int product = a * b;
                tvQuestion.setText(product + " ÷ " + b + " = ?");
                break;
        }
    }

    private void playTimerVideo() {
        Uri timerUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.timer);
        timerView.setVideoURI(timerUri);
        timerView.setOnPreparedListener(mp -> mp.setLooping(false));
        timerView.start();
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
        releaseSound(tapSound);
        releaseSound(correctSound);
        releaseSound(wrongSound);
    }

    private void releaseSound(MediaPlayer sound) {
        if (sound != null) {
            sound.release();
        }
    }
}