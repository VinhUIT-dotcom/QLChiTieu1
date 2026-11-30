package com.example.qlchitieu.model;

public class GiaoDich {
    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_EXPENSE = "EXPENSE";

    private int id;
    private double amount;
    private String type;
    private int categoryId;
    private String categoryName;
    private int walletId;
    private String walletName;
    private String note;
    private String date; // yyyy-MM-dd

    public GiaoDich() {
    }

    public GiaoDich(int id, double amount, String type, int categoryId, String categoryName,
                    int walletId, String walletName, String note, String date) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.walletId = walletId;
        this.walletName = walletName;
        this.note = note;
        this.date = date;
    }

    public GiaoDich(double amount, String type, int categoryId, int walletId, String note, String date) {
        this.amount = amount;
        this.type = type;
        this.categoryId = categoryId;
        this.walletId = walletId;
        this.note = note;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getWalletId() {
        return walletId;
    }

    public void setWalletId(int walletId) {
        this.walletId = walletId;
    }

    public String getWalletName() {
        return walletName;
    }

    public void setWalletName(String walletName) {
        this.walletName = walletName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
