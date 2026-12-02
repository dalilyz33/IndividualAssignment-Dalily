package com.example.individualassignment_dalily;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

// Creates and manages a database on the phone.
// Allows to insert, update, read all, delete, and read one of the records in the database.

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "electricity.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "bills";
    private static final String ID = "id";
    private static final String MONTH = "month";
    private static final String UNIT = "unit";
    private static final String TOTAL_CHARGE = "total_charge";
    private static final String REBATE = "rebate";
    private static final String FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + MONTH + " TEXT NOT NULL, "
                + UNIT + " INTEGER NOT NULL, "
                + TOTAL_CHARGE + " REAL NOT NULL, "
                + REBATE + " REAL NOT NULL, "
                + FINAL_COST + " REAL NOT NULL)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put(MONTH,b.getMonth());
        v.put(UNIT, b.getUnit());
        v.put(TOTAL_CHARGE, b.getTotalCharge());
        v.put(REBATE, b.getRebate());
        v.put(FINAL_COST, b.getFinalCost());
        return v;
    }

    private Bill fromCursor(Cursor c) {
        return new Bill(
                c.getInt(c.getColumnIndexOrThrow(ID)),
                c.getString(c.getColumnIndexOrThrow(MONTH)),
                c.getInt(c.getColumnIndexOrThrow(UNIT)),
                c.getDouble(c.getColumnIndexOrThrow(TOTAL_CHARGE)),
                c.getDouble(c.getColumnIndexOrThrow(REBATE)),
                c.getDouble(c.getColumnIndexOrThrow(FINAL_COST))
        );
    }

    public long insertBill(Bill b) {
        return getWritableDatabase().insertOrThrow(TABLE, null, toValues(b));
    }

    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null, ID + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }

        c.close();
        return list;
    }

    public Bill getBill(int id) {
        Cursor c = getReadableDatabase().query(TABLE, null, ID + "=?", new String[]{
                String.valueOf(id)
        }, null, null, null);

        Bill b = null;

        if (c.moveToFirst()) {
            b = fromCursor(c);
        }

        c.close();
        return b;
    }

    public int updateBill(Bill b) {
        return getWritableDatabase().update(TABLE, toValues(b), ID + "=?",
                new String[] {
                        String.valueOf(b.getId())
                });
    }

    public int deleteBill(int id) {
        return getWritableDatabase().delete(TABLE, ID + "=?", new String[] {
                String.valueOf(id)
        });
    }
}
