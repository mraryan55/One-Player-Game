package com.example.gamemaster;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// ✅ Import AdMob only if you want ads
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {

    ImageView img1, img2, img3, img4, img5, img6, img7, img8, img9, img10, img11, img12;
    AdView adView; // ✅ Optional

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Apply window insets
        View mainView = findViewById(R.id.mainLayout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // ✅ Initialize AdMob (only if ads are enabled)
        MobileAds.initialize(this, initializationStatus -> {});
        adView = findViewById(R.id.adView);
        if (adView != null) {
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
        }

        // Initialize image views
        img1 = findViewById(R.id.img1);
        img2 = findViewById(R.id.img2);
        img3 = findViewById(R.id.img3);
        img4 = findViewById(R.id.img4);
        img5 = findViewById(R.id.img5);
        img6 = findViewById(R.id.img6);
        img7 = findViewById(R.id.img7);
        img8 = findViewById(R.id.img8);
        img9 = findViewById(R.id.img9);
        img10 = findViewById(R.id.img10);
        img11 = findViewById(R.id.img11);
        img12 = findViewById(R.id.img12);

        // Set click listeners
        img1.setOnClickListener(v -> openGame(AvoidObstaclesActivity.class));
        img2.setOnClickListener(v -> openGame(DodgeCollector.class));
        img7.setOnClickListener(v -> openGame(RockPaperScissor.class));
        img4.setOnClickListener(v -> openGame(Jump.class));
        img5.setOnClickListener(v -> openGame(flipp.class));
        img6.setOnClickListener(v -> openGame(ColorTapGame.class));
        img3.setOnClickListener(v -> openGame(QuickTab.class));
        img8.setOnClickListener(v -> openGame(tictaktoe.class));
        img9.setOnClickListener(v -> openGame(MathQuiz.class));
        img10.setOnClickListener(v -> openGame(Game.class));
        img11.setOnClickListener(v -> openGame(SpinnerGame.class));
        img12.setOnClickListener(v -> openGame(HangMan.class));
    }

    private void openGame(Class<?> activityClass) {
        try {
            Intent intent = new Intent(MainActivity.this, activityClass);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Activity not found", Toast.LENGTH_SHORT).show();
        }
    }
}