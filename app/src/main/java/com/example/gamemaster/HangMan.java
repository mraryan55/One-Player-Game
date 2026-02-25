package com.example.gamemaster;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class HangMan extends AppCompatActivity {

    private String wordToGuess;
    private StringBuilder currentGuess;
    private int wrongGuesses = 0;
    private final int maxWrong = 15;
    private int topScore = 0;

    private TextView tvWord, tvMessage, tvCategory, tvAttempts, tvTopScore;
    private EditText etLetter;
    private Button btnGuess;

    private MediaPlayer tapSound, matchSound, winSound;

    private final Map<String, String[]> wordBank = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hang_man);

        tvWord = findViewById(R.id.tvWord);
        tvMessage = findViewById(R.id.tvMessage);
        tvCategory = findViewById(R.id.tvCategory);
        tvAttempts = findViewById(R.id.tvAttempts);
        tvTopScore = findViewById(R.id.tvTopScore);
        etLetter = findViewById(R.id.etLetter);
        btnGuess = findViewById(R.id.btnGuess);

        tapSound = MediaPlayer.create(this, R.raw.click);
        matchSound = MediaPlayer.create(this, R.raw.draw);
        winSound = MediaPlayer.create(this, R.raw.win);

        SharedPreferences prefs = getSharedPreferences("HangPrefs", MODE_PRIVATE);
        topScore = prefs.getInt("TopScore", 0);
        tvTopScore.setText("Top Score: " + topScore);

        setupWordBank();
        startNewGame();

        btnGuess.setOnClickListener(v -> {
            playSound(tapSound);

            String input = etLetter.getText().toString().toUpperCase().trim();
            if (input.length() != 1 || !Character.isLetter(input.charAt(0))) {
                etLetter.setError("Enter a single letter");
                return;
            }

            boolean correct = false;
            for (int i = 0; i < wordToGuess.length(); i++) {
                if (wordToGuess.charAt(i) == input.charAt(0)) {
                    currentGuess.setCharAt(i, input.charAt(0));
                    correct = true;
                }
            }

            if (correct) {
                playSound(matchSound);
                tvWord.setText(currentGuess.toString());
                if (!currentGuess.toString().contains("_")) {
                    tvMessage.setText("🎉 You guessed the word!");
                    playSound(winSound);
                    btnGuess.setEnabled(false);

                    int score = maxWrong - wrongGuesses;
                    if (score > topScore) {
                        topScore = score;
                        tvTopScore.setText("Top Score: " + topScore);
                        SharedPreferences.Editor editor = getSharedPreferences("HangPrefs", MODE_PRIVATE).edit();
                        editor.putInt("TopScore", topScore);
                        editor.apply();
                    }
                }
            } else {
                wrongGuesses++;
                int remaining = maxWrong - wrongGuesses;
                tvAttempts.setText("Attempts Left: " + remaining);
                if (wrongGuesses >= maxWrong) {
                    tvMessage.setText("☠️ You lost! Word was: " + wordToGuess);
                    btnGuess.setEnabled(false);
                } else {
                    tvMessage.setText("Wrong guess! Try again.");
                }
            }

            etLetter.setText("");
        });
    }

    private void setupWordBank() {
        wordBank.put("Animal", new String[]{"ELEPHANT", "TIGER", "DOG", "CAT", "LION"});
        wordBank.put("Body Part", new String[]{"HEART", "LIVER", "BRAIN", "HAND", "LEG"});
        wordBank.put("Profession", new String[]{"DOCTOR", "TEACHER", "LAWYER", "CHEF", "JOB"});
    }

    private void startNewGame() {
        wrongGuesses = 0;
        btnGuess.setEnabled(true);
        tvMessage.setText("");
        tvAttempts.setText("Attempts Left: " + maxWrong);

        List<String> categories = new ArrayList<>(wordBank.keySet());
        String category = categories.get(new Random().nextInt(categories.size()));
        String[] words = wordBank.get(category);
        wordToGuess = words[new Random().nextInt(words.length)];

        tvCategory.setText("Find " + category + " Name");

        currentGuess = new StringBuilder();
        for (int i = 0; i < wordToGuess.length(); i++) {
            if (i == 0 || i == wordToGuess.length() - 1) {
                currentGuess.append(wordToGuess.charAt(i));
            } else {
                currentGuess.append("_");
            }
        }

        tvWord.setText(currentGuess.toString());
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
        releaseSound(matchSound);
        releaseSound(winSound);
    }

    private void releaseSound(MediaPlayer sound) {
        if (sound != null) {
            sound.release();
        }
    }
}