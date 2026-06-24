package com.example.personalledger.model;

public class Bill {
    private final long id;
    private final double amount;
    private final String category;
    private final String remark;
    private final long date;

    public Bill(long id, double amount, String category, String remark, long date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.remark = remark;
        this.date = date;
    }

    public long getId() { return id; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getRemark() { return remark; }
    public long getDate() { return date; }
}
