package com.example.individualassignment_dalily;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.jspecify.annotations.NonNull;

import java.util.List;

// Shows the list of saved bills on the screen.
// Loads every record from the database into a ListView and opens the detail page when a row is tapped.
public class ListActivity extends AppCompatActivity {

    private ListView lv;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        lv = findViewById(R.id.listBills);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        lv.setEmptyView(tvEmpty);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Bill bill = (Bill) parent.getItemAtPosition(position);
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ID, bill.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Bill> bills = db.getAllBills();
        lv.setAdapter(new BillAdapter(this, bills));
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