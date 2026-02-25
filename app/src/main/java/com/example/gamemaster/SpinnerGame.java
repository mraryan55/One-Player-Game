package com.example.gamemaster;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Random;
import androidx.appcompat.app.AppCompatActivity;

public class SpinnerGame extends AppCompatActivity {

    private ImageView spinnerWheel;
    private Button btnSpin;
    private TextView tvResult;

    private String[] results = {
            "17", "61", "29", "5", "47", "43", "53", "59", "67", "71",
            "73", "83", "89", "97", "3", "2", "7", "11", "13", "19"
    };

    private int lastAngle = 0;
    private final int SEGMENT_COUNT = 20;

    private MediaPlayer tapSound, winSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spinner_game);

        spinnerWheel = findViewById(R.id.spinnerWheel);
        btnSpin = findViewById(R.id.btnSpin);
        tvResult = findViewById(R.id.tvResult);

        tapSound = MediaPlayer.create(this, R.raw.click);
        winSound = MediaPlayer.create(this, R.raw.win);

        btnSpin.setOnClickListener(v -> {
            tapSound.start(); // 🔘 Play tap sound
            spinWheel();
        });
    }

    private void spinWheel() {
        Random random = new Random();
        int spinDegrees = random.nextInt(360); // random angle between 0–359
        int finalAngle = spinDegrees + 360 * 5; // 5 full rotations

        RotateAnimation rotate = new RotateAnimation(
                lastAngle,
                finalAngle,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        rotate.setDuration(3000);
        rotate.setFillAfter(true);
        spinnerWheel.startAnimation(rotate);
        lastAngle = finalAngle % 360;

        rotate.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                int pointerAngle = lastAngle % 360;
                int segmentSize = 360 / SEGMENT_COUNT;
                int resultIndex = (SEGMENT_COUNT - (pointerAngle / segmentSize)) % SEGMENT_COUNT;

                String result = results[resultIndex];
                tvResult.setText("Result: " + result);
                winSound.start(); // 🎉 Play win sound
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tapSound != null) {
            tapSound.release();
            tapSound = null;
        }
        if (winSound != null) {
            winSound.release();
            winSound = null;
        }
    }
}