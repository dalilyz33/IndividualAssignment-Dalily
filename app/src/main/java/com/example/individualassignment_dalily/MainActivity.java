package com.example.individualassignment_dalily;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Represents the home screen of the app
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private View cardResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        cardResult = findViewById(R.id.cardResult);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnRecords = findViewById(R.id.btnRecords);

        // Slider to choose rebate
        updateRebateLabel();
        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateRebateLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> save());

        btnRecords.setOnClickListener(v -> startActivity(new Intent(this, ListActivity.class)));
    }

    private double getRebate() {
        return sbRebate.getProgress() * 0.5;
    }

    private void updateRebateLabel() {
        tvRebate.setText(getString(R.string.rebate_label, BillCalculator.percent(getRebate())));
    }

    private int readUnits() {
        tilUnits.setError(null);
        String text = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();

        if (text.isEmpty()) {
            tilUnits.setError(getString(R.string.error_empty));
            return -1;
        }

        int units;

        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.error_range));
            return -1;
        }

        if (units < BillCalculator.MIN_UNITS || units > BillCalculator.MAX_UNITS) {
            tilUnits.setError(getString(R.string.error_range));
            return -1;
        }

        return units;
    }

    // Calculate and show results of the electricity bill including total charges and final cost after rebate
    private Bill calculate() {
        int units = readUnits();

        if (units < 0) {
            cardResult.setVisibility(View.GONE);
            return null;
        }

        double rebate = getRebate();
        double total = BillCalculator.totalCharges(units);
        double finalCost = BillCalculator.finalCost(total, rebate);

        tvTotal.setText(BillCalculator.money(total));
        tvFinal.setText(BillCalculator.money(finalCost));
        cardResult.setVisibility(View.VISIBLE);

        Bill bill = new Bill();
        bill.setMonth(spMonth.getSelectedItem().toString());
        bill.setUnit(units);
        bill.setTotalCharge(total);
        bill.setRebate(rebate);
        bill.setFinalCost(finalCost);
        return bill;
    }

    // Save bill
    private void save() {
        Bill bill = calculate();

        if (bill == null) {
            Toast.makeText(this, R.string.toast_fix_input, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            long id = db.insertBill(bill);
            if (id > 0) {
                Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.toast_save_failed,Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            android.util.Log.e("SAVE", "insert failed", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_records) {
            startActivity(new Intent(this, ListActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}