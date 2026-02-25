package com.example.gamemaster;

import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Random;

public class AvoidObstaclesActivity extends AppCompatActivity {

    ImageView player, bg1, bg2;
    TextView tvScore, tvHighScore;
    ConstraintLayout main;
    Handler handler = new Handler();
    int score = 0, highScore = 0;
    boolean gameOver = false;
    Random random = new Random();
    MediaPlayer startSound, endSound;

    float bgSpeed = 2f; // background scroll speed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_avoid_obstacles);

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

        // ✅ Superman ko poore screen mein move karna (X aur Y axis)
        main.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                float newX = event.getX() - player.getWidth() / 2f;
                float newY = event.getY() - player.getHeight() / 2f;

                // ✅ Boundaries set karo taki Superman screen ke bahar na jaye
                newX = Math.max(0, Math.min(newX, main.getWidth() - player.getWidth()));
                newY = Math.max(0, Math.min(newY, main.getHeight() - player.getHeight()));

                player.setX(newX);
                player.setY(newY);
            }
            return true;
        });

        // ✅ Wait until layout is fully measured to avoid white gap
        main.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int screenHeight = main.getHeight();

                // ✅ Set both backgrounds to full screen height
                bg1.getLayoutParams().height = screenHeight;
                bg2.getLayoutParams().height = screenHeight;
                bg1.requestLayout();
                bg2.requestLayout();

                bg1.setY(0);
                bg2.setY(-screenHeight);

                startGameLoop();
                startBackgroundScroll();

                main.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
    }

    private void startBackgroundScroll() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (!gameOver) {
                    bg1.setY(bg1.getY() + bgSpeed);
                    bg2.setY(bg2.getY() + bgSpeed);

                    float screenHeight = main.getHeight();

                    if (bg1.getY() >= screenHeight) {
                        bg1.setY(bg2.getY() - screenHeight);
                    }
                    if (bg2.getY() >= screenHeight) {
                        bg2.setY(bg1.getY() - screenHeight);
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

                spawnObstacle();
                score++;
                tvScore.setText("Score: " + score);
                handler.postDelayed(this, 1200);
            }
        }, 1200);
    }

    private void spawnObstacle() {
        int[] obstacleImages = {
                R.drawable.astro1,
                R.drawable.astro2,
                R.drawable.astro4
        };

        int selected = random.nextInt(obstacleImages.length);
        ImageView obstacle = new ImageView(this);
        obstacle.setImageResource(obstacleImages[selected]);

        int width = 120;
        int height = 80;
        obstacle.setLayoutParams(new FrameLayout.LayoutParams(width, height));
        obstacle.setX(random.nextInt(Math.max(1, main.getWidth() - width)));
        obstacle.setY(0);
        main.addView(obstacle);

        handler.post(new Runnable() {
            @Override
            public void run() {
                obstacle.setY(obstacle.getY() + 8);
                if (obstacle.getY() < main.getHeight()) {
                    if (checkCollision(obstacle, player)) {
                        gameOver = true;
                        playSound(endSound);
                        Toast.makeText(AvoidObstaclesActivity.this, "Game Over! Score: " + score, Toast.LENGTH_SHORT).show();
                        handler.postDelayed(() -> restartGame(), 2000);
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

        rectA.inset(20, 20); // shrink obstacle hitbox
        rectB.inset(10, 10); // shrink player hitbox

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