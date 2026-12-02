package com.example.individualassignment_dalily;

import static android.provider.SyncStateContract.Helpers.update;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Shows the details of the bill on the screen.
public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "bill_id";

    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private DatabaseHelper db;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Saves into an offline database
        db = new DatabaseHelper(this);
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        bill = db.getBill(id);

        if (bill == null) {
           Toast.makeText(this, R.string.toast_not_found, Toast.LENGTH_SHORT).show();
           finish();
           return;
        }

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        // Choose or edit month
        String[] months = getResources().getStringArray(R.array.months);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(bill.getMonth())) {
                spMonth.setSelection(i);
                break;
            }
        }

        etUnits.setText(String.valueOf(bill.getUnit()));
        sbRebate.setProgress((int) Math.round(bill.getRebate() * 2));
        updateRebateLabel();
        showResult(bill.getTotalCharge(), bill.getFinalCost());

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                updateRebateLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });

        btnUpdate.setOnClickListener(v -> update());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private double getRebate() {
        return sbRebate.getProgress() * 0.5;
    }

    private void updateRebateLabel() {
        tvRebate.setText(getString(R.string.rebate_label, BillCalculator.percent(getRebate())));
    }

    // Shows the total charges and final cost after rebate
    private void showResult(double total, double finalCost) {
        tvTotal.setText(BillCalculator.money(total));
        tvFinal.setText(BillCalculator.money(finalCost));
    }

    // Update bill details
    private void update() {
        tilUnits.setError(null);
        String text = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();

        if (text.isEmpty()) {
            tilUnits.setError(getString(R.string.error_empty));
            return;
        }

        int units;

        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.error_range));
            return;
        }

        if (units < BillCalculator.MIN_UNITS || units > BillCalculator.MAX_UNITS) {
            tilUnits.setError(getString(R.string.error_range));
            return;
        }

        double rebate = getRebate();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);

        bill.setMonth(spMonth.getSelectedItem().toString());
        bill.setUnit(units);
        bill.setTotalCharge(total);
        bill.setRebate(rebate);
        bill.setFinalCost(finalCost);
        db.updateBill(bill);

        showResult(total, finalCost);
        Toast.makeText(this, R.string.toast_updated, Toast.LENGTH_SHORT).show();
    }

    // Confirm to delete a bill
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    db.deleteBill(bill.getId());
                    Toast.makeText(this, R.string.toast_deleted,Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
