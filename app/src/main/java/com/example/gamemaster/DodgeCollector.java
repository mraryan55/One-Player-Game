package com.example.gamemaster;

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

public class DodgeCollector extends AppCompatActivity {

    ImageView player;
    TextView tvScore, tvHighScore;
    ConstraintLayout main;
    Handler handler = new Handler();
    int score = 0;
    int highScore = 0;
    boolean gameOver = false;
    Random random = new Random();
    MediaPlayer startSound, gameOverSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dodge_collector);

        main = findViewById(R.id.main);
        player = findViewById(R.id.player);
        tvScore = findViewById(R.id.tvScore);
        tvHighScore = findViewById(R.id.tvHighScore);

        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        highScore = getSharedPreferences("game", MODE_PRIVATE).getInt("highScore", 0);
        tvHighScore.setText("High Score: " + highScore);

        startSound = MediaPlayer.create(this, R.raw.start);
        gameOverSound = MediaPlayer.create(this, R.raw.loss);

        main.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                player.setX(event.getX() - player.getWidth() / 2f);
            }
            return true;
        });

        startGameLoop();
    }

    private void startGameLoop() {
        try {
            if (startSound != null && !startSound.isPlaying()) {
                startSound.seekTo(0);
                startSound.start();
            }
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (gameOver) return;

                int type = random.nextInt(3); // 0 = coin, 1 = car, 2 = truck

                if (type == 0) {
                    spawnCoin();
                } else if (type == 1) {
                    spawnObstacle(R.drawable.car, 100, 200);
                } else {
                    spawnObstacle(R.drawable.truck1, 120, 300);
                }

                handler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private void spawnCoin() {
        ImageView coin = new ImageView(this);
        coin.setImageResource(R.drawable.coin);
        int size = 60;
        coin.setLayoutParams(new FrameLayout.LayoutParams(size, size));
        coin.setX(random.nextInt(main.getWidth() - size));
        coin.setY(0);
        main.addView(coin);

        handler.post(new Runnable() {
            @Override
            public void run() {
                coin.setY(coin.getY() + 15);
                if (coin.getY() < main.getHeight()) {
                    if (checkCollision(coin, player)) {
                        score++;
                        tvScore.setText("Score: " + score);
                        main.removeView(coin);
                    } else {
                        handler.postDelayed(this, 30);
                    }
                } else {
                    main.removeView(coin);
                }
            }
        });
    }

    private void spawnObstacle(int drawableId, int width, int height) {
        ImageView obstacle = new ImageView(this);
        obstacle.setImageResource(drawableId);
        obstacle.setLayoutParams(new FrameLayout.LayoutParams(width, height));
        obstacle.setX(random.nextInt(main.getWidth() - width));
        obstacle.setY(0);
        main.addView(obstacle);

        handler.post(new Runnable() {
            @Override
            public void run() {
                obstacle.setY(obstacle.getY() + 15);
                if (obstacle.getY() < main.getHeight()) {
                    if (checkCollision(obstacle, player)) {
                        gameOver = true;
                        try {
                            if (gameOverSound != null && !gameOverSound.isPlaying()) {
                                gameOverSound.seekTo(0);
                                gameOverSound.start();
                            }
                        } catch (IllegalStateException e) {
                            e.printStackTrace();
                        }

                        Toast.makeText(DodgeCollector.this, "Game Over! Score: " + score, Toast.LENGTH_SHORT).show();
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

        main.removeAllViews();
        main.addView(tvScore);
        main.addView(tvHighScore);
        main.addView(player);

        startGameLoop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (startSound != null) {
            startSound.release();
            startSound = null;
        }
        if (gameOverSound != null) {
            gameOverSound.release();
            gameOverSound = null;
        }
    }
}