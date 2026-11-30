package com.example.qlchitieu.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlchitieu.R;
import com.example.qlchitieu.model.NgayLich;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

public class AdapterLich extends RecyclerView.Adapter<AdapterLich.KhungNhinLich> {

    public interface OnCalendarDayClickListener {
        void khiNhanNgayLich(NgayLich day);
    }

    private final Context context;
    private List<NgayLich> days;
    private final OnCalendarDayClickListener listener;

    public AdapterLich(Context context, List<NgayLich> days, OnCalendarDayClickListener listener) {
        this.context = context;
        this.days = days;
        this.listener = listener;
    }

    public void thietLapCacNgay(List<NgayLich> newDays) {
        this.days = newDays;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KhungNhinLich onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ngay_lich, parent, false);
        return new KhungNhinLich(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KhungNhinLich holder, int position) {
        NgayLich day = days.get(position);

        if (!day.isCurrentMonth() || day.getDayNumber() <= 0) {
            holder.cardDayBg.setVisibility(View.INVISIBLE);
            holder.itemView.setOnClickListener(null);
            return;
        }

        holder.cardDayBg.setVisibility(View.VISIBLE);
        holder.tvDayNumber.setText(String.valueOf(day.getDayNumber()));

        double expense = day.getTotalExpense();
        double income = day.getTotalIncome();

        if (expense <= 0 && income <= 0) {
            holder.tvDayAmount.setText("•");
            holder.tvDayAmount.setTextColor(Color.parseColor("#BDBDBD"));
            holder.cardDayBg.setCardBackgroundColor(Color.parseColor("#FAFAFA"));
            holder.cardDayBg.setStrokeColor(Color.parseColor("#E0E0E0"));
            holder.tvDayNumber.setTextColor(Color.parseColor("#424242"));
        } else if (expense > 0) {
            if (expense > 500000) {
                holder.tvDayAmount.setText(dinhDangSoTienNgan(expense));
                holder.tvDayAmount.setTextColor(Color.parseColor("#C62828"));
                holder.cardDayBg.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.cardDayBg.setStrokeColor(Color.parseColor("#EF9A9A"));
                holder.tvDayNumber.setTextColor(Color.parseColor("#B71C1C"));
            } else if (expense >= 100000) {
                holder.tvDayAmount.setText(dinhDangSoTienNgan(expense));
                holder.tvDayAmount.setTextColor(Color.parseColor("#E65100"));
                holder.cardDayBg.setCardBackgroundColor(Color.parseColor("#FFF3E0"));
                holder.cardDayBg.setStrokeColor(Color.parseColor("#FFCC80"));
                holder.tvDayNumber.setTextColor(Color.parseColor("#E65100"));
            } else {
                holder.tvDayAmount.setText(dinhDangSoTienNgan(expense));
                holder.tvDayAmount.setTextColor(Color.parseColor("#2E7D32"));
                holder.cardDayBg.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.cardDayBg.setStrokeColor(Color.parseColor("#A5D6A7"));
                holder.tvDayNumber.setTextColor(Color.parseColor("#1B5E20"));
            }
        } else {
            // Có thu nhập trong ngày
            holder.tvDayAmount.setText("+" + dinhDangSoTienNgan(income));
            holder.tvDayAmount.setTextColor(Color.parseColor("#2E7D32"));
            holder.cardDayBg.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.cardDayBg.setStrokeColor(Color.parseColor("#A5D6A7"));
            holder.tvDayNumber.setTextColor(Color.parseColor("#1B5E20"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.khiNhanNgayLich(day);
        });
    }

    private String dinhDangSoTienNgan(double amount) {
        if (amount >= 1000000) {
            double m = amount / 1000000.0;
            if (m == (int) m) {
                return String.format(Locale.getDefault(), "%dM", (int) m);
            } else {
                return String.format(Locale.getDefault(), "%.1fM", m);
            }
        } else if (amount >= 1000) {
            int k = (int) (amount / 1000.0);
            return k + "k";
        } else {
            return String.valueOf((int) amount);
        }
    }

    @Override
    public int getItemCount() {
        return days != null ? days.size() : 0;
    }

    static class KhungNhinLich extends RecyclerView.ViewHolder {
        MaterialCardView cardDayBg;
        TextView tvDayNumber, tvDayAmount;

        public KhungNhinLich(@NonNull View itemView) {
            super(itemView);
            cardDayBg = itemView.findViewById(R.id.cardDayBg);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            tvDayAmount = itemView.findViewById(R.id.tvDayAmount);
        }
    }
}
