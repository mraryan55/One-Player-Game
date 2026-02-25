package com.example.gamemaster;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class Game extends AppCompatActivity {

    private int secretNumber;
    private int attemptsLeft = 12;
    private int guessesUsed = 0;
    private boolean gameOver = false;

    private TextView tvHint, tvAttempts, tvTopScore;
    private EditText etGuess;
    private Button btnSubmit, backk, btnNewGame;

    private int topScorePercent = 0;
    private MediaPlayer winSound, lossSound, tapSound, startSound, rebootSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvHint = findViewById(R.id.tvHint);
        tvAttempts = findViewById(R.id.tvAttempts);
        tvTopScore = findViewById(R.id.tvTopScore);
        etGuess = findViewById(R.id.etGuess);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnNewGame = findViewById(R.id.btnNewGame);
        backk = findViewById(R.id.backk);

        winSound = MediaPlayer.create(this, R.raw.win);
        lossSound = MediaPlayer.create(this, R.raw.loss);
        tapSound = MediaPlayer.create(this, R.raw.click);
        startSound = MediaPlayer.create(this, R.raw.start);
        rebootSound = MediaPlayer.create(this, R.raw.start);

        playSound(startSound); // ✅ Play start sound safely

        SharedPreferences prefs = getSharedPreferences("GuessPrefs", MODE_PRIVATE);
        topScorePercent = prefs.getInt("TopScorePercent", 0);
        tvTopScore.setText("Top Score: " + topScorePercent + "%");

        startNewGame();

        btnSubmit.setOnClickListener(v -> {
            playSound(tapSound);

            if (gameOver) {
                Toast.makeText(Game.this, "Game is over. Start a new game.", Toast.LENGTH_SHORT).show();
                return;
            }

            String s = etGuess.getText().toString().trim();
            if (s.isEmpty()) {
                etGuess.setError("Enter a number");
                return;
            }

            int guess;
            try {
                guess = Integer.parseInt(s);
            } catch (NumberFormatException e) {
                etGuess.setError("Invalid number");
                return;
            }

            if (guess < 1 || guess > 100) {
                etGuess.setError("Enter a number between 1 and 100");
                return;
            }

            guessesUsed++;
            attemptsLeft--;
            tvAttempts.setText("Attempts left: " + attemptsLeft);

            if (guess == secretNumber) {
                gameOver = true;
                int percent = Math.round(((13 - (float)guessesUsed) / 12f) * 100f);
                if (percent < 0) percent = 0;

                tvHint.setText("🎉 Congratulations!\nYou found the number " + secretNumber +
                        "\nGuesses used: " + guessesUsed +
                        "\nScore: " + percent + "%");

                if (percent > topScorePercent) {
                    topScorePercent = percent;
                    tvTopScore.setText("Top Score: " + topScorePercent + "%");

                    SharedPreferences.Editor editor = getSharedPreferences("GuessPrefs", MODE_PRIVATE).edit();
                    editor.putInt("TopScorePercent", topScorePercent);
                    editor.apply();
                }

                playSound(winSound);
                btnSubmit.setEnabled(false);
            } else if (guess < secretNumber) {
                tvHint.setText("Number is bigger than " + guess);
            } else {
                tvHint.setText("Number is smaller than " + guess);
            }

            if (!gameOver && attemptsLeft <= 0) {
                gameOver = true;
                btnSubmit.setEnabled(false);
                tvHint.setText("Game over! The number was: " + secretNumber + "\nScore: 0%");
                playSound(lossSound);
            }

            etGuess.setText("");
        });

        btnNewGame.setOnClickListener(v -> {
            playSound(rebootSound);
            startNewGame();
        });

        backk.setOnClickListener(v -> finish());
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    private void startNewGame() {
        secretNumber = new Random().nextInt(100) + 1;
        attemptsLeft = 12;
        guessesUsed = 0;
        gameOver = false;

        tvHint.setText("Guess the number between 1 and 100");
        tvAttempts.setText("Attempts left: " + attemptsLeft);
        etGuess.setText("");
        btnSubmit.setEnabled(true);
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
        releaseSound(winSound);
        releaseSound(lossSound);
        releaseSound(tapSound);
        releaseSound(startSound);
        releaseSound(rebootSound);
    }

    private void releaseSound(MediaPlayer sound) {
        if (sound != null) {
            sound.release();
        }
    }
}