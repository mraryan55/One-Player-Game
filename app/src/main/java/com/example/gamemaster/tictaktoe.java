package com.example.gamemaster;

import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.View;

public class tictaktoe extends AppCompatActivity {

    boolean gameActive = true;
    int activePlayer = 0; // 0 - Player (X), 1 - Computer (O)
    int[] gameState = {2,2,2,2,2,2,2,2,2};

    int[][] winPositions = {
            {0,1,2}, {3,4,5}, {6,7,8},
            {0,3,6}, {1,4,7}, {2,5,8},
            {0,4,8}, {2,4,6}
    };

    MediaPlayer winSound, resetSound, tapSound, drawSound, startSound;
    Handler handler = new Handler();

    boolean firstGamePlayed = false;
    boolean computerFirstOnce = false; // ✅ Only once computer starts first

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tictaktoe);

        // Load sounds
        winSound = MediaPlayer.create(this, R.raw.win);
        tapSound = MediaPlayer.create(this, R.raw.click);
        drawSound = MediaPlayer.create(this, R.raw.draw);
        resetSound = MediaPlayer.create(this, R.raw.start);
        startSound = MediaPlayer.create(this, R.raw.start);

        if (startSound != null) startSound.start();

        findViewById(R.id.back).setOnClickListener(v -> finish());

        // First round: Player starts
        activePlayer = 0;
        updateStatus("Player's Turn - Tap to play");
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    public void playerTap(View view) {
        ImageView img = (ImageView) view;
        int tappedImage = Integer.parseInt(img.getTag().toString());

        if (!gameActive) {
            gameReset(null);
            return;
        }

        if (activePlayer != 0 || gameState[tappedImage] != 2) return;

        if (tapSound != null) tapSound.start();
        gameState[tappedImage] = activePlayer;
        img.setTranslationY(-1000f);
        img.setImageResource(R.drawable.x);
        img.animate().translationYBy(1000f).setDuration(300);

        if (checkWinner()) return;

        activePlayer = 1;
        updateStatus("Computer's Turn...");
        handler.postDelayed(this::computerMove, 500);
    }

    private void computerMove() {
        if (!gameActive || activePlayer != 1) return;

        int[] imageIds = {
                R.id.imageView0, R.id.imageView1, R.id.imageView2,
                R.id.imageView3, R.id.imageView4, R.id.imageView5,
                R.id.imageView6, R.id.imageView7, R.id.imageView8
        };

        // 1) Try to win
        for (int[] wp : winPositions) {
            if (gameState[wp[0]] == 1 && gameState[wp[1]] == 1 && gameState[wp[2]] == 2) { placeMove(wp[2], imageIds); return; }
            if (gameState[wp[0]] == 1 && gameState[wp[2]] == 1 && gameState[wp[1]] == 2) { placeMove(wp[1], imageIds); return; }
            if (gameState[wp[1]] == 1 && gameState[wp[2]] == 1 && gameState[wp[0]] == 2) { placeMove(wp[0], imageIds); return; }
        }

        // 2) Block player
        for (int[] wp : winPositions) {
            if (gameState[wp[0]] == 0 && gameState[wp[1]] == 0 && gameState[wp[2]] == 2) { placeMove(wp[2], imageIds); return; }
            if (gameState[wp[0]] == 0 && gameState[wp[2]] == 0 && gameState[wp[1]] == 2) { placeMove(wp[1], imageIds); return; }
            if (gameState[wp[1]] == 0 && gameState[wp[2]] == 0 && gameState[wp[0]] == 2) { placeMove(wp[0], imageIds); return; }
        }

        // 3) Prefer center, corners, then sides
        int[] preferredOrder = {4, 0, 2, 6, 8, 1, 3, 5, 7};
        for (int idx : preferredOrder) {
            if (gameState[idx] == 2) {
                placeMove(idx, imageIds);
                return;
            }
        }
    }

    private void placeMove(int index, int[] imageIds) {
        gameState[index] = 1;
        ImageView img = findViewById(imageIds[index]);
        img.setImageResource(R.drawable.o);
        img.setTranslationY(-1000f);
        img.animate().translationYBy(1000f).setDuration(300);

        if (checkWinner()) return;

        activePlayer = 0;
        updateStatus("Player's Turn - Tap to play");
    }

    private boolean checkWinner() {
        for (int[] winPosition : winPositions) {
            if (gameState[winPosition[0]] == gameState[winPosition[1]] &&
                    gameState[winPosition[1]] == gameState[winPosition[2]] &&
                    gameState[winPosition[0]] != 2) {

                gameActive = false;
                String winnerStr = (gameState[winPosition[0]] == 0) ? "Player has won!" : "Computer has won!";
                updateStatus(winnerStr);
                if (winSound != null) winSound.start();

                firstGamePlayed = true;
                return true;
            }
        }

        boolean draw = true;
        for (int state : gameState) {
            if (state == 2) { draw = false; break; }
        }

        if (draw) {
            gameActive = false;
            updateStatus("It's a Draw!");
            if (drawSound != null) drawSound.start();
            firstGamePlayed = true;
            return true;
        }

        return false;
    }

    public void gameReset(View view) {
        gameActive = true;

        // ✅ Only once computer starts first
        if (!computerFirstOnce && firstGamePlayed) {
            activePlayer = 1;
            computerFirstOnce = true;
        } else {
            activePlayer = 0;
        }

        for (int i = 0; i < gameState.length; i++) gameState[i] = 2;

        int[] imageIds = {
                R.id.imageView0, R.id.imageView1, R.id.imageView2,
                R.id.imageView3, R.id.imageView4, R.id.imageView5,
                R.id.imageView6, R.id.imageView7, R.id.imageView8
        };

        for (int id : imageIds) {
            ImageView img = findViewById(id);
            img.setImageResource(0);
        }

        if (resetSound != null) resetSound.start();

        if (activePlayer == 0) {
            updateStatus("Player's Turn - Tap to play");
        } else {
            updateStatus("Computer's Turn...");
            handler.postDelayed(this::computerMove, 500);
        }
    }

    private void updateStatus(String message) {
        TextView status = findViewById(R.id.status);
        status.setText(message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (winSound != null) winSound.release();
        if (tapSound != null) tapSound.release();
        if (drawSound != null) drawSound.release();
        if (resetSound != null) resetSound.release();
        if (startSound != null) startSound.release();
    }
}