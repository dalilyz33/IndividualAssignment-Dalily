package com.example.individualassignment_dalily;

import java.util.Locale;

// Calculates the four-block tariff, rebate deduction, and handles the money formatting (RM0.00) and percentage.
public class BillCalculator {
    public static final int MIN_UNITS = 1;
    public static final int MAX_UNITS = 1000;

    public static double totalCharges(int kwh) {
        int block1 = Math.min(kwh, 200);
        int block2 = Math.min(Math.max(kwh-200, 0), 100);
        int block3 = Math.min(Math.max(kwh-300, 0), 300);
        int block4 = Math.max(kwh-600, 0);
        return block1*0.218 + block2*0.334 + block3*0.516 + block4*0.546;
    }

    public static double finalCost(double total, double rebatePercent) {
        return total - (total*rebatePercent / 100.0);
    }

    public static String money(double value) {
        return String.format(Locale.US, "RM %.2f", value);
    }

    public static String percent(double value) {
        if (value == Math.floor(value)) {
            return String.format(Locale.US, "%.1f%%", value);
        }

        return String.format(Locale.US, "%.1f%%", value);
    }
}
