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

import com.example.edubelkurs.adapters.RequestsCardAdapter;
import com.example.edubelkurs.models.ChartDataModel;
import com.example.edubelkurs.models.DashboardStats;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.yuyakaido.android.cardstackview.CardStackLayoutManager;
import com.yuyakaido.android.cardstackview.CardStackView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.yuyakaido.android.cardstackview.CardStackView;
import com.yuyakaido.android.cardstackview.CardStackLayoutManager;
import com.yuyakaido.android.cardstackview.CardStackListener;
import com.yuyakaido.android.cardstackview.Direction;
import com.example.edubelkurs.adapters.RequestsCardAdapter;
import com.example.edubelkurs.models.PendingRequestModel;



public class GlobalAdminDashboardFragment extends Fragment {

    private TextView tvUsersCount, tvOrgsCount, tvOrgNumber, tvOrgGrowth;
    private BarChart barChartOrgs;
    private CardStackView cardStackView;
    private CardStackLayoutManager manager;
    private RequestsCardAdapter adapter;
    private TextView tvRequestsBadgeCount;
    private android.widget.LinearLayout layoutRequestsHeader;

    public GlobalAdminDashboardFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Убедись, что создашь XML-файл fragment_global_admin_dashboard с нужной версткой
        return inflater.inflate(R.layout.fragment_global_admin_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvUsersCount = view.findViewById(R.id.tvTotalUsers);
        tvOrgsCount = view.findViewById(R.id.tvTotalOrgs);
        tvOrgNumber = view.findViewById(R.id.tvOrgNumber);
        tvOrgGrowth = view.findViewById(R.id.tvOrgGrowth);
        barChartOrgs = view.findViewById(R.id.barChartOrgs);
        tvRequestsBadgeCount = view.findViewById(R.id.tvRequestsBadgeCount);
        layoutRequestsHeader = view.findViewById(R.id.layoutRequestsHeader);

        // Переход на экран полного списка заявок
        layoutRequestsHeader.setOnClickListener(v -> {
            // Предполагается, что ты создашь фрагмент GlobalAdminRequestsFragment
             getParentFragmentManager().beginTransaction()
                   .replace(R.id.fragmentContainer, new GlobalAdminRequestsFragment())
                   .addToBackStack(null)
                   .commit();
        });


        setupChartAppearance();
        loadStatistics();
        loadChartData();
        setupCardStack();
    }

    private void setupChartAppearance() {
        if (barChartOrgs == null) return;
        barChartOrgs.getDescription().setEnabled(false);
        barChartOrgs.getLegend().setEnabled(false);
        barChartOrgs.setDrawGridBackground(false);
        barChartOrgs.setDrawBorders(false);
        barChartOrgs.setScaleEnabled(false);
        barChartOrgs.setDoubleTapToZoomEnabled(false);
        barChartOrgs.setTouchEnabled(false);

        barChartOrgs.getAxisRight().setEnabled(false);
        barChartOrgs.getAxisLeft().setEnabled(false);
        barChartOrgs.getAxisLeft().setDrawGridLines(false);
        barChartOrgs.getAxisLeft().setAxisMinimum(0f);

        XAxis xAxis = barChartOrgs.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(Color.parseColor("#94A3B8"));
    }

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
            public void onFailure(Call<DashboardStats> call, Throwable t) {}
        });
    }

    private void loadChartData() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getChartData().enqueue(new Callback<List<ChartDataModel>>() {
            @Override
            public void onResponse(Call<List<ChartDataModel>> call, Response<List<ChartDataModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ChartDataModel> rawData = response.body();
                    List<BarEntry> entries = new ArrayList<>();
                    List<String> labels = new ArrayList<>();
                    int totalOrgs = 0;
                    int lastMonthGrowth = 0;

                    for (int i = 0; i < rawData.size(); i++) {
                        float count = rawData.get(i).getCount();
                        entries.add(new BarEntry(i, count));
                        labels.add(rawData.get(i).getMonth());
                        totalOrgs += (int) count;
                        if (i == rawData.size() - 1) lastMonthGrowth = (int) count;
                    }

                    if (tvOrgNumber != null) tvOrgNumber.setText(String.valueOf(totalOrgs));
                    if (tvOrgGrowth != null) tvOrgGrowth.setText("+" + lastMonthGrowth + " за месяц");

                    BarDataSet dataSet = new BarDataSet(entries, "Организации");
                    dataSet.setColor(Color.parseColor("#2563EB"));
                    dataSet.setValueTextColor(Color.parseColor("#64748B"));
                    dataSet.setValueTextSize(10f);
                    dataSet.setValueFormatter(new ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            return String.valueOf((int) value);
                        }
                    });

                    BarData barData = new BarData(dataSet);
                    barData.setBarWidth(0.5f);
                    if (barChartOrgs != null) {
                        barChartOrgs.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
                        barChartOrgs.setData(barData);
                        barChartOrgs.animateY(1000);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<ChartDataModel>> call, Throwable t) {}
        });
    }

    // Вызови этот метод в onViewCreated()
    private void setupCardStack() {
        cardStackView = getView().findViewById(R.id.rvRequestsFeed); // ID из твоего XML

        manager = new CardStackLayoutManager(getContext(), new CardStackListener() {
            @Override
            public void onCardDragging(Direction direction, float ratio) {}

            @Override
            public void onCardSwiped(com.yuyakaido.android.cardstackview.Direction direction) {
                int position = manager.getTopPosition() - 1;
                PendingRequestModel request = adapter.getRequests().get(position);

                if (direction == com.yuyakaido.android.cardstackview.Direction.Right) {
                    processRequest(request.getRequestId(), true);
                } else if (direction == com.yuyakaido.android.cardstackview.Direction.Left) {
                    processRequest(request.getRequestId(), false);
                }

                // Обновляем счетчик в прямом эфире без лишних запросов к серверу
                if (tvRequestsBadgeCount != null) {
                    try {
                        int currentCount = Integer.parseInt(tvRequestsBadgeCount.getText().toString());
                        if (currentCount > 0) {
                            tvRequestsBadgeCount.setText(String.valueOf(currentCount - 1));
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
            @Override public void onCardRewound() {}
            @Override public void onCardCanceled() {}
            @Override public void onCardAppeared(View view, int position) {}
            @Override public void onCardDisappeared(View view, int position) {}
        });

        manager.setTranslationInterval(8.0f); // Красивое наложение карточек
        cardStackView.setLayoutManager(manager);

        loadRequests();
    }

    private void loadRequests() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getLocalAdminRequests().enqueue(new Callback<List<PendingRequestModel>>() {
            @Override
            public void onResponse(Call<List<PendingRequestModel>> call, Response<List<PendingRequestModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PendingRequestModel> list = response.body();

                    // ОБНОВЛЯЕМ ЦИФРУ ИМЕННО ЗДЕСЬ!
                    if (tvRequestsBadgeCount != null) {
                        tvRequestsBadgeCount.setText(String.valueOf(list.size()));
                    }

                    // Обработка кликов по кнопкам (если не хотят свайпать)
                    adapter = new RequestsCardAdapter(list, new RequestsCardAdapter.OnRequestActionListener() {
                        @Override
                        public void onApproveClick(PendingRequestModel req) {
                            // Только задаем анимацию вправо. API вызовется автоматически в onCardSwiped!
                            com.yuyakaido.android.cardstackview.SwipeAnimationSetting setting = new com.yuyakaido.android.cardstackview.SwipeAnimationSetting.Builder()
                                    .setDirection(com.yuyakaido.android.cardstackview.Direction.Right)
                                    .build();
                            manager.setSwipeAnimationSetting(setting);
                            cardStackView.swipe();
                        }
                        @Override
                        public void onRejectClick(PendingRequestModel req) {
                            // Только задаем анимацию влево
                            com.yuyakaido.android.cardstackview.SwipeAnimationSetting setting = new com.yuyakaido.android.cardstackview.SwipeAnimationSetting.Builder()
                                    .setDirection(com.yuyakaido.android.cardstackview.Direction.Left)
                                    .build();
                            manager.setSwipeAnimationSetting(setting);
                            cardStackView.swipe();
                        }
                    });
                    cardStackView.setAdapter(adapter);
                }
                else {
                    // ЕСЛИ СЕРВЕР ВЕРНУЛ ОШИБКУ (НАПРИМЕР 404 ИЛИ 500)
                    Toast.makeText(getContext(), "Код ошибки сервера: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<List<PendingRequestModel>> call, Throwable t) {}
        });
    }

    private void processRequest(String requestId, boolean isApproved) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        Call<Void> call = isApproved ? api.approveLocalAdminRequest(requestId) : api.rejectLocalAdminRequest(requestId);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                Toast.makeText(getContext(), isApproved ? "Одобрено" : "Отклонено", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

}