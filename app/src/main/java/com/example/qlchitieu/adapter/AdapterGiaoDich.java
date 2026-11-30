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
import com.example.qlchitieu.model.GiaoDich;

import java.text.DecimalFormat;
import java.util.List;

public class AdapterGiaoDich extends RecyclerView.Adapter<AdapterGiaoDich.KhungNhinGiaoDich> {

    public interface OnTransactionClickListener {
        void khiNhanGiaoDich(GiaoDich transaction);
        void khiNhanGiuGiaoDich(GiaoDich transaction);
    }

    private final Context context;
    private List<GiaoDich> list;
    private final OnTransactionClickListener listener;
    private final DecimalFormat formatter = new DecimalFormat("#,### đ");

    public AdapterGiaoDich(Context context, List<GiaoDich> list, OnTransactionClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void thietLapDanhSach(List<GiaoDich> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KhungNhinGiaoDich onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_giao_dich, parent, false);
        return new KhungNhinGiaoDich(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KhungNhinGiaoDich holder, int position) {
        GiaoDich t = list.get(position);

        holder.tvCategoryName.setText(t.getCategoryName());
        String subInfo = t.getWalletName() + " • " + t.getDate();
        holder.tvSubInfo.setText(subInfo);

        if (t.getNote() != null && !t.getNote().trim().isEmpty()) {
            holder.tvNote.setText(t.getNote());
            holder.tvNote.setVisibility(View.VISIBLE);
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        boolean isIncome = GiaoDich.TYPE_INCOME.equals(t.getType());
        String prefix = isIncome ? "+" : "-";
        holder.tvAmount.setText(prefix + formatter.format(t.getAmount()));
        holder.tvAmount.setTextColor(isIncome ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.khiNhanGiaoDich(t);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.khiNhanGiuGiaoDich(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class KhungNhinGiaoDich extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvSubInfo, tvNote, tvAmount;

        public KhungNhinGiaoDich(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvSubInfo = itemView.findViewById(R.id.tvSubInfo);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}
