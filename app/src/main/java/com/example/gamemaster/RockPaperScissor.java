package com.example.gamemaster;

import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Random;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RockPaperScissor extends AppCompatActivity {

    private TextView tvResult, tvComputerChoice;
    private ImageView imgComputerChoice, imgRock, imgPaper, imgScissor;
    private Button backk;

    private MediaPlayer tapSound, winSound, loseSound, drawSound;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rock_paper_scissor);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvResult = findViewById(R.id.tvResult);
        tvComputerChoice = findViewById(R.id.tvComputerChoice);
        imgComputerChoice = findViewById(R.id.imgComputerChoice);
        imgRock = findViewById(R.id.imgRock);
        imgPaper = findViewById(R.id.imgPaper);
        imgScissor = findViewById(R.id.imgScissor);
        backk = findViewById(R.id.backk);

        tapSound = MediaPlayer.create(this, R.raw.click);
        winSound = MediaPlayer.create(this, R.raw.win);
        loseSound = MediaPlayer.create(this, R.raw.loss);
        drawSound = MediaPlayer.create(this, R.raw.draw);

        imgRock.setOnClickListener(v -> {
            if (tapSound != null) tapSound.start();
            playGame("Rock");
        });

        imgPaper.setOnClickListener(v -> {
            if (tapSound != null) tapSound.start();
            playGame("Paper");
        });

        imgScissor.setOnClickListener(v -> {
            if (tapSound != null) tapSound.start();
            playGame("Scissors");
        });

        backk.setOnClickListener(v -> finish()); // ✅ UI back button fix
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish(); // ✅ Hardware back button fix
    }

    private void playGame(String userChoice) {
        String[] choices = {"Rock", "Paper", "Scissors"};
        String computerChoice = choices[new Random().nextInt(3)];

        tvComputerChoice.setText("Computer chose: " + computerChoice);
        imgComputerChoice.setVisibility(View.VISIBLE);
        imgComputerChoice.setAlpha(0f);
        imgComputerChoice.animate().alpha(1f).setDuration(500).start();

        switch (computerChoice) {
            case "Rock":
                imgComputerChoice.setImageResource(R.drawable.rock);
                break;
            case "Paper":
                imgComputerChoice.setImageResource(R.drawable.paper);
                break;
            case "Scissors":
                imgComputerChoice.setImageResource(R.drawable.scissor);
                break;
            default:
                imgComputerChoice.setImageResource(R.drawable.rock);
        }

        String result;
        if (userChoice.equals(computerChoice)) {
            result = "It's a Draw!";
            if (drawSound != null) drawSound.start();
        } else if (
                (userChoice.equals("Rock") && computerChoice.equals("Scissors")) ||
                        (userChoice.equals("Paper") && computerChoice.equals("Rock")) ||
                        (userChoice.equals("Scissors") && computerChoice.equals("Paper"))
        ) {
            result = "🎉 You Win!";
            if (winSound != null) winSound.start();
        } else {
            result = "❌ You Lose!";
            if (loseSound != null) loseSound.start();
        }

        new Handler().postDelayed(() -> {
            tvResult.setText(result);
            tvResult.setTextColor(getResources().getColor(android.R.color.black));
            tvResult.setVisibility(View.VISIBLE);
        }, 600);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tapSound != null) tapSound.release();
        if (winSound != null) winSound.release();
        if (loseSound != null) loseSound.release();
        if (drawSound != null) drawSound.release();
    }
}