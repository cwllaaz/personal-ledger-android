package com.example.personalledger;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.personalledger.database.DBHelper;

public class AddBillActivity extends AppCompatActivity {
    private EditText amountInput;
    private EditText remarkInput;
    private Spinner categorySpinner;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bill);
        dbHelper = new DBHelper(this);
        amountInput = findViewById(R.id.etAmount);
        remarkInput = findViewById(R.id.etRemark);
        categorySpinner = findViewById(R.id.spinnerCategory);

        categorySpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, DBHelper.CATEGORIES));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveBill());
    }

    private void saveBill() {
        String rawAmount = amountInput.getText().toString().trim();
        if (TextUtils.isEmpty(rawAmount)) {
            amountInput.setError("请输入金额");
            amountInput.requestFocus();
            return;
        }

        final double amount;
        try {
            amount = Double.parseDouble(rawAmount);
        } catch (NumberFormatException e) {
            amountInput.setError("金额格式不正确");
            return;
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            amountInput.setError("金额必须大于0");
            return;
        }

        long id = dbHelper.insertBill(amount,
                categorySpinner.getSelectedItem().toString(),
                remarkInput.getText().toString().trim());
        if (id == -1) {
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "账单已保存", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
