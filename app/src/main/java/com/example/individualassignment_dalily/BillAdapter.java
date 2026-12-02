package com.example.individualassignment_dalily;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

// Connects the list of bills to the ListView.

public class BillAdapter extends ArrayAdapter<Bill> {
    public BillAdapter(@NonNull Context context, @NonNull List<Bill> bills) {
        super(context, 0, bills);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
        }

        Bill bill = getItem(position);
        TextView tvMonth = convertView.findViewById(R.id.tvItemMonth);
        TextView tvFinal = convertView.findViewById(R.id.tvItemFinal);

        if (bill != null) {
            tvMonth.setText(bill.getMonth());
            tvFinal.setText(BillCalculator.money(bill.getFinalCost()));
        }

        return convertView;
    }
}
