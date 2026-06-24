package com.example.personalledger;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.personalledger.adapter.BillAdapter;
import com.example.personalledger.database.DBHelper;
import com.example.personalledger.model.Bill;
import com.example.personalledger.util.FormatUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private DBHelper dbHelper;
    private BillAdapter adapter;
    private Spinner categorySpinner;
    private Spinner monthSpinner;
    private TextView totalText;
    private View emptyText;
    private String selectedMonth = "全部月份";

    private final ActivityResultLauncher<Intent> addBillLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> refreshAll());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DBHelper(this);
        totalText = findViewById(R.id.tvTotal);
        emptyText = findViewById(R.id.tvEmpty);
        categorySpinner = findViewById(R.id.spinnerFilterCategory);
        monthSpinner = findViewById(R.id.spinnerFilterMonth);

        setupFilters();
        setupList();
        findViewById(R.id.btnAdd).setOnClickListener(v ->
                addBillLauncher.launch(new Intent(this, AddBillActivity.class)));
        findViewById(R.id.btnStatistics).setOnClickListener(v ->
                startActivity(new Intent(this, StatisticsActivity.class)));
        refreshAll();
    }

    private void setupFilters() {
        List<String> categories = new ArrayList<>();
        categories.add("全部类别");
        categories.addAll(Arrays.asList(DBHelper.CATEGORIES));
        categorySpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        };
        categorySpinner.setOnItemSelectedListener(listener);
        monthSpinner.setOnItemSelectedListener(listener);
    }

    private void setupList() {
        RecyclerView recyclerView = findViewById(R.id.recyclerBills);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BillAdapter(this::confirmDelete);
        recyclerView.setAdapter(adapter);

        ItemTouchHelper helper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(RecyclerView rv, RecyclerView.ViewHolder a, RecyclerView.ViewHolder b) {
                return false;
            }
            @Override public void onSwiped(RecyclerView.ViewHolder holder, int direction) {
                confirmDelete(adapter.getItem(holder.getBindingAdapterPosition()));
            }
        });
        helper.attachToRecyclerView(recyclerView);
    }

    private void refreshAll() {
        totalText.setText(getString(R.string.total_format, FormatUtils.money(dbHelper.getTotalExpense())));
        refreshMonthSpinner();
        refreshList();
    }

    private void refreshMonthSpinner() {
        Object current = monthSpinner.getSelectedItem();
        if (current != null) selectedMonth = current.toString();
        List<String> months = new ArrayList<>();
        months.add("全部月份");
        months.addAll(dbHelper.getMonths());
        monthSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months));
        int index = months.indexOf(selectedMonth);
        monthSpinner.setSelection(Math.max(index, 0));
    }

    private void refreshList() {
        if (adapter == null || categorySpinner.getSelectedItem() == null || monthSpinner.getSelectedItem() == null) return;
        List<Bill> bills = dbHelper.getBills(categorySpinner.getSelectedItem().toString(),
                monthSpinner.getSelectedItem().toString());
        adapter.submitList(bills);
        emptyText.setVisibility(bills.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDelete(Bill bill) {
        new AlertDialog.Builder(this)
                .setTitle("删除账单")
                .setMessage("确定删除这笔" + bill.getCategory() + "支出吗？")
                .setNegativeButton("取消", (dialog, which) -> refreshList())
                .setPositiveButton("删除", (dialog, which) -> {
                    if (dbHelper.deleteBill(bill.getId())) {
                        Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                        refreshAll();
                    }
                }).setOnCancelListener(dialog -> refreshList()).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) refreshAll();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
