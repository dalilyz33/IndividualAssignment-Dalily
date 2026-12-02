package com.example.individualassignment_dalily;

// A Bill java class consists of attributes such as id, month, unit, totalCharge, rebate, and finalCost.

public class Bill {
    private int id;
    private String month;
    private int unit;
    private double totalCharge;
    private double rebate;
    private double finalCost;

    public Bill() {}

    public Bill(int id, String month, int unit, double totalCharge, double rebate, double finalCost) {
        this.id = id;
        this.month = month;
        this.unit = unit;
        this.totalCharge = totalCharge;
        this.rebate = rebate;
        this.finalCost = finalCost;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public int getUnit() {
        return unit;
    }

    public void setUnit(int unit)  {
        this.unit = unit;
    }

    public double getTotalCharge() {
        return totalCharge;
    }

    public void setTotalCharge(double totalCharge) {
        this.totalCharge = totalCharge;
    }

    public double getRebate() {
        return rebate;
    }

    public void setRebate(double rebate) {
        this.rebate = rebate;
    }

    public double getFinalCost() {
        return finalCost;
    }

    public void setFinalCost(double finalCost) {
        this.finalCost = finalCost;
    }
}
