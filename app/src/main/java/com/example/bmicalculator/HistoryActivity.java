package com.example.bmicalculator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HistoryActivity extends AppCompatActivity {

    private ListView lvHistory;
    private Button btnClearHistory;
    private TextView tvEmptyHistory, tvHistoryCount;
    private SharedPreferences sharedPreferences;
    private List<BMIRecord> historyList;
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize views
        lvHistory = findViewById(R.id.lvHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        tvHistoryCount = findViewById(R.id.tvHistoryCount);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("BMIHistory", MODE_PRIVATE);

        // Load history
        loadHistory();

        btnClearHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showClearHistoryDialog();
            }
        });
    }

    private void loadHistory() {
        historyList = new ArrayList<>();
        Set<String> records = sharedPreferences.getStringSet("records", new HashSet<>());

        for (String recordStr : records) {
            BMIRecord record = BMIRecord.fromString(recordStr);
            if (record != null) {
                historyList.add(record);
            }
        }

        // Reverse to show newest first
        Collections.reverse(historyList);

        if (historyList.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            lvHistory.setVisibility(View.GONE);
            btnClearHistory.setEnabled(false);
            tvHistoryCount.setText("0 records");
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            lvHistory.setVisibility(View.VISIBLE);
            btnClearHistory.setEnabled(true);
            tvHistoryCount.setText(historyList.size() + " record" + (historyList.size() > 1 ? "s" : ""));

            adapter = new HistoryAdapter(this, historyList, new HistoryAdapter.OnDeleteClickListener() {
                @Override
                public void onDeleteClick(int position) {
                    deleteRecord(position);
                }
            });
            lvHistory.setAdapter(adapter);
        }
    }

    private void deleteRecord(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this BMI record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    BMIRecord recordToDelete = historyList.get(position);

                    // Get existing records
                    Set<String> records = sharedPreferences.getStringSet("records", new HashSet<>());
                    Set<String> updatedRecords = new HashSet<>(records);

                    // Remove the record
                    updatedRecords.remove(recordToDelete.toString());

                    // Save updated records
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putStringSet("records", updatedRecords);
                    editor.apply();

                    // Reload history
                    loadHistory();
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showClearHistoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All History")
                .setMessage("Are you sure you want to delete all BMI records? This action cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("records");
                    editor.apply();

                    loadHistory();
                    Toast.makeText(this, "All history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}