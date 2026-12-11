package com.example.a6776;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class NumberActivity extends AppCompatActivity {

    private static final String PREFS = "progress";

    /** Вероятность появления правильного ответа */
    private static final double CORRECT_CHANCE = 0.25;

    // Параметры, зависящие от сложности
    private long spawnInterval;
    private long fallDuration;
    private int  maxOnScreen;

    private FrameLayout fallContainer;
    private TextView tvExample;
    private int correctAnswer;
    private int exampleA, exampleB;
    private int levelNumber;
    private int difficulty;

    private Handler spawnHandler;
    private Runnable spawnRunnable;
    private boolean answeredCorrectly = false;

    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_number);

        // Данные из Intent
        exampleA = getIntent().getIntExtra("a", 2);
        exampleB = getIntent().getIntExtra("b", 1);
        levelNumber = getIntent().getIntExtra("levelNumber", 1);
        correctAnswer = exampleA * exampleB;

        difficulty = getIntent().getIntExtra(MainActivity.EXTRA_DIFFICULTY,
                MainActivity.DIFFICULTY_EASY);
        applyDifficulty(difficulty);

        // UI
        tvExample = findViewById(R.id.tvExample);
        tvExample.setText(exampleA + " × " + exampleB);
        tvExample.setTextColor(Color.parseColor("#3F51B5"));

        fallContainer = findViewById(R.id.fallContainer);

        Button btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> finish());

        // Запуск падения
        fallContainer.post(this::startInfiniteFall);
    }

    /**
     * Параметры под уровень сложности
     */
    private void applyDifficulty(int difficulty) {
        switch (difficulty) {
            case MainActivity.DIFFICULTY_HARD:
                spawnInterval = 300;
                fallDuration  = 2500;
                maxOnScreen   = 30;
                break;
            case MainActivity.DIFFICULTY_MEDIUM:
                spawnInterval = 500;
                fallDuration  = 3500;
                maxOnScreen   = 25;
                break;
            case MainActivity.DIFFICULTY_EASY:
            default:
                spawnInterval = 800;
                fallDuration  = 5000;
                maxOnScreen   = 15;
                break;
        }
    }

    /**
     * С вероятностью CORRECT_CHANCE возвращает правильный ответ,
     * иначе — неверный рядом с правильным.
     */
    private int pickRandomValue() {
        if (random.nextDouble() < CORRECT_CHANCE) {
            return correctAnswer;
        }
        int wrong;
        do {
            wrong = correctAnswer + random.nextInt(11) - 5;
            if (wrong <= 0) wrong = correctAnswer + 1 + random.nextInt(5);
        } while (wrong == correctAnswer);
        return wrong;
    }

    /**
     * Бесконечный спавн чисел
     */
    private void startInfiniteFall() {
        spawnHandler = new Handler(Looper.getMainLooper());

        spawnRunnable = new Runnable() {
            @Override
            public void run() {
                if (answeredCorrectly) return;
                if (fallContainer.getChildCount() < maxOnScreen) {
                    createFallingNumber(pickRandomValue());
                }
                spawnHandler.postDelayed(this, spawnInterval);
            }
        };

        spawnHandler.post(spawnRunnable);
    }

    /**
     * Создаёт одно падающее число
     */
    private void createFallingNumber(final int value) {
        final TextView numberView = new TextView(this);
        numberView.setText(String.valueOf(value));
        numberView.setTextSize(32);
        numberView.setTypeface(null, Typeface.BOLD);
        numberView.setTextColor(Color.parseColor("#3F51B5"));
        numberView.setGravity(Gravity.CENTER);

        int size = (int) (getResources().getDisplayMetrics().density * 72);

        int containerWidth = fallContainer.getWidth() > 0
                ? fallContainer.getWidth()
                : getResources().getDisplayMetrics().widthPixels;

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        int maxLeft = Math.max(0, containerWidth - size);
        params.leftMargin = random.nextInt(maxLeft + 1);
        params.topMargin = -size;
        numberView.setLayoutParams(params);

        // Клик по числу
        numberView.setOnClickListener(v -> {
            if (answeredCorrectly) return;

            if (value == correctAnswer) {
                answeredCorrectly = true;
                stopFalling();
                saveProgress();
                flyToExample(numberView, value);
            } else {
                numberView.setTextColor(Color.parseColor("#C62828"));
                numberView.setBackgroundColor(Color.parseColor("#FFCDD2"));
                Toast.makeText(this, "Неверно", Toast.LENGTH_SHORT).show();
                numberView.animate().cancel();
            }
        });

        fallContainer.addView(numberView);

        // Падение
        int containerHeight = fallContainer.getHeight() > 0
                ? fallContainer.getHeight()
                : getResources().getDisplayMetrics().heightPixels / 2;

        ObjectAnimator animator = ObjectAnimator.ofFloat(
                numberView, "translationY", 0f, containerHeight);
        animator.setDuration(fallDuration);
        animator.start();

        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (numberView.getParent() == fallContainer) {
                    fallContainer.removeView(numberView);
                }
            }
        });
    }

    /**
     * Сохраняем прогресс в ключ, соответствующий сложности
     */
    private void saveProgress() {
        String key;
        switch (difficulty) {
            case MainActivity.DIFFICULTY_MEDIUM: key = "solved_medium"; break;
            case MainActivity.DIFFICULTY_HARD:   key = "solved_hard";   break;
            default:                             key = "solved_easy";   break;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int solved = prefs.getInt(key, 0);
        if (levelNumber == solved + 1) {
            prefs.edit().putInt(key, solved + 1).apply();
        }
    }

    /**
     * Останавливает спавн и замораживает уже падающие числа
     */
    private void stopFalling() {
        if (spawnHandler != null && spawnRunnable != null) {
            spawnHandler.removeCallbacks(spawnRunnable);
        }
        for (int i = 0; i < fallContainer.getChildCount(); i++) {
            View child = fallContainer.getChildAt(i);
            child.animate().cancel();
            child.clearAnimation();
        }
    }

    /**
     * Правильное число летит к примеру:
     * "3 × 5" → "3 × 5 = 15", затем показываем окно успеха
     */
    private void flyToExample(final TextView numberView, final int value) {
        numberView.animate().cancel();

        int[] exampleLoc = new int[2];
        tvExample.getLocationOnScreen(exampleLoc);

        int[] numberLoc = new int[2];
        numberView.getLocationOnScreen(numberLoc);

        float targetX = exampleLoc[0] + tvExample.getWidth() - numberView.getWidth() / 2f;
        float targetY = exampleLoc[1] + tvExample.getHeight() / 2f - numberView.getHeight() / 2f;

        float deltaX = targetX - numberLoc[0];
        float deltaY = targetY - numberLoc[1];

        numberView.setTranslationY(0f);

        numberView.animate()
                .translationX(deltaX)
                .translationY(deltaY)
                .scaleX(1.2f)
                .scaleY(1.2f)
                .setDuration(600)
                .withEndAction(() -> {
                    tvExample.setText(exampleA + " × " + exampleB + " = " + value);
                    tvExample.setTextColor(Color.parseColor("#2E7D32"));
                    fallContainer.removeView(numberView);
                    showSuccessDialog();
                })
                .start();
    }

    /**
     * Диалог «Пример решён правильно» с кнопкой «Назад»
     */
    private void showSuccessDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Пример решён правильно")
                .setMessage(exampleA + " × " + exampleB + " = " + correctAnswer)
                .setCancelable(false)
                .setPositiveButton("Назад", (dialog, which) -> {
                    dialog.dismiss();
                    finish();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (spawnHandler != null && spawnRunnable != null) {
            spawnHandler.removeCallbacks(spawnRunnable);
        }
        if (fallContainer != null) {
            fallContainer.removeAllViews();
        }
    }
}