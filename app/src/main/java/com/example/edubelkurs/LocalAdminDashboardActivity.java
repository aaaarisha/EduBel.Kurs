package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

// Импорты MPAndroidChart
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import androidx.core.content.ContextCompat; // Добавь в импорты сверху
import android.graphics.drawable.Drawable;  // Добавь в импорты сверху

import java.util.ArrayList;
import java.util.List;

public class LocalAdminDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_local_admin_dashboard);

        LineChart courseChart = findViewById(R.id.courseChart);

        // 1. Отключаем всё лишнее
        courseChart.getDescription().setEnabled(false);
        courseChart.getLegend().setEnabled(false);
        courseChart.getXAxis().setEnabled(false);
        courseChart.getAxisRight().setEnabled(false);

        // Магия для плоского купола: фиксируем ось Y от 0 до 40!
        courseChart.getAxisLeft().setEnabled(false);
        courseChart.getAxisLeft().setAxisMinimum(0f);   // Пол графика = 0
        courseChart.getAxisLeft().setAxisMaximum(40f);  // Потолок = 40

        // Убираем внутренние отступы, чтобы градиент заполнял всю карточку до краев
        courseChart.setViewPortOffsets(0f, 0f, 0f, 0f);
        courseChart.setTouchEnabled(false);

        // 2. Создаем точки (цифры около 28 теперь будут выглядеть как пологий холм)
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 27f));
        entries.add(new Entry(1, 28f));
        entries.add(new Entry(2, 28.5f));
        entries.add(new Entry(3, 29f));   // Вершина
        entries.add(new Entry(4, 28.5f));
        entries.add(new Entry(5, 28f));
        entries.add(new Entry(6, 27f));

        // 3. Настраиваем линию и градиент
        LineDataSet dataSet = new LineDataSet(entries, "Курсы");
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setColor(Color.WHITE);
        dataSet.setLineWidth(2.5f); // Сделаем линию чуть элегантнее
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);

        // Включаем градиент
        dataSet.setDrawFilled(true);
        Drawable drawable = ContextCompat.getDrawable(this, R.drawable.bg_chart_gradient);
        dataSet.setFillDrawable(drawable);

        // 4. Рисуем
        LineData lineData = new LineData(dataSet);
        courseChart.setData(lineData);
        courseChart.invalidate();
    }
}