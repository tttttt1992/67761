package com.example.a6776;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    private static final String PREFS = "progress";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        Button btnStart = findViewById(R.id.btnStart);
        Button btnReset = findViewById(R.id.btnReset);

        // Старт: выбор сложности → экран уровней
        btnStart.setOnClickListener(v -> showDifficultyDialog());

        // Сброс прогресса с подтверждением
        btnReset.setOnClickListener(v -> showResetDialog());
    }

    /**
     * Диалог выбора сложности перед стартом
     */
    private void showDifficultyDialog() {
        final String[] options = {"Лёгкий", "Средний", "Сложный"};
        new AlertDialog.Builder(this)
                .setTitle("Выберите сложность")
                .setItems(options, (dialog, which) -> {
                    int difficulty;
                    switch (which) {
                        case 1: difficulty = MainActivity.DIFFICULTY_MEDIUM; break;
                        case 2: difficulty = MainActivity.DIFFICULTY_HARD;   break;
                        default: difficulty = MainActivity.DIFFICULTY_EASY;  break;
                    }

                    Intent intent = new Intent(StartActivity.this, MainActivity.class);
                    intent.putExtra(MainActivity.EXTRA_DIFFICULTY, difficulty);
                    startActivity(intent);
                })
                .setCancelable(true)
                .show();
    }

    /**
     * Диалог подтверждения сброса прогресса: Да / Нет.
     * Очищает прогресс для всех трёх сложностей.
     */
    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Сброс прогресса")
                .setMessage("Точно ли вы хотите удалить сохранение?")
                .setPositiveButton("Да", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
                    prefs.edit()
                            .putInt("solved_easy", 0)
                            .putInt("solved_medium", 0)
                            .putInt("solved_hard", 0)
                            .apply();
                    Toast.makeText(this, "Прогресс сброшен", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Нет", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }
}