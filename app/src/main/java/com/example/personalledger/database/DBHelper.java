package com.example.personalledger.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.personalledger.model.Bill;
import com.example.personalledger.model.CategoryTotal;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "personal_ledger.db";
    private static final int DB_VERSION = 1;
    public static final String[] CATEGORIES = {"餐饮", "购物", "交通", "娱乐", "其他"};

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "amount REAL NOT NULL CHECK(amount > 0)," +
                "category TEXT NOT NULL," +
                "remark TEXT," +
                "date INTEGER NOT NULL," +
                "image_uri TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    public long insertBill(double amount, String category, String remark) {
        ContentValues values = new ContentValues();
        values.put("amount", amount);
        values.put("category", category);
        values.put("remark", remark);
        values.put("date", System.currentTimeMillis());
        return getWritableDatabase().insert("bills", null, values);
    }

    public boolean deleteBill(long id) {
        return getWritableDatabase().delete("bills", "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    public List<Bill> getBills(String category, String month) {
        List<Bill> result = new ArrayList<>();
        List<String> where = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (category != null && !category.equals("全部类别")) {
            where.add("category=?");
            args.add(category);
        }
        if (month != null && !month.equals("全部月份")) {
            where.add("strftime('%Y年%m月', date/1000, 'unixepoch', 'localtime')=?");
            args.add(month);
        }

        String selection = where.isEmpty() ? null : android.text.TextUtils.join(" AND ", where);
        try (Cursor cursor = getReadableDatabase().query(
                "bills", null, selection, args.toArray(new String[0]),
                null, null, "date DESC")) {
            while (cursor.moveToNext()) {
                result.add(new Bill(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getString(cursor.getColumnIndexOrThrow("remark")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("date"))));
            }
        }
        return result;
    }

    public double getTotalExpense() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount), 0) FROM bills", null)) {
            return cursor.moveToFirst() ? cursor.getDouble(0) : 0;
        }
    }

    public List<String> getMonths() {
        List<String> months = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT DISTINCT strftime('%Y年%m月', date/1000, 'unixepoch', 'localtime') AS month " +
                        "FROM bills ORDER BY month DESC", null)) {
            while (cursor.moveToNext()) months.add(cursor.getString(0));
        }
        return months;
    }

    public List<CategoryTotal> getCategoryTotals() {
        List<CategoryTotal> totals = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT category, SUM(amount) AS total FROM bills GROUP BY category ORDER BY total DESC", null)) {
            while (cursor.moveToNext()) {
                totals.add(new CategoryTotal(cursor.getString(0), cursor.getDouble(1)));
            }
        }
        return totals;
    }
}
