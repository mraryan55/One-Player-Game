package com.example.gamemaster;

import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class flipp extends AppCompatActivity {

    private ImageView headImage, tailImage, resultImage;
    private TextView resultText;
    private VideoView flipVideo;
    private String userChoice = "";
    private Button back;

    private MediaPlayer winSound, failSound, tapSound, startSound;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flip);

        headImage = findViewById(R.id.headImage);
        tailImage = findViewById(R.id.tailImage);
        resultImage = findViewById(R.id.resultImage);
        resultText = findViewById(R.id.resultText);
        flipVideo = findViewById(R.id.flipVideo);
        back = findViewById(R.id.back);

        winSound = MediaPlayer.create(this, R.raw.win);
        failSound = MediaPlayer.create(this, R.raw.loss);
        tapSound = MediaPlayer.create(this, R.raw.click);
        startSound = MediaPlayer.create(this, R.raw.start);

        playSound(startSound); // ✅ Play start sound safely

        headImage.setOnClickListener(v -> {
            playSound(tapSound);
            startToss("head");
        });

        tailImage.setOnClickListener(v -> {
            playSound(tapSound);
            startToss("tail");
        });

        back.setOnClickListener(v -> finish());
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    private void startToss(String choice) {
        userChoice = choice;

        headImage.setVisibility(View.GONE);
        tailImage.setVisibility(View.GONE);

        flipVideo.setVisibility(View.VISIBLE);
        flipVideo.setVideoURI(Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.flip));
        flipVideo.start();

        flipVideo.setOnCompletionListener(mp -> showResult());
    }

    private void showResult() {
        flipVideo.setVisibility(View.GONE);

        String result = new Random().nextBoolean() ? "head" : "tail";

        resultImage.setVisibility(View.VISIBLE);
        resultText.setVisibility(View.VISIBLE);

        resultImage.setImageResource(result.equals("head") ? R.drawable.head : R.drawable.tail);

        if (result.equals(userChoice)) {
            resultText.setText("🎉 Congratulations! You guessed right.");
            playSound(winSound);
        } else {
            resultText.setText("❌ Wrong guess. Try again!");
            playSound(failSound);
        }

        resultImage.postDelayed(this::resetGame, 2000);
    }

    private void resetGame() {
        resultImage.setVisibility(View.GONE);
        resultText.setVisibility(View.GONE);
        headImage.setVisibility(View.VISIBLE);
        tailImage.setVisibility(View.VISIBLE);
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
        releaseSound(failSound);
        releaseSound(tapSound);
        releaseSound(startSound);
    }

    private void releaseSound(MediaPlayer sound) {
        if (sound != null) {
            sound.release();
        }
    }
}