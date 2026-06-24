package com.example.personalledger.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.personalledger.R;
import com.example.personalledger.model.Bill;
import com.example.personalledger.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {
    public interface OnBillLongClickListener { void onLongClick(Bill bill); }

    private final List<Bill> bills = new ArrayList<>();
    private final OnBillLongClickListener listener;

    public BillAdapter(OnBillLongClickListener listener) { this.listener = listener; }

    public void submitList(List<Bill> newBills) {
        bills.clear();
        bills.addAll(newBills);
        notifyDataSetChanged();
    }

    public Bill getItem(int position) { return bills.get(position); }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BillViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        Bill bill = bills.get(position);
        holder.icon.setText(FormatUtils.emoji(bill.getCategory()));
        holder.category.setText(bill.getCategory());
        holder.amount.setText(FormatUtils.money(bill.getAmount()));
        holder.date.setText(FormatUtils.date(bill.getDate()));
        String remark = bill.getRemark();
        holder.remark.setVisibility(remark == null || remark.trim().isEmpty() ? View.GONE : View.VISIBLE);
        holder.remark.setText(remark);
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(bill);
            return true;
        });
    }

    @Override
    public int getItemCount() { return bills.size(); }

    static class BillViewHolder extends RecyclerView.ViewHolder {
        final TextView icon, category, amount, date, remark;
        BillViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.tvIcon);
            category = itemView.findViewById(R.id.tvCategory);
            amount = itemView.findViewById(R.id.tvAmount);
            date = itemView.findViewById(R.id.tvDate);
            remark = itemView.findViewById(R.id.tvRemark);
        }
    }
}
