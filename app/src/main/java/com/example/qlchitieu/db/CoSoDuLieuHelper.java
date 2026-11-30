package com.example.qlchitieu.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.qlchitieu.model.DanhMuc;
import com.example.qlchitieu.model.GiaoDich;
import com.example.qlchitieu.model.ViTien;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoSoDuLieuHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "qlchitieu.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    private static final String TABLE_WALLETS = "wallets";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_TRANSACTIONS = "transactions";

    // Wallet Columns
    private static final String COL_WALLET_ID = "id";
    private static final String COL_WALLET_NAME = "name";
    private static final String COL_WALLET_BALANCE = "balance";

    // Category Columns
    private static final String COL_CAT_ID = "id";
    private static final String COL_CAT_NAME = "name";
    private static final String COL_CAT_TYPE = "type";

    // Transaction Columns
    private static final String COL_TRANS_ID = "id";
    private static final String COL_TRANS_AMOUNT = "amount";
    private static final String COL_TRANS_TYPE = "type";
    private static final String COL_TRANS_CAT_ID = "category_id";
    private static final String COL_TRANS_WALLET_ID = "wallet_id";
    private static final String COL_TRANS_NOTE = "note";
    private static final String COL_TRANS_DATE = "date"; // yyyy-MM-dd

    public CoSoDuLieuHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createWalletTable = "CREATE TABLE " + TABLE_WALLETS + " (" +
                COL_WALLET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_WALLET_NAME + " TEXT NOT NULL, " +
                COL_WALLET_BALANCE + " REAL NOT NULL DEFAULT 0)";

        String createCategoryTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_NAME + " TEXT NOT NULL, " +
                COL_CAT_TYPE + " TEXT NOT NULL)";

        String createTransactionTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRANS_AMOUNT + " REAL NOT NULL, " +
                COL_TRANS_TYPE + " TEXT NOT NULL, " +
                COL_TRANS_CAT_ID + " INTEGER, " +
                COL_TRANS_WALLET_ID + " INTEGER, " +
                COL_TRANS_NOTE + " TEXT, " +
                COL_TRANS_DATE + " TEXT NOT NULL)";

        db.execSQL(createWalletTable);
        db.execSQL(createCategoryTable);
        db.execSQL(createTransactionTable);

        // Insert Default Data
        db.execSQL("INSERT INTO " + TABLE_WALLETS + " (" + COL_WALLET_NAME + ", " + COL_WALLET_BALANCE + ") VALUES ('Ví chính', 0)");

        // Default Expense Categories
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Ăn uống', 'EXPENSE')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Di chuyển', 'EXPENSE')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Mua sắm', 'EXPENSE')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Giải trí', 'EXPENSE')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Y tế', 'EXPENSE')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Hóa đơn', 'EXPENSE')");

        // Default Income Categories
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Lương', 'INCOME')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Thưởng', 'INCOME')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Đầu tư', 'INCOME')");
        db.execSQL("INSERT INTO " + TABLE_CATEGORIES + " (" + COL_CAT_NAME + ", " + COL_CAT_TYPE + ") VALUES ('Thu nhập khác', 'INCOME')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WALLETS);
        onCreate(db);
    }

    // ================= XỬ LÝ VÍ =================

    public long themVi(ViTien wallet) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_WALLET_NAME, wallet.getName());
        cv.put(COL_WALLET_BALANCE, wallet.getBalance());
        return db.insert(TABLE_WALLETS, null, cv);
    }

    public int capNhatVi(ViTien wallet) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_WALLET_NAME, wallet.getName());
        cv.put(COL_WALLET_BALANCE, wallet.getBalance());
        return db.update(TABLE_WALLETS, cv, COL_WALLET_ID + "=?", new String[]{String.valueOf(wallet.getId())});
    }

    public int xoaVi(int walletId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_WALLETS, COL_WALLET_ID + "=?", new String[]{String.valueOf(walletId)});
    }

    public List<ViTien> layTatCaVi() {
        List<ViTien> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WALLETS + " ORDER BY " + COL_WALLET_ID + " ASC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_WALLET_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_WALLET_NAME));
                double balance = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_WALLET_BALANCE));
                list.add(new ViTien(id, name, balance));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    private void capNhatSoDuViDelta(int walletId, double deltaAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_WALLETS + " SET " + COL_WALLET_BALANCE + " = " + COL_WALLET_BALANCE + " + (" + deltaAmount + ") WHERE " + COL_WALLET_ID + " = " + walletId);
    }

    // ================= XỬ LÝ DANH MỤC =================

    public long themDanhMuc(DanhMuc category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_NAME, category.getName());
        cv.put(COL_CAT_TYPE, category.getType());
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    public int capNhatDanhMuc(DanhMuc category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_NAME, category.getName());
        cv.put(COL_CAT_TYPE, category.getType());
        return db.update(TABLE_CATEGORIES, cv, COL_CAT_ID + "=?", new String[]{String.valueOf(category.getId())});
    }

    public int xoaDanhMuc(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CATEGORIES, COL_CAT_ID + "=?", new String[]{String.valueOf(categoryId)});
    }

    public List<DanhMuc> layTatCaDanhMuc() {
        List<DanhMuc> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES + " ORDER BY " + COL_CAT_NAME + " ASC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CAT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_NAME));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_TYPE));
                list.add(new DanhMuc(id, name, type));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<DanhMuc> layDanhMucTheoLoai(String type) {
        List<DanhMuc> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES + " WHERE " + COL_CAT_TYPE + "=? ORDER BY " + COL_CAT_NAME + " ASC", new String[]{type});
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CAT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_NAME));
                String cType = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAT_TYPE));
                list.add(new DanhMuc(id, name, cType));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ================= XỬ LÝ GIAO DỊCH =================

    public long themGiaoDich(GiaoDich t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TRANS_AMOUNT, t.getAmount());
        cv.put(COL_TRANS_TYPE, t.getType());
        cv.put(COL_TRANS_CAT_ID, t.getCategoryId());
        cv.put(COL_TRANS_WALLET_ID, t.getWalletId());
        cv.put(COL_TRANS_NOTE, t.getNote());
        cv.put(COL_TRANS_DATE, t.getDate());

        long result = db.insert(TABLE_TRANSACTIONS, null, cv);
        if (result != -1) {
            double delta = t.getType().equals(GiaoDich.TYPE_INCOME) ? t.getAmount() : -t.getAmount();
            capNhatSoDuViDelta(t.getWalletId(), delta);
        }
        return result;
    }

    public boolean capNhatGiaoDich(GiaoDich oldT, GiaoDich newT) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TRANS_AMOUNT, newT.getAmount());
        cv.put(COL_TRANS_TYPE, newT.getType());
        cv.put(COL_TRANS_CAT_ID, newT.getCategoryId());
        cv.put(COL_TRANS_WALLET_ID, newT.getWalletId());
        cv.put(COL_TRANS_NOTE, newT.getNote());
        cv.put(COL_TRANS_DATE, newT.getDate());

        int rows = db.update(TABLE_TRANSACTIONS, cv, COL_TRANS_ID + "=?", new String[]{String.valueOf(newT.getId())});
        if (rows > 0) {
            double oldDelta = oldT.getType().equals(GiaoDich.TYPE_INCOME) ? -oldT.getAmount() : oldT.getAmount();
            capNhatSoDuViDelta(oldT.getWalletId(), oldDelta);

            double newDelta = newT.getType().equals(GiaoDich.TYPE_INCOME) ? newT.getAmount() : -newT.getAmount();
            capNhatSoDuViDelta(newT.getWalletId(), newDelta);
            return true;
        }
        return false;
    }

    public boolean xoaGiaoDich(GiaoDich t) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TRANSACTIONS, COL_TRANS_ID + "=?", new String[]{String.valueOf(t.getId())});
        if (rows > 0) {
            double delta = t.getType().equals(GiaoDich.TYPE_INCOME) ? -t.getAmount() : t.getAmount();
            capNhatSoDuViDelta(t.getWalletId(), delta);
            return true;
        }
        return false;
    }

    public List<GiaoDich> layGiaoDichTheoThang(String yearMonth) { // "yyyy-MM"
        return layGiaoDichTheoCauTruyVan("SELECT t.*, c.name AS cat_name, w.name AS wallet_name FROM " +
                TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + TABLE_CATEGORIES + " c ON t." + COL_TRANS_CAT_ID + " = c." + COL_CAT_ID + " " +
                "LEFT JOIN " + TABLE_WALLETS + " w ON t." + COL_TRANS_WALLET_ID + " = w." + COL_WALLET_ID + " " +
                "WHERE t." + COL_TRANS_DATE + " LIKE ? " +
                "ORDER BY t." + COL_TRANS_DATE + " DESC, t." + COL_TRANS_ID + " DESC", new String[]{yearMonth + "%"});
    }

    public List<GiaoDich> locGiaoDich(String keyword, int categoryId, String type, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder(
                "SELECT t.*, c.name AS cat_name, w.name AS wallet_name FROM " +
                        TABLE_TRANSACTIONS + " t " +
                        "LEFT JOIN " + TABLE_CATEGORIES + " c ON t." + COL_TRANS_CAT_ID + " = c." + COL_CAT_ID + " " +
                        "LEFT JOIN " + TABLE_WALLETS + " w ON t." + COL_TRANS_WALLET_ID + " = w." + COL_WALLET_ID + " WHERE 1=1 "
        );
        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND t.").append(COL_TRANS_NOTE).append(" LIKE ? ");
            args.add("%" + keyword.trim() + "%");
        }
        if (categoryId > 0) {
            sql.append("AND t.").append(COL_TRANS_CAT_ID).append(" = ? ");
            args.add(String.valueOf(categoryId));
        }
        if (type != null && !type.isEmpty() && !type.equals("ALL")) {
            sql.append("AND t.").append(COL_TRANS_TYPE).append(" = ? ");
            args.add(type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append("AND t.").append(COL_TRANS_DATE).append(" >= ? ");
            args.add(startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append("AND t.").append(COL_TRANS_DATE).append(" <= ? ");
            args.add(endDate);
        }

        sql.append("ORDER BY t.").append(COL_TRANS_DATE).append(" DESC, t.").append(COL_TRANS_ID).append(" DESC");
        return layGiaoDichTheoCauTruyVan(sql.toString(), args.toArray(new String[0]));
    }

    private List<GiaoDich> layGiaoDichTheoCauTruyVan(String sql, String[] selectionArgs) {
        List<GiaoDich> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TRANS_AMOUNT));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_TYPE));
                int catId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_CAT_ID));
                String catName = cursor.getString(cursor.getColumnIndexOrThrow("cat_name"));
                int walletId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_WALLET_ID));
                String walletName = cursor.getString(cursor.getColumnIndexOrThrow("wallet_name"));
                String note = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_NOTE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_DATE));

                if (catName == null) catName = "Khác";
                if (walletName == null) walletName = "Không xác định";

                list.add(new GiaoDich(id, amount, type, catId, catName, walletId, walletName, note, date));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ================= TRUY VẤN THỐNG KÊ =================

    public double layTongThuTheoThang(String yearMonth) {
        return layTongTheoThangVaLoai(yearMonth, GiaoDich.TYPE_INCOME);
    }

    public double layTongChiTheoThang(String yearMonth) {
        return layTongTheoThangVaLoai(yearMonth, GiaoDich.TYPE_EXPENSE);
    }

    private double layTongTheoThangVaLoai(String yearMonth, String type) {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_TRANS_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COL_TRANS_TYPE + "=? AND " + COL_TRANS_DATE + " LIKE ?", new String[]{type, yearMonth + "%"});
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // Biểu đồ tròn: Phân bổ chi tiêu theo danh mục trong tháng
    public Map<String, Double> layChiTieuTheoDanhMucTrongThang(String yearMonth) {
        Map<String, Double> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT c.name AS cat_name, SUM(t." + COL_TRANS_AMOUNT + ") AS total " +
                "FROM " + TABLE_TRANSACTIONS + " t " +
                "JOIN " + TABLE_CATEGORIES + " c ON t." + COL_TRANS_CAT_ID + " = c." + COL_CAT_ID + " " +
                "WHERE t." + COL_TRANS_TYPE + " = 'EXPENSE' AND t." + COL_TRANS_DATE + " LIKE ? " +
                "GROUP BY c.name";
        Cursor cursor = db.rawQuery(sql, new String[]{yearMonth + "%"});
        if (cursor.moveToFirst()) {
            do {
                String catName = cursor.getString(cursor.getColumnIndexOrThrow("cat_name"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                result.put(catName, total);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    // Biểu đồ cột: Thu nhập & Chi tiêu hàng tháng trong năm
    public double[] layThuNhapHangThangTrongNam(int year) {
        return layTongHangThangTrongNam(year, GiaoDich.TYPE_INCOME);
    }

    public double[] layChiTieuHangThangTrongNam(int year) {
        return layTongHangThangTrongNam(year, GiaoDich.TYPE_EXPENSE);
    }

    private double[] layTongHangThangTrongNam(int year, String type) {
        double[] monthlyTotals = new double[12];
        SQLiteDatabase db = this.getReadableDatabase();
        String yearStr = String.valueOf(year);

        String sql = "SELECT strftime('%m', " + COL_TRANS_DATE + ") AS month_num, SUM(" + COL_TRANS_AMOUNT + ") AS total " +
                "FROM " + TABLE_TRANSACTIONS + " " +
                "WHERE " + COL_TRANS_TYPE + " = ? AND strftime('%Y', " + COL_TRANS_DATE + ") = ? " +
                "GROUP BY month_num";

        Cursor cursor = db.rawQuery(sql, new String[]{type, yearStr});
        if (cursor.moveToFirst()) {
            do {
                String monthNumStr = cursor.getString(cursor.getColumnIndexOrThrow("month_num"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                if (monthNumStr != null) {
                    try {
                        int m = Integer.parseInt(monthNumStr) - 1; // 0-based
                        if (m >= 0 && m < 12) {
                            monthlyTotals[m] = total;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return monthlyTotals;
    }

    // Lịch tài chính: Tổng chi tiêu và thu nhập hàng ngày trong tháng
    public Map<Integer, double[]> layTongThuChiHangNgayTrongThang(String yearMonth) {
        Map<Integer, double[]> result = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT strftime('%d', " + COL_TRANS_DATE + ") AS day_num, " +
                "SUM(CASE WHEN " + COL_TRANS_TYPE + " = 'EXPENSE' THEN " + COL_TRANS_AMOUNT + " ELSE 0 END) AS total_expense, " +
                "SUM(CASE WHEN " + COL_TRANS_TYPE + " = 'INCOME' THEN " + COL_TRANS_AMOUNT + " ELSE 0 END) AS total_income " +
                "FROM " + TABLE_TRANSACTIONS + " " +
                "WHERE " + COL_TRANS_DATE + " LIKE ? " +
                "GROUP BY day_num";
        Cursor cursor = db.rawQuery(sql, new String[]{yearMonth + "%"});
        if (cursor.moveToFirst()) {
            do {
                String dayNumStr = cursor.getString(cursor.getColumnIndexOrThrow("day_num"));
                double expense = cursor.getDouble(cursor.getColumnIndexOrThrow("total_expense"));
                double income = cursor.getDouble(cursor.getColumnIndexOrThrow("total_income"));
                if (dayNumStr != null) {
                    try {
                        int day = Integer.parseInt(dayNumStr);
                        result.put(day, new double[]{expense, income});
                    } catch (NumberFormatException ignored) {
                    }
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return result;
    }

    public List<GiaoDich> layGiaoDichTheoNgay(String dateStr) {
        return layGiaoDichTheoCauTruyVan("SELECT t.*, c.name AS cat_name, w.name AS wallet_name FROM " +
                TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + TABLE_CATEGORIES + " c ON t." + COL_TRANS_CAT_ID + " = c." + COL_CAT_ID + " " +
                "LEFT JOIN " + TABLE_WALLETS + " w ON t." + COL_TRANS_WALLET_ID + " = w." + COL_WALLET_ID + " " +
                "WHERE t." + COL_TRANS_DATE + " = ? " +
                "ORDER BY t." + COL_TRANS_ID + " DESC", new String[]{dateStr});
    }
}
