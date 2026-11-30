package com.example.qlchitieu.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class BieuDoCotView extends View {

    private final Paint incomePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint expensePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private double[] incomeData = new double[12];
    private double[] expenseData = new double[12];

    public BieuDoCotView(Context context) {
        super(context);
        init();
    }

    public BieuDoCotView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BieuDoCotView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        incomePaint.setColor(Color.parseColor("#4CAF50")); // Green
        expensePaint.setColor(Color.parseColor("#F44336")); // Red

        textPaint.setColor(Color.DKGRAY);
        textPaint.setTextSize(26f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        axisPaint.setColor(Color.LTGRAY);
        axisPaint.setStrokeWidth(3f);
    }

    public void datDuLieu(double[] incomeData, double[] expenseData) {
        if (incomeData != null && incomeData.length == 12) {
            this.incomeData = incomeData;
        }
        if (expenseData != null && expenseData.length == 12) {
            this.expenseData = expenseData;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Legend at top
        float legendY = 30f;
        incomePaint.setStyle(Paint.Style.FILL);
        expensePaint.setStyle(Paint.Style.FILL);

        canvas.drawRect(40f, legendY - 15f, 70f, legendY + 5f, incomePaint);
        canvas.drawText("Thu nhập", 120f, legendY, textPaint);

        canvas.drawRect(200f, legendY - 15f, 230f, legendY + 5f, expensePaint);
        canvas.drawText("Chi tiêu", 280f, legendY, textPaint);

        float chartBottom = height - 60f;
        float chartTop = 80f;
        float chartHeight = chartBottom - chartTop;

        // X Axis line
        canvas.drawLine(30f, chartBottom, width - 30f, chartBottom, axisPaint);

        // Find max value
        double maxVal = 0;
        for (int i = 0; i < 12; i++) {
            if (incomeData[i] > maxVal) maxVal = incomeData[i];
            if (expenseData[i] > maxVal) maxVal = expenseData[i];
        }

        if (maxVal <= 0) maxVal = 1; // avoid divide by zero

        float availableWidth = width - 80f;
        float groupWidth = availableWidth / 12f;
        float barWidth = groupWidth * 0.38f;

        for (int i = 0; i < 12; i++) {
            float groupLeft = 40f + i * groupWidth;

            // Income bar
            float incHeight = (float) ((incomeData[i] / maxVal) * chartHeight);
            float incTop = chartBottom - incHeight;
            canvas.drawRect(groupLeft, incTop, groupLeft + barWidth, chartBottom, incomePaint);

            // Expense bar
            float expHeight = (float) ((expenseData[i] / maxVal) * chartHeight);
            float expTop = chartBottom - expHeight;
            canvas.drawRect(groupLeft + barWidth + 2f, expTop, groupLeft + (barWidth * 2) + 2f, chartBottom, expensePaint);

            // Month Label
            canvas.drawText("T" + (i + 1), groupLeft + barWidth, chartBottom + 35f, textPaint);
        }
    }
}
