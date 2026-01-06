package com.example.bmicalculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private EditText etHeight, etWeight;
    private Button btnCalculate, btnHistory;
    private MaterialCardView resultCard;
    private TextView tvBMIValue, tvBMICategory, tvBMIDescription;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("BMIHistory", MODE_PRIVATE);

        // Initialize views
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        resultCard = findViewById(R.id.resultCard);
        tvBMIValue = findViewById(R.id.tvBMIValue);
        tvBMICategory = findViewById(R.id.tvBMICategory);
        tvBMIDescription = findViewById(R.id.tvBMIDescription);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBMI();
            }
        });

        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });
    }

    private void calculateBMI() {
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both height and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double height = Double.parseDouble(heightStr);
            double weight = Double.parseDouble(weightStr);

            if (height <= 0 || weight <= 0) {
                Toast.makeText(this, "Please enter valid positive values", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert height from cm to meters
            double heightInMeters = height / 100;

            // Calculate BMI: weight (kg) / (height (m))^2
            double bmi = weight / (heightInMeters * heightInMeters);

            // Determine category
            String category = getBMICategory(bmi);
            String description = getBMIDescription(bmi);
            int categoryColor = getCategoryColor(bmi);

            // Display result
            tvBMIValue.setText(String.format("%.1f", bmi));
            tvBMICategory.setText(category);
            tvBMICategory.setTextColor(categoryColor);
            tvBMIDescription.setText(description);
            resultCard.setVisibility(View.VISIBLE);

            // Save to history
            saveBMIRecord(height, weight, bmi, category);

            Toast.makeText(this, "BMI calculated and saved!", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    private String getBMICategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi < 25) {
            return "Normal Weight";
        } else if (bmi < 30) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    private String getBMIDescription(double bmi) {
        if (bmi < 18.5) {
            return "You may need to gain weight. Consult a healthcare provider.";
        } else if (bmi < 25) {
            return "You have a healthy body weight. Keep it up!";
        } else if (bmi < 30) {
            return "You may need to lose some weight. Consider a healthier lifestyle.";
        } else {
            return "You should consult a healthcare provider for advice.";
        }
    }

    private int getCategoryColor(double bmi) {
        if (bmi < 18.5) {
            return Color.parseColor("#2196F3"); // Blue
        } else if (bmi < 25) {
            return Color.parseColor("#4CAF50"); // Green
        } else if (bmi < 30) {
            return Color.parseColor("#FF9800"); // Orange
        } else {
            return Color.parseColor("#F44336"); // Red
        }
    }

    private void saveBMIRecord(double height, double weight, double bmi, String category) {
        BMIRecord record = new BMIRecord(height, weight, bmi, category);

        // Get existing records
        Set<String> records = sharedPreferences.getStringSet("records", new HashSet<>());
        Set<String> updatedRecords = new HashSet<>(records);

        // Add new record
        updatedRecords.add(record.toString());

        // Save updated records
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet("records", updatedRecords);
        editor.apply();
    }
}