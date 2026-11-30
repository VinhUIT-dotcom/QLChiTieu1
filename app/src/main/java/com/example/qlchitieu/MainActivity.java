package com.example.qlchitieu;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlchitieu.adapter.AdapterGiaoDich;
import com.example.qlchitieu.adapter.AdapterLich;
import com.example.qlchitieu.db.CoSoDuLieuHelper;
import com.example.qlchitieu.model.DanhMuc;
import com.example.qlchitieu.model.GiaoDich;
import com.example.qlchitieu.model.NgayLich;
import com.example.qlchitieu.model.ViTien;
import com.example.qlchitieu.views.BieuDoCotView;
import com.example.qlchitieu.views.BieuDoTronView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private CoSoDuLieuHelper dbHelper;
    private FrameLayout fragmentContainer;
    private BottomNavigationView bottomNav;

    // Active View Tag
    private int currentNavId = R.id.nav_overview;

    // Overview state
    private Calendar overviewCal = Calendar.getInstance();
    private final SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
    private final SimpleDateFormat displayMonthFormat = new SimpleDateFormat("'Tháng' MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final DecimalFormat currencyFormat = new DecimalFormat("#,### đ");

    // Calendar state
    private Calendar calCalendar = Calendar.getInstance();

    // Statistics state
    private Calendar statCal = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new CoSoDuLieuHelper(this);
        fragmentContainer = findViewById(R.id.fragmentContainer);
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            currentNavId = itemId;
            if (itemId == R.id.nav_overview) {
                hienThiTabTongQuan();
            } else if (itemId == R.id.nav_calendar) {
                hienThiTabLich();
            } else if (itemId == R.id.nav_statistics) {
                hienThiTabThongKe();
            }
            return true;
        });

        // Mặc định mở tab Tổng quan
        hienThiTabTongQuan();
    }

    private void lamMoiTabHienTai() {
        if (currentNavId == R.id.nav_overview) {
            hienThiTabTongQuan();
        } else if (currentNavId == R.id.nav_calendar) {
            hienThiTabLich();
        } else if (currentNavId == R.id.nav_statistics) {
            hienThiTabThongKe();
        }
    }

    // ================= 1. TRANG TỔNG QUAN (OVERVIEW) =================

    private void hienThiTabTongQuan() {
        fragmentContainer.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.giao_dien_tong_quan, fragmentContainer, false);

        TextView tvCurrentMonth = view.findViewById(R.id.tvCurrentMonth);
        ImageButton btnPrevMonth = view.findViewById(R.id.btnPrevMonth);
        ImageButton btnNextMonth = view.findViewById(R.id.btnNextMonth);

        TextView tvNetBalance = view.findViewById(R.id.tvNetBalance);
        TextView tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        TextView tvTotalExpense = view.findViewById(R.id.tvTotalExpense);

        RecyclerView rvRecentTransactions = view.findViewById(R.id.rvRecentTransactions);
        TextView tvEmptyRecent = view.findViewById(R.id.tvEmptyRecent);
        FloatingActionButton fabAddTransaction = view.findViewById(R.id.fabAddTransaction);

        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(this));

        // Display current month
        tvCurrentMonth.setText(displayMonthFormat.format(overviewCal.getTime()));

        btnPrevMonth.setOnClickListener(v -> {
            overviewCal.add(Calendar.MONTH, -1);
            hienThiTabTongQuan();
        });

        btnNextMonth.setOnClickListener(v -> {
            overviewCal.add(Calendar.MONTH, 1);
            hienThiTabTongQuan();
        });

        String monthStr = monthFormat.format(overviewCal.getTime());
        double income = dbHelper.layTongThuTheoThang(monthStr);
        double expense = dbHelper.layTongChiTheoThang(monthStr);
        double netBalance = income - expense;

        tvTotalIncome.setText(currencyFormat.format(income));
        tvTotalExpense.setText(currencyFormat.format(expense));
        tvNetBalance.setText(currencyFormat.format(netBalance));

        List<GiaoDich> recentList = dbHelper.layGiaoDichTheoThang(monthStr);
        if (recentList.isEmpty()) {
            tvEmptyRecent.setVisibility(View.VISIBLE);
            rvRecentTransactions.setVisibility(View.GONE);
        } else {
            tvEmptyRecent.setVisibility(View.GONE);
            rvRecentTransactions.setVisibility(View.VISIBLE);

            AdapterGiaoDich adapter = new AdapterGiaoDich(this, recentList, new AdapterGiaoDich.OnTransactionClickListener() {
                @Override
                public void khiNhanGiaoDich(GiaoDich transaction) {
                    hienThiHopthoaiThemSuaGiaoDich(transaction, null);
                }

                @Override
                public void khiNhanGiuGiaoDich(GiaoDich transaction) {
                    xacNhanXoaGiaoDich(transaction);
                }
            });
            rvRecentTransactions.setAdapter(adapter);
        }

        fabAddTransaction.setOnClickListener(v -> {
            androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(MainActivity.this, fabAddTransaction);
            popup.getMenu().add(0, 1, 0, "+ Thêm giao dịch mới");
            popup.getMenu().add(0, 2, 1, "+ Thêm danh mục mới");

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) {
                    hienThiHopthoaiThemSuaGiaoDich(null, null);
                } else if (id == 2) {
                    hienThiHopthoaiThemSuaDanhMuc(null);
                }
                return true;
            });
            popup.show();
        });

        fragmentContainer.addView(view);
    }

    // ================= 2. LỊCH TÀI CHÍNH (CALENDAR) =================

    private void hienThiTabLich() {
        fragmentContainer.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.giao_dien_lich, fragmentContainer, false);

        TextView tvCalCurrentMonth = view.findViewById(R.id.tvCalCurrentMonth);
        ImageButton btnCalPrevMonth = view.findViewById(R.id.btnCalPrevMonth);
        ImageButton btnCalNextMonth = view.findViewById(R.id.btnCalNextMonth);

        RecyclerView rvCalendarGrid = view.findViewById(R.id.rvCalendarGrid);
        rvCalendarGrid.setLayoutManager(new GridLayoutManager(this, 7));

        tvCalCurrentMonth.setText(displayMonthFormat.format(calCalendar.getTime()));

        btnCalPrevMonth.setOnClickListener(v -> {
            calCalendar.add(Calendar.MONTH, -1);
            hienThiTabLich();
        });

        btnCalNextMonth.setOnClickListener(v -> {
            calCalendar.add(Calendar.MONTH, 1);
            hienThiTabLich();
        });

        // Generate Days Grid for selected month
        Calendar tempCal = (Calendar) calCalendar.clone();
        tempCal.set(Calendar.DAY_OF_MONTH, 1);

        String yearMonthStr = monthFormat.format(tempCal.getTime());
        Map<Integer, double[]> dailyExpenses = dbHelper.layTongThuChiHangNgayTrongThang(yearMonthStr);

        int firstDayOfWeek = (tempCal.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        List<NgayLich> calendarDays = new ArrayList<>();

        for (int i = 0; i < firstDayOfWeek; i++) {
            calendarDays.add(new NgayLich(0, 0, 0, "", false));
        }

        for (int day = 1; day <= maxDays; day++) {
            double expense = 0;
            double income = 0;
            if (dailyExpenses.containsKey(day)) {
                double[] totals = dailyExpenses.get(day);
                if (totals != null) {
                    expense = totals[0];
                    income = totals[1];
                }
            }
            String dateStr = String.format(Locale.getDefault(), "%s-%02d", yearMonthStr, day);
            calendarDays.add(new NgayLich(day, expense, income, dateStr, true));
        }

        AdapterLich adapter = new AdapterLich(this, calendarDays, day -> {
            if (day.isCurrentMonth() && day.getDayNumber() > 0) {
                hienThiHopthoaiGiaoDichNgay(day);
            }
        });

        rvCalendarGrid.setAdapter(adapter);
        fragmentContainer.addView(view);
    }

    private void hienThiHopthoaiGiaoDichNgay(NgayLich day) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_giao_dich_ngay, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        TextView tvDayDialogTitle = dialogView.findViewById(R.id.tvDayDialogTitle);
        TextView tvDayDialogTotal = dialogView.findViewById(R.id.tvDayDialogTotal);
        RecyclerView rvDayTransactions = dialogView.findViewById(R.id.rvDayTransactions);
        TextView tvEmptyDayTrans = dialogView.findViewById(R.id.tvEmptyDayTrans);
        Button btnDayClose = dialogView.findViewById(R.id.btnDayClose);
        Button btnDayAddTrans = dialogView.findViewById(R.id.btnDayAddTrans);

        rvDayTransactions.setLayoutManager(new LinearLayoutManager(this));

        tvDayDialogTitle.setText("Giao dịch ngày " + day.getDateStr());

        List<GiaoDich> dayList = dbHelper.layGiaoDichTheoNgay(day.getDateStr());

        double dayIncome = 0;
        double dayExpense = 0;
        for (GiaoDich t : dayList) {
            if (GiaoDich.TYPE_INCOME.equals(t.getType())) {
                dayIncome += t.getAmount();
            } else {
                dayExpense += t.getAmount();
            }
        }

        if (dayIncome > 0 && dayExpense > 0) {
            tvDayDialogTotal.setText("Thu: +" + currencyFormat.format(dayIncome) + " | Chi: -" + currencyFormat.format(dayExpense));
        } else if (dayIncome > 0) {
            tvDayDialogTotal.setText("Tổng thu: +" + currencyFormat.format(dayIncome));
        } else if (dayExpense > 0) {
            tvDayDialogTotal.setText("Tổng chi: -" + currencyFormat.format(dayExpense));
        } else {
            tvDayDialogTotal.setText("Chưa có giao dịch");
        }

        if (dayList.isEmpty()) {
            tvEmptyDayTrans.setVisibility(View.VISIBLE);
            rvDayTransactions.setVisibility(View.GONE);
        } else {
            tvEmptyDayTrans.setVisibility(View.GONE);
            rvDayTransactions.setVisibility(View.VISIBLE);

            AdapterGiaoDich adapter = new AdapterGiaoDich(this, dayList, new AdapterGiaoDich.OnTransactionClickListener() {
                @Override
                public void khiNhanGiaoDich(GiaoDich transaction) {
                    dialog.dismiss();
                    hienThiHopthoaiThemSuaGiaoDich(transaction, null);
                }

                @Override
                public void khiNhanGiuGiaoDich(GiaoDich transaction) {
                    xacNhanXoaGiaoDich(transaction);
                }
            });
            rvDayTransactions.setAdapter(adapter);
        }

        btnDayClose.setOnClickListener(v -> dialog.dismiss());

        btnDayAddTrans.setOnClickListener(v -> {
            dialog.dismiss();
            hienThiHopthoaiThemSuaGiaoDich(null, day.getDateStr());
        });

        dialog.show();
    }

    // ================= 3. THỐNG KÊ (STATISTICS) =================

    private void hienThiTabThongKe() {
        fragmentContainer.removeAllViews();
        View view = LayoutInflater.from(this).inflate(R.layout.giao_dien_thong_ke, fragmentContainer, false);

        TextView tvStatCurrentMonth = view.findViewById(R.id.tvStatCurrentMonth);
        ImageButton btnStatPrevMonth = view.findViewById(R.id.btnStatPrevMonth);
        ImageButton btnStatNextMonth = view.findViewById(R.id.btnStatNextMonth);

        BieuDoTronView pieChartView = view.findViewById(R.id.pieChartView);
        BieuDoCotView barChartView = view.findViewById(R.id.barChartView);
        TextView tvBarChartTitle = view.findViewById(R.id.tvBarChartTitle);

        tvStatCurrentMonth.setText(displayMonthFormat.format(statCal.getTime()));

        btnStatPrevMonth.setOnClickListener(v -> {
            statCal.add(Calendar.MONTH, -1);
            hienThiTabThongKe();
        });

        btnStatNextMonth.setOnClickListener(v -> {
            statCal.add(Calendar.MONTH, 1);
            hienThiTabThongKe();
        });

        // 1. Pie Chart Data
        String monthStr = monthFormat.format(statCal.getTime());
        Map<String, Double> pieData = dbHelper.layChiTieuTheoDanhMucTrongThang(monthStr);
        pieChartView.datDuLieu(pieData);

        // 2. Bar Chart Data for current year
        int currentYear = statCal.get(Calendar.YEAR);
        tvBarChartTitle.setText("So sánh Thu/Chi theo tháng năm " + currentYear);

        double[] yearIncome = dbHelper.layThuNhapHangThangTrongNam(currentYear);
        double[] yearExpense = dbHelper.layChiTieuHangThangTrongNam(currentYear);
        barChartView.datDuLieu(yearIncome, yearExpense);

        fragmentContainer.addView(view);
    }

    // ================= CÁC HỘP THOẠI DIALOG =================

    // --- HỘP THOẠI THÊM / SỬA GIAO DỊCH ---
    private void hienThiHopthoaiThemSuaGiaoDich(GiaoDich editTransaction, String prefillDate) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_them_sua_giao_dich, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        RadioGroup rgType = dialogView.findViewById(R.id.rgType);
        RadioButton rbExpense = dialogView.findViewById(R.id.rbExpense);
        RadioButton rbIncome = dialogView.findViewById(R.id.rbIncome);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        Spinner spCategory = dialogView.findViewById(R.id.spCategory);
        Spinner spWallet = dialogView.findViewById(R.id.spWallet);
        EditText etDate = dialogView.findViewById(R.id.etDate);
        EditText etNote = dialogView.findViewById(R.id.etNote);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        List<ViTien> walletList = dbHelper.layTatCaVi();
        List<String> walletNames = new ArrayList<>();
        for (ViTien w : walletList) walletNames.add(w.getName() + " (" + currencyFormat.format(w.getBalance()) + ")");
        ArrayAdapter<String> walletSpinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, walletNames);
        spWallet.setAdapter(walletSpinnerAdapter);

        final List<DanhMuc>[] currentCategoryList = new List[]{new ArrayList<DanhMuc>()};

        Runnable updateCategorySpinner = () -> {
            String selectedType = rbIncome.isChecked() ? DanhMuc.TYPE_INCOME : DanhMuc.TYPE_EXPENSE;
            currentCategoryList[0] = dbHelper.layDanhMucTheoLoai(selectedType);
            List<String> catNames = new ArrayList<>();
            for (DanhMuc c : currentCategoryList[0]) catNames.add(c.getName());
            ArrayAdapter<String> catSpinnerAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_dropdown_item, catNames);
            spCategory.setAdapter(catSpinnerAdapter);
        };

        rgType.setOnCheckedChangeListener((group, checkedId) -> updateCategorySpinner.run());
        updateCategorySpinner.run();

        // Mặc định ngày
        final Calendar selectedCal = Calendar.getInstance();
        if (prefillDate != null && !prefillDate.isEmpty()) {
            etDate.setText(prefillDate);
        } else {
            etDate.setText(dateFormat.format(selectedCal.getTime()));
        }

        etDate.setOnClickListener(v -> new DatePickerDialog(MainActivity.this, (view, year, month, dayOfMonth) -> {
            selectedCal.set(year, month, dayOfMonth);
            etDate.setText(dateFormat.format(selectedCal.getTime()));
        }, selectedCal.get(Calendar.YEAR), selectedCal.get(Calendar.MONTH), selectedCal.get(Calendar.DAY_OF_MONTH)).show());

        // Điền trước nếu là sửa
        if (editTransaction != null) {
            tvDialogTitle.setText("Sửa giao dịch");
            etAmount.setText(String.valueOf(editTransaction.getAmount()));
            etNote.setText(editTransaction.getNote());
            etDate.setText(editTransaction.getDate());

            if (GiaoDich.TYPE_INCOME.equals(editTransaction.getType())) {
                rbIncome.setChecked(true);
            } else {
                rbExpense.setChecked(true);
            }
            updateCategorySpinner.run();

            // Chọn Category
            for (int i = 0; i < currentCategoryList[0].size(); i++) {
                if (currentCategoryList[0].get(i).getId() == editTransaction.getCategoryId()) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            // Chọn Wallet
            for (int i = 0; i < walletList.size(); i++) {
                if (walletList.get(i).getId() == editTransaction.getWalletId()) {
                    spWallet.setSelection(i);
                    break;
                }
            }
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            if (amount <= 0) {
                Toast.makeText(MainActivity.this, "Số tiền phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                return;
            }

            if (currentCategoryList[0].isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng thêm danh mục trước", Toast.LENGTH_SHORT).show();
                return;
            }

            if (walletList.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng thêm ví trước", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = rbIncome.isChecked() ? GiaoDich.TYPE_INCOME : GiaoDich.TYPE_EXPENSE;
            int catId = currentCategoryList[0].get(spCategory.getSelectedItemPosition()).getId();
            int walletId = walletList.get(spWallet.getSelectedItemPosition()).getId();
            String note = etNote.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (editTransaction == null) {
                GiaoDich newT = new GiaoDich(amount, type, catId, walletId, note, date);
                long res = dbHelper.themGiaoDich(newT);
                if (res != -1) {
                    Toast.makeText(MainActivity.this, "Thêm giao dịch thành công", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    lamMoiTabHienTai();
                } else {
                    Toast.makeText(MainActivity.this, "Lỗi khi thêm giao dịch", Toast.LENGTH_SHORT).show();
                }
            } else {
                GiaoDich updatedT = new GiaoDich(editTransaction.getId(), amount, type, catId, "", walletId, "", note, date);
                boolean success = dbHelper.capNhatGiaoDich(editTransaction, updatedT);
                if (success) {
                    Toast.makeText(MainActivity.this, "Cập nhật giao dịch thành công", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    lamMoiTabHienTai();
                } else {
                    Toast.makeText(MainActivity.this, "Lỗi khi cập nhật giao dịch", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void xacNhanXoaGiaoDich(GiaoDich t) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc chắn muốn xóa giao dịch này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    boolean success = dbHelper.xoaGiaoDich(t);
                    if (success) {
                        Toast.makeText(MainActivity.this, "Đã xóa giao dịch", Toast.LENGTH_SHORT).show();
                        lamMoiTabHienTai();
                    } else {
                        Toast.makeText(MainActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // --- HỘP THOẠI THÊM / SỬA DANH MỤC ---
    private void hienThiHopthoaiThemSuaDanhMuc(DanhMuc editCat) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_them_sua_danh_muc, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        TextView tvTitle = dialogView.findViewById(R.id.tvCategoryDialogTitle);
        EditText etName = dialogView.findViewById(R.id.etCategoryName);
        RadioButton rbExpense = dialogView.findViewById(R.id.rbCatExpense);
        RadioButton rbIncome = dialogView.findViewById(R.id.rbCatIncome);
        Button btnCancel = dialogView.findViewById(R.id.btnCatCancel);
        Button btnSave = dialogView.findViewById(R.id.btnCatSave);

        if (editCat != null) {
            tvTitle.setText("Sửa danh mục");
            etName.setText(editCat.getName());
            if (DanhMuc.TYPE_INCOME.equals(editCat.getType())) rbIncome.setChecked(true);
            else rbExpense.setChecked(true);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(MainActivity.this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
                return;
            }

            String type = rbIncome.isChecked() ? DanhMuc.TYPE_INCOME : DanhMuc.TYPE_EXPENSE;

            if (editCat == null) {
                DanhMuc newCat = new DanhMuc(name, type);
                long res = dbHelper.themDanhMuc(newCat);
                if (res != -1) {
                    Toast.makeText(MainActivity.this, "Thêm danh mục thành công", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    lamMoiTabHienTai();
                }
            } else {
                editCat.setName(name);
                editCat.setType(type);
                int rows = dbHelper.capNhatDanhMuc(editCat);
                if (rows > 0) {
                    Toast.makeText(MainActivity.this, "Cập nhật danh mục thành công", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    lamMoiTabHienTai();
                }
            }
        });

        dialog.show();
    }
}
