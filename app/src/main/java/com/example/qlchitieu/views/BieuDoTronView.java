package com.example.qlchitieu.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BieuDoTronView extends View {

    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint legendPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pieBounds = new RectF();

    private Map<String, Double> data;
    private final int[] colors = new int[]{
            Color.parseColor("#EF5350"),
            Color.parseColor("#AB47BC"),
            Color.parseColor("#5C6BC0"),
            Color.parseColor("#26A69A"),
            Color.parseColor("#FFA726"),
            Color.parseColor("#8D6E63"),
            Color.parseColor("#78909C"),
            Color.parseColor("#EC407A")
    };

    public BieuDoTronView(Context context) {
        super(context);
        init();
    }

    public BieuDoTronView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BieuDoTronView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(36f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        legendPaint.setTextSize(30f);
        legendPaint.setColor(Color.DKGRAY);
    }

    public void datDuLieu(Map<String, Double> data) {
        this.data = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (data == null || data.isEmpty()) {
            canvas.drawText("Chưa có dữ liệu chi tiêu", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        double total = 0;
        for (double val : data.values()) {
            total += val;
        }

        if (total <= 0) {
            canvas.drawText("Chưa có dữ liệu chi tiêu", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        int width = getWidth();
        int height = getHeight();

        float pieDiameter = Math.min(width, height * 0.6f) * 0.8f;
        float left = (width - pieDiameter) / 2f;
        float top = 40f;
        pieBounds.set(left, top, left + pieDiameter, top + pieDiameter);

        float startAngle = -90f;
        int colorIdx = 0;

        List<String> keys = new ArrayList<>(data.keySet());
        for (String key : keys) {
            double value = data.get(key);
            float sweepAngle = (float) ((value / total) * 360f);

            slicePaint.setColor(colors[colorIdx % colors.length]);
            canvas.drawArc(pieBounds, startAngle, sweepAngle, true, slicePaint);

            startAngle += sweepAngle;
            colorIdx++;
        }

        // Draw Legend
        float legendStartY = top + pieDiameter + 50f;
        float legendX = 40f;
        float legendY = legendStartY;
        colorIdx = 0;

        for (String key : keys) {
            double value = data.get(key);
            double percentage = (value / total) * 100f;

            slicePaint.setColor(colors[colorIdx % colors.length]);
            canvas.drawRect(legendX, legendY - 20f, legendX + 30f, legendY + 10f, slicePaint);

            String text = String.format(Locale.getDefault(), "%s: %.1f%%", key, percentage);
            canvas.drawText(text, legendX + 45f, legendY, legendPaint);

            legendY += 45f;
            if (legendY > height - 20f) break;
            colorIdx++;
        }
    }
}
