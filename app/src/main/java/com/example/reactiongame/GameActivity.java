package com.example.reactiongame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    Button[] buttons = new Button[10];
    TextView txtScore, txtTime;

    int activeButton = -1;
    int score = 0;
    Random random = new Random();

    int colorIndex = 0;
    int clicksForLevelUp = 0;
    int maxButtons = 4;
    int buttonSpeed = 1000;
    final int MAX_BUTTONS = 10;

    Handler handler = new Handler();
    Runnable changeButtonRunnable;

    int[] colors = {
            Color.GREEN,
            Color.BLUE,
            Color.RED,
            Color.MAGENTA,
            Color.CYAN,
            Color.YELLOW
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        txtScore = findViewById(R.id.txtScore);
        txtTime = findViewById(R.id.txtTime);

        for (int i = 0; i < buttons.length; i++) {
            int resID = getResources().getIdentifier("btn" + (i + 1), "id", getPackageName());
            buttons[i] = findViewById(resID);
            buttons[i].setVisibility(Button.INVISIBLE); // ابتدا مخفی
            int index = i;
            buttons[i].setOnClickListener(v -> checkAnswer(index));
        }

        startGame();
    }

    void startGame() {
        activateRandomButton();

        changeButtonRunnable = new Runnable() {
            @Override
            public void run() {
                activateRandomButton();
                handler.postDelayed(this, buttonSpeed);
            }
        };
        handler.postDelayed(changeButtonRunnable, buttonSpeed);

        new android.os.CountDownTimer(30000, 1000) {
            public void onTick(long millisUntilFinished) {
                txtTime.setText("Time: " + millisUntilFinished / 1000);
            }
            public void onFinish() {
                endGame();
            }
        }.start();
    }

    void activateRandomButton() {
        for (int i = 0; i < maxButtons; i++) {
            buttons[i].setBackgroundColor(Color.LTGRAY);
            buttons[i].setVisibility(Button.VISIBLE);
        }

        int newButton;
        do {
            newButton = random.nextInt(maxButtons);
        } while (newButton == activeButton);

        activeButton = newButton;
        buttons[activeButton].setBackgroundColor(colors[colorIndex]);
    }

    void checkAnswer(int index) {
        if (index == activeButton) {
            score++;
            txtScore.setText("Score: " + score);
            colorIndex++;
            if (colorIndex >= colors.length) colorIndex = 0;
            clicksForLevelUp++;
            if (clicksForLevelUp % 5 == 0) {
                increaseDifficulty();
            }

        } else {
            endGame();
        }
    }

    void increaseDifficulty() {
        if (buttonSpeed > 200) {
            buttonSpeed -= 100;
        }
        if (maxButtons < MAX_BUTTONS) {
            maxButtons++;
        }
        handler.removeCallbacks(changeButtonRunnable);
        handler.postDelayed(changeButtonRunnable, buttonSpeed);
    }

    void endGame() {
        handler.removeCallbacks(changeButtonRunnable);

        saveHighScore(score);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("score", score);
        startActivity(intent);
        finish();
    }

    void saveHighScore(int score) {
        SharedPreferences prefs = getSharedPreferences("game_prefs", MODE_PRIVATE);
        int highScore = prefs.getInt("high_score", 0);

        if (score > highScore) {
            prefs.edit().putInt("high_score", score).apply();
        }
    }
}
