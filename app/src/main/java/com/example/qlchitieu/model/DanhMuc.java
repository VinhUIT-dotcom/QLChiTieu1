package com.example.qlchitieu.model;

public class DanhMuc {
    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_EXPENSE = "EXPENSE";

    private int id;
    private String name;
    private String type; // INCOME or EXPENSE

    public DanhMuc() {
    }

    public DanhMuc(int id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public DanhMuc(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
