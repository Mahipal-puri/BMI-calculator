package com.example.bmicalculator;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import java.util.List;

public class HistoryAdapter extends BaseAdapter {

    private Context context;
    private List<BMIRecord> historyList;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(int position);
    }

    public HistoryAdapter(Context context, List<BMIRecord> historyList, OnDeleteClickListener listener) {
        this.context = context;
        this.historyList = historyList;
        this.deleteClickListener = listener;
    }

    @Override
    public int getCount() {
        return historyList.size();
    }

    @Override
    public Object getItem(int position) {
        return historyList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.history_item, parent, false);
            holder = new ViewHolder();
            holder.tvHistoryBMI = convertView.findViewById(R.id.tvHistoryBMI);
            holder.tvHistoryDetails = convertView.findViewById(R.id.tvHistoryDetails);
            holder.tvHistoryCategory = convertView.findViewById(R.id.tvHistoryCategory);
            holder.tvHistoryDate = convertView.findViewById(R.id.tvHistoryDate);
            holder.btnDelete = convertView.findViewById(R.id.btnDelete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        BMIRecord record = historyList.get(position);

        // Set BMI value
        holder.tvHistoryBMI.setText(String.format("BMI: %.1f", record.getBmi()));
        holder.tvHistoryBMI.setTextColor(getCategoryColor(record.getBmi()));

        // Set details
        holder.tvHistoryDetails.setText(String.format("Height: %.0fcm | Weight: %.1fkg",
                record.getHeight(), record.getWeight()));

        // Set category
        holder.tvHistoryCategory.setText(record.getCategory());
        holder.tvHistoryCategory.setTextColor(getCategoryColor(record.getBmi()));

        // Set date
        holder.tvHistoryDate.setText(record.getDate());

        // Delete button click
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(position);
            }
        });

        return convertView;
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

    static class ViewHolder {
        TextView tvHistoryBMI;
        TextView tvHistoryDetails;
        TextView tvHistoryCategory;
        TextView tvHistoryDate;
        ImageButton btnDelete;
    }
}