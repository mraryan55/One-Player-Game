package com.example.gamemaster;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class QuickTab extends AppCompatActivity {

    private RelativeLayout gameLayout;
    private TextView tvScore, tvBestScore, tvMessage;
    private Button btnRestart;

    private int score = 0;
    private int bestScore = 0;
    private boolean gameStarted = false;
    private boolean firstTouchDone = false;
    private Handler handler = new Handler();
    private Random random = new Random();

    private MediaPlayer tapSound, missSound, startSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quick_tab);

        gameLayout = findViewById(R.id.gameLayout);
        tvScore = findViewById(R.id.tvScore);
        tvBestScore = findViewById(R.id.tvBestScore);
        tvMessage = findViewById(R.id.tvMessage);
        btnRestart = findViewById(R.id.btnRestart);

        tapSound = MediaPlayer.create(this, R.raw.win);
        missSound = MediaPlayer.create(this, R.raw.loss);
        startSound = MediaPlayer.create(this, R.raw.start);

        playSound(startSound); // ✅ Play on game launch

        SharedPreferences prefs = getSharedPreferences("QuickPrefs", MODE_PRIVATE);
        bestScore = prefs.getInt("BestScore", 0);
        tvBestScore.setText("Best: " + bestScore);

        btnRestart.setOnClickListener(v -> {
            playSound(startSound); // ✅ Play on restart
            restartGame();
        });

        tvMessage.setText("Tap anywhere to begin...");
        btnRestart.setVisibility(View.GONE);
        tvScore.setText("Score: 0");

        gameLayout.setOnTouchListener((v, event) -> {
            if (!firstTouchDone && event.getAction() == MotionEvent.ACTION_DOWN) {
                firstTouchDone = true;
                tvMessage.setText("");
                spawnBee1();
            }
            return false;
        });
    }

    private void spawnBee1() {
        int size = 150;
        int layoutWidth = gameLayout.getWidth();
        int layoutHeight = gameLayout.getHeight();

        if (layoutWidth <= size || layoutHeight <= size + 200) {
            handler.postDelayed(this::spawnBee1, 100);
            return;
        }

        ImageView bee1 = new ImageView(this);
        bee1.setImageResource(R.drawable.bee1);
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size, size);
        bee1.setLayoutParams(params);
        float x = random.nextInt(layoutWidth - size);
        float y = random.nextInt(layoutHeight - size - 200);
        bee1.setX(x);
        bee1.setY(y);
        gameLayout.addView(bee1);

        Runnable missRunnable = () -> {
            gameLayout.removeView(bee1);
            playSound(missSound);
            gameOver();
        };

        handler.postDelayed(missRunnable, 1600);

        bee1.setOnClickListener(v -> {
            playSound(tapSound);

            handler.removeCallbacks(missRunnable);
            gameLayout.removeView(bee1);

            ImageView bee2 = new ImageView(this);
            bee2.setImageResource(R.drawable.bee2);
            RelativeLayout.LayoutParams p2 = new RelativeLayout.LayoutParams(size, size);
            bee2.setLayoutParams(p2);
            bee2.setX(x);
            bee2.setY(y);
            gameLayout.addView(bee2, 0);

            if (!gameStarted) {
                gameStarted = true;
                score = 1;
            } else {
                score++;
            }

            tvScore.setText("Score: " + score);

            handler.postDelayed(() -> {
                gameLayout.removeView(bee2);
                spawnBee1();
            }, 300);
        });
    }

    private void gameOver() {
        gameStarted = false;
        tvMessage.setText("Game Over!");
        btnRestart.setVisibility(View.VISIBLE);

        if (score > bestScore) {
            bestScore = score;
            tvBestScore.setText("Best: " + bestScore);
            SharedPreferences.Editor editor = getSharedPreferences("QuickPrefs", MODE_PRIVATE).edit();
            editor.putInt("BestScore", bestScore);
            editor.apply();
        }
    }

    private void restartGame() {
        for (int i = gameLayout.getChildCount() - 1; i >= 0; i--) {
            View child = gameLayout.getChildAt(i);
            if (child instanceof ImageView) {
                gameLayout.removeView(child);
            }
        }
        score = 0;
        tvScore.setText("Score: 0");
        tvMessage.setText("Tap anywhere to begin...");
        btnRestart.setVisibility(View.GONE);
        gameStarted = false;
        firstTouchDone = false;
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
        releaseSound(missSound);
        releaseSound(startSound);
    }

    private void releaseSound(MediaPlayer sound) {
        if (sound != null) {
            sound.release();
        }
    }
}