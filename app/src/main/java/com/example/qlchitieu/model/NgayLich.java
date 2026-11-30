package com.example.qlchitieu.model;

public class NgayLich {
    private final int dayNumber;
    private final double totalExpense;
    private final double totalIncome;
    private final String dateStr; // yyyy-MM-dd
    private final boolean isCurrentMonth;

    public NgayLich(int dayNumber, double totalExpense, double totalIncome, String dateStr, boolean isCurrentMonth) {
        this.dayNumber = dayNumber;
        this.totalExpense = totalExpense;
        this.totalIncome = totalIncome;
        this.dateStr = dateStr;
        this.isCurrentMonth = isCurrentMonth;
    }

    public NgayLich(int dayNumber, double totalExpense, String dateStr, boolean isCurrentMonth) {
        this(dayNumber, totalExpense, 0, dateStr, isCurrentMonth);
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public String getDateStr() {
        return dateStr;
    }

    public boolean isCurrentMonth() {
        return isCurrentMonth;
    }
}
