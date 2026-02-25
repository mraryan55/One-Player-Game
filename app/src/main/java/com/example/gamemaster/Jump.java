package com.example.gamemaster;

import android.animation.ObjectAnimator;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Random;

public class Jump extends AppCompatActivity {

    ImageView player, bg1, bg2;
    TextView tvScore, tvHighScore;
    ConstraintLayout main;
    Handler handler = new Handler();
    int score = 0, highScore = 0;
    boolean gameOver = false;
    Random random = new Random();
    float groundY;
    MediaPlayer startSound, endSound;

    float bgSpeed = 8f; // background scroll speed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_jump);

        main = findViewById(R.id.main);
        player = findViewById(R.id.player);
        tvScore = findViewById(R.id.tvScore);
        tvHighScore = findViewById(R.id.tvHighScore);
        bg1 = findViewById(R.id.bg1);
        bg2 = findViewById(R.id.bg2);

        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        highScore = getSharedPreferences("game", MODE_PRIVATE).getInt("highScore", 0);
        tvHighScore.setText("High Score: " + highScore);

        startSound = MediaPlayer.create(this, R.raw.start);
        endSound = MediaPlayer.create(this, R.raw.loss);

        main.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN && !gameOver) {
                jump();
            }
            return true;
        });

        main.post(() -> {
            int screenWidth = main.getWidth();
            bg1.setX(0);
            bg2.setX(screenWidth);
            startBackgroundScroll();

            groundY = player.getY();
            startGameLoop();
        });
    }

    private void jump() {
        ObjectAnimator up = ObjectAnimator.ofFloat(player, "translationY", -600f);
        up.setDuration(300);
        ObjectAnimator down = ObjectAnimator.ofFloat(player, "translationY", 0f);
        down.setDuration(700);
        up.start();
        up.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                down.start();
            }
        });
    }

    private void startBackgroundScroll() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (!gameOver) {
                    bg1.setX(bg1.getX() - bgSpeed);
                    bg2.setX(bg2.getX() - bgSpeed);

                    float screenWidth = main.getWidth();

                    if (bg1.getX() + screenWidth <= 0) {
                        bg1.setX(bg2.getX() + screenWidth);
                    }
                    if (bg2.getX() + screenWidth <= 0) {
                        bg2.setX(bg1.getX() + screenWidth);
                    }
                }
                handler.postDelayed(this, 30);
            }
        });
    }

    private void startGameLoop() {
        playSound(startSound);

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (gameOver) return;

                spawnRandomObstacle();
                score++;
                tvScore.setText("Score: " + score);
                handler.postDelayed(this, 1900);
            }
        }, 1200);
    }

    private void spawnRandomObstacle() {
        int type = random.nextInt(3); // 0 = rock, 1 = net, 2 = dog
        int drawableId;
        int width = 80, height = 80;

        if (type == 0) {
            drawableId = R.drawable.rock1;
        } else if (type == 1) {
            drawableId = R.drawable.net;
        } else {
            drawableId = R.drawable.dog;
        }

        spawnObstacle(drawableId, width, height);
    }

    private void spawnObstacle(int drawableId, int width, int height) {
        ImageView obstacle = new ImageView(this);
        obstacle.setImageResource(drawableId);
        obstacle.setLayoutParams(new FrameLayout.LayoutParams(width, height));
        obstacle.setY(groundY);
        obstacle.setX(main.getWidth());
        main.addView(obstacle);

        handler.post(new Runnable() {
            @Override
            public void run() {
                obstacle.setX(obstacle.getX() - 15);
                if (obstacle.getX() + obstacle.getWidth() > 0) {
                    if (checkCollision(obstacle, player)) {
                        gameOver = true;
                        playSound(endSound);
                        Toast.makeText(Jump.this, "Game Over! Score: " + score, Toast.LENGTH_SHORT).show();
                        handler.postDelayed(() -> restartGame(), 3000);
                    } else {
                        handler.postDelayed(this, 30);
                    }
                } else {
                    main.removeView(obstacle);
                }
            }
        });
    }

    private boolean checkCollision(View a, View b) {
        Rect rectA = new Rect();
        Rect rectB = new Rect();
        a.getHitRect(rectA);
        b.getHitRect(rectB);
        return Rect.intersects(rectA, rectB);
    }

    private void restartGame() {
        if (score > highScore) {
            highScore = score;
            getSharedPreferences("game", MODE_PRIVATE)
                    .edit()
                    .putInt("highScore", highScore)
                    .apply();
            tvHighScore.setText("High Score: " + highScore);
        }

        score = 0;
        gameOver = false;
        tvScore.setText("Score: 0");

        // Remove only obstacles, not UI elements or backgrounds
        for (int i = main.getChildCount() - 1; i >= 0; i--) {
            View child = main.getChildAt(i);
            if (child instanceof ImageView && child != player && child != bg1 && child != bg2) {
                main.removeView(child);
            }
        }

        playSound(startSound);
        startGameLoop();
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
        if (startSound != null) {
            startSound.release();
            startSound = null;
        }
        if (endSound != null) {
            endSound.release();
            endSound = null;
        }
    }
}