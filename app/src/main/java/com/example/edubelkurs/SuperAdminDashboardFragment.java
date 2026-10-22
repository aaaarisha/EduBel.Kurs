package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edubelkurs.models.ChartDataModel;
import com.example.edubelkurs.models.DashboardStats;
import com.example.edubelkurs.models.RequestsChartModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SuperAdminDashboardFragment extends Fragment {

    private TextView tvUsersCount;
    private TextView tvOrgsCount;
    private BarChart barChartOrgs;
    private TextView tvOrgNumber;
    private TextView tvOrgGrowth;
    private com.github.mikephil.charting.charts.LineChart chartSystemLoad;

    public SuperAdminDashboardFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_super_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvUsersCount = view.findViewById(R.id.tvTotalUsers);
        tvOrgsCount = view.findViewById(R.id.tvTotalOrgs);
        barChartOrgs = view.findViewById(R.id.barChartOrgs);

        tvOrgNumber = view.findViewById(R.id.tvOrgNumber);
        tvOrgGrowth = view.findViewById(R.id.tvOrgGrowth);

        chartSystemLoad = view.findViewById(R.id.chartSystemLoad);

        setupChartAppearance();
        loadStatistics();
        loadChartData();
        setupLineChartAppearance();
        loadRequestsChartData();
    }

    // Настраиваем дизайн графика (убираем лишние линии, легенду и настраиваем оси)
    private void setupChartAppearance() {
        barChartOrgs.getDescription().setEnabled(false);
        barChartOrgs.getLegend().setEnabled(false);
        barChartOrgs.setDrawGridBackground(false);
        barChartOrgs.setDrawBorders(false);

        // ОТКЛЮЧАЕМ ЗУМ И ИНТЕРАКТИВ
        barChartOrgs.setScaleEnabled(false);
        barChartOrgs.setDoubleTapToZoomEnabled(false);
        barChartOrgs.setTouchEnabled(false); // Отключает любые нажатия на столбцы

        // Настраиваем оси и прибиваем столбцы к нулю
        barChartOrgs.getAxisRight().setEnabled(false);
        barChartOrgs.getAxisLeft().setEnabled(false);
        barChartOrgs.getAxisLeft().setDrawGridLines(false);
        barChartOrgs.getAxisLeft().setAxisMinimum(0f); // Убирает висящий зазор снизу

        XAxis xAxis = barChartOrgs.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(Color.parseColor("#94A3B8"));
    }

    // Загрузка общих цифр (уже было)
    private void loadStatistics() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getDashboardStats().enqueue(new Callback<DashboardStats>() {
            @Override
            public void onResponse(Call<DashboardStats> call, Response<DashboardStats> response) {
                if (response.isSuccessful() && response.body() != null) {
                    NumberFormat format = NumberFormat.getInstance(new Locale("ru", "RU"));
                    if (tvUsersCount != null) tvUsersCount.setText(format.format(response.body().getTotalUsers()));
                    if (tvOrgsCount != null) tvOrgsCount.setText(format.format(response.body().getTotalOrganizations()));
                }
            }
            @Override
            public void onFailure(Call<DashboardStats> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки цифр", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Загрузка и отрисовка графика
    private void loadChartData() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getChartData().enqueue(new Callback<List<ChartDataModel>>() {
            @Override
            public void onResponse(Call<List<ChartDataModel>> call, Response<List<ChartDataModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ChartDataModel> rawData = response.body();
                    List<BarEntry> entries = new ArrayList<>();
                    List<String> labels = new ArrayList<>();

                    int totalOrgsForPeriod = 0; // Для цифры 28
                    int lastMonthGrowth = 0;    // Для цифры +5

                    for (int i = 0; i < rawData.size(); i++) {
                        float count = rawData.get(i).getCount();
                        entries.add(new BarEntry(i, count));
                        labels.add(rawData.get(i).getMonth());

                        // Плюсуем всё в общую сумму
                        totalOrgsForPeriod += (int) count;

                        // Сохраняем значение последнего месяца как "прирост"
                        if (i == rawData.size() - 1) {
                            lastMonthGrowth = (int) count;
                        }
                    }

                    // Обновляем текст на экране!
                    if (tvOrgNumber != null) {
                        tvOrgNumber.setText(String.valueOf(totalOrgsForPeriod));
                    }
                    if (tvOrgGrowth != null) {
                        tvOrgGrowth.setText("+" + lastMonthGrowth + " за месяц");
                    }

                    // Настраиваем столбцы
                    BarDataSet dataSet = new BarDataSet(entries, "Организации");
                    dataSet.setColor(Color.parseColor("#2563EB")); // Фирменный синий цвет
                    dataSet.setValueTextColor(Color.parseColor("#64748B"));
                    dataSet.setValueTextSize(10f);

                    dataSet.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            return String.valueOf((int) value);
                        }
                    });

                    BarData barData = new BarData(dataSet);
                    // Закругляем верхушки (опционально, если библиотека поддерживает, иначе будут прямые)
                    barData.setBarWidth(0.5f);

                    // Подставляем месяцы вниз графика
                    barChartOrgs.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
                    barChartOrgs.setData(barData);

                    // Красивая анимация выезда столбцов снизу вверх на 1 секунду
                    barChartOrgs.animateY(1000);
                    barChartOrgs.invalidate(); // Перерисовываем
                }
            }

            @Override
            public void onFailure(Call<List<ChartDataModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки графика", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupLineChartAppearance() {
        if (chartSystemLoad == null) return;

        chartSystemLoad.getDescription().setEnabled(false);
        chartSystemLoad.getLegend().setEnabled(false);
        chartSystemLoad.setDrawGridBackground(false);
        chartSystemLoad.setDrawBorders(false);

        // Отключаем взаимодействие (зум, скролл)
        chartSystemLoad.setTouchEnabled(false);

        // Скрываем все оси
        chartSystemLoad.getXAxis().setEnabled(false);
        chartSystemLoad.getAxisLeft().setEnabled(false);
        chartSystemLoad.getAxisRight().setEnabled(false);
    }

    private void loadRequestsChartData() {
        if (chartSystemLoad == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getRequestsChartData().enqueue(new Callback<List<RequestsChartModel>>() {
            @Override
            public void onResponse(Call<List<RequestsChartModel>> call, Response<List<RequestsChartModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RequestsChartModel> rawData = response.body();
                    List<com.github.mikephil.charting.data.Entry> entries = new ArrayList<>();
                    List<String> labels = new ArrayList<>();

                    for (int i = 0; i < rawData.size(); i++) {
                        entries.add(new com.github.mikephil.charting.data.Entry(i, rawData.get(i).getCount()));
                        labels.add(rawData.get(i).getDay());
                    }

                    com.github.mikephil.charting.data.LineDataSet dataSet = new com.github.mikephil.charting.data.LineDataSet(entries, "Заявки");

                    // Красивый стиль линии (синий, плавный, с легкой заливкой)
                    dataSet.setColor(Color.parseColor("#3B82F6"));
                    dataSet.setLineWidth(2.5f);
                    dataSet.setDrawCircles(true); // Включим кружочки на узлах для красоты
                    dataSet.setCircleColor(Color.parseColor("#3B82F6"));
                    dataSet.setCircleRadius(4f);
                    dataSet.setDrawCircleHole(true);
                    dataSet.setDrawValues(false); // Убираем цифры прямо над линией
                    dataSet.setMode(com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER);
                    dataSet.setDrawFilled(true);
                    dataSet.setFillColor(Color.parseColor("#EFF6FF"));

                    com.github.mikephil.charting.data.LineData lineData = new com.github.mikephil.charting.data.LineData(dataSet);

                    // Подключаем подписи дней недели (Пн, Вт...) вниз графика
                    chartSystemLoad.getXAxis().setEnabled(true);
                    chartSystemLoad.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
                    chartSystemLoad.getXAxis().setDrawGridLines(false);
                    chartSystemLoad.getXAxis().setDrawAxisLine(false);
                    chartSystemLoad.getXAxis().setTextColor(Color.parseColor("#94A3B8"));
                    chartSystemLoad.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels));

                    chartSystemLoad.setData(lineData);
                    chartSystemLoad.animateX(1000); // Анимация выезда слева направо
                    chartSystemLoad.invalidate();
                }
            }

            @Override
            public void onFailure(Call<List<RequestsChartModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки графика заявок", Toast.LENGTH_SHORT).show();
            }
        });
    }


}