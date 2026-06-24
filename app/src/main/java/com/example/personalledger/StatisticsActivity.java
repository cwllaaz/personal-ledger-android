package com.example.personalledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.personalledger.database.DBHelper;
import com.example.personalledger.model.CategoryTotal;
import com.example.personalledger.util.FormatUtils;

import java.util.List;

public class StatisticsActivity extends AppCompatActivity {
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        dbHelper = new DBHelper(this);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        showStatistics();
    }

    private void showStatistics() {
        LinearLayout container = findViewById(R.id.statisticsContainer);
        View empty = findViewById(R.id.tvStatisticsEmpty);
        List<CategoryTotal> totals = dbHelper.getCategoryTotals();
        double grandTotal = dbHelper.getTotalExpense();
        empty.setVisibility(totals.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (CategoryTotal item : totals) {
            View row = inflater.inflate(R.layout.item_statistic, container, false);
            int percent = grandTotal <= 0 ? 0 : (int) Math.round(item.getAmount() * 100 / grandTotal);
            ((TextView) row.findViewById(R.id.tvStatCategory)).setText(item.getCategory());
            ((TextView) row.findViewById(R.id.tvStatAmount)).setText(FormatUtils.money(item.getAmount()));
            ((TextView) row.findViewById(R.id.tvStatPercent)).setText(percent + "%");
            ((ProgressBar) row.findViewById(R.id.progressCategory)).setProgress(percent);
            container.addView(row);
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
