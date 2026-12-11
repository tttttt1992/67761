package com.example.a6776;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int BUTTONS_PER_PAGE = 9;
    private static final int TOTAL_PAGES = 9;
    private static final int TOTAL_LEVELS = 81;

    private static final String PREFS = "progress";

    public static final String EXTRA_DIFFICULTY = "difficulty";
    public static final int DIFFICULTY_EASY   = 0;
    public static final int DIFFICULTY_MEDIUM = 1;
    public static final int DIFFICULTY_HARD   = 2;

    private int currentPage = 0;
    private int solvedCount = 0;
    private int difficulty = DIFFICULTY_EASY;

    private LinearLayout gridContainer;
    private TextView tvPage;
    private Button btnBack, btnForward, btnBottomBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        difficulty = getIntent().getIntExtra(EXTRA_DIFFICULTY, DIFFICULTY_EASY);

        gridContainer = findViewById(R.id.gridContainer);
        tvPage = findViewById(R.id.tvPage);
        btnBack = findViewById(R.id.btnBack);
        btnForward = findViewById(R.id.btnForward);
        btnBottomBack = findViewById(R.id.btnBottomBack);

        solvedCount = getSolvedCount();

        btnBack.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                renderPage();
            }
        });
        btnForward.setOnClickListener(v -> {
            if (currentPage < TOTAL_PAGES - 1) {
                currentPage++;
                renderPage();
            }
        });
        btnBottomBack.setOnClickListener(v -> finish());

        renderPage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        int newSolved = getSolvedCount();
        if (newSolved != solvedCount) {
            solvedCount = newSolved;
            renderPage();
        }
    }

    private String getProgressKey() {
        switch (difficulty) {
            case DIFFICULTY_MEDIUM: return "solved_medium";
            case DIFFICULTY_HARD:   return "solved_hard";
            default:                return "solved_easy";
        }
    }

    private int getSolvedCount() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        return prefs.getInt(getProgressKey(), 0);
    }

    private void renderPage() {
        gridContainer.removeAllViews();

        int a = currentPage + 1; // 1..9 (первое число примера на странице)

        int buttonSizePx = (int) (getResources().getDisplayMetrics().density * 100);
        int marginPx = (int) (getResources().getDisplayMetrics().density * 6);

        for (int row = 0; row < 3; row++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = marginPx;
            rowLayout.setLayoutParams(rowParams);

            for (int col = 0; col < 3; col++) {
                int b = row * 3 + col + 1;                 // 1..9
                final int levelNumber = (a - 1) * 9 + b;   // 1..81

                Button btn = new Button(this);
                btn.setText(String.valueOf(levelNumber));  // 👈 подпись 1..81
                btn.setTextSize(24);
                btn.setAllCaps(false);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        buttonSizePx, buttonSizePx);
                params.setMargins(marginPx, marginPx, marginPx, marginPx);
                btn.setLayoutParams(params);

                boolean unlocked = (levelNumber <= solvedCount + 1);
                btn.setEnabled(unlocked);

                if (!unlocked) {
                    btn.setTextColor(Color.GRAY);
                } else if (levelNumber <= solvedCount) {
                    btn.setTextColor(Color.parseColor("#2E7D32"));
                }

                final int finalA = a;
                final int finalB = b;
                btn.setOnClickListener(v -> openExample(finalA, finalB, levelNumber));

                rowLayout.addView(btn);
            }
            gridContainer.addView(rowLayout);
        }

        String diffName;
        switch (difficulty) {
            case DIFFICULTY_MEDIUM: diffName = "Средний"; break;
            case DIFFICULTY_HARD:   diffName = "Сложный"; break;
            default:                diffName = "Лёгкий";  break;
        }

        tvPage.setText(diffName + "  •  " + solvedCount + "/" + TOTAL_LEVELS
                + "  •  Стр. " + (currentPage + 1) + "/" + TOTAL_PAGES);
        btnBack.setEnabled(currentPage > 0);
        btnForward.setEnabled(currentPage < TOTAL_PAGES - 1);
    }

    private void openExample(int a, int b, int levelNumber) {
        Intent intent = new Intent(MainActivity.this, NumberActivity.class);
        intent.putExtra("a", a);
        intent.putExtra("b", b);
        intent.putExtra("levelNumber", levelNumber);
        intent.putExtra(EXTRA_DIFFICULTY, difficulty);
        startActivity(intent);
    }
}