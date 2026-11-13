package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.DashboardCoursesAdapter;
import com.example.edubelkurs.adapters.OrgDropdownAdapter;
import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.models.CourseResponse;
import com.example.edubelkurs.models.ScheduleResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherDashboardFragment extends Fragment {

    private TextView tvUserName, tvInitials;
    private TextView tvNextCourseTitle, tvTimerHours, tvTimerMinutes, tvTimerSeconds;
    private TextView tvWebinarsTodayCount, tvActiveCoursesCount;
    private RecyclerView rvMyLatestCourses;
    private android.widget.LinearLayout llTimerContainer;
    private TextView tvTimerLabel1, tvTimerLabel2, tvTimerLabel3;

    private CountDownTimer countDownTimer;
    private String orgId, userId;

    public TeacherDashboardFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- ВОТ ЭТОТ БЛОК ГАРАНТИРУЕТ ВОЗВРАТ МЕНЮ ---
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottomNavCard);
            if (bottomNav != null) {
                bottomNav.setVisibility(View.VISIBLE);
            }
        }

        // 2. Настраиваем кнопку "Назад"
        View btnBack = view.findViewById(R.id.btnBack); // Убедись, что ID совпадает с твоим XML
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() != null) {
                    // Возвращаем меню перед выходом
                    View bottomNav = getActivity().findViewById(R.id.bottomNavCard);
                    if (bottomNav != null) {
                        bottomNav.setVisibility(View.VISIBLE);
                    }
                    // Закрываем текущий фрагмент
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }

        initViews(view);
        loadUserProfile();
        loadCourses();
        loadSchedules();

        view.findViewById(R.id.tvViewAllMyCourses).setOnClickListener(v -> {
            if (getActivity() instanceof TeacherActivity) {
                TeacherActivity activity = (TeacherActivity) getActivity();
                activity.loadFragment(new TeacherCoursesFragment());
                activity.selectNavItem(R.id.navOrganizations);
            }
        });
    }

    private void initViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvInitials = view.findViewById(R.id.tvInitials);
        // ВОТ ЗДЕСЬ БЫЛ КРАШ: Замени дубликат tvUserName на tvCurrentDate:
        // Если ты удалил tvCurrentDate из XML, тогда тебе нужно удалить переменную tvCurrentDate
        // и метод ее обновления в loadUserProfile! Но раз она есть в объявлении класса, инициализируем её:

        tvNextCourseTitle = view.findViewById(R.id.tvNextCourseTitle);
        tvTimerHours = view.findViewById(R.id.tvTimerHours);
        tvTimerMinutes = view.findViewById(R.id.tvTimerMinutes);
        tvTimerSeconds = view.findViewById(R.id.tvTimerSeconds);

        llTimerContainer = view.findViewById(R.id.llTimerContainer);
        tvTimerLabel1 = view.findViewById(R.id.tvTimerLabel1);
        tvTimerLabel2 = view.findViewById(R.id.tvTimerLabel2);
        tvTimerLabel3 = view.findViewById(R.id.tvTimerLabel3);

        tvWebinarsTodayCount = view.findViewById(R.id.tvWebinarsTodayCount);
        tvActiveCoursesCount = view.findViewById(R.id.tvActiveCoursesCount);

        rvMyLatestCourses = view.findViewById(R.id.rvMyLatestCourses);
        rvMyLatestCourses.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        android.widget.LinearLayout llOrgSelector = view.findViewById(R.id.llOrgSelector);
        TextView tvCurrentOrg = view.findViewById(R.id.tvCurrentOrg);

        if (llOrgSelector != null) {
            llOrgSelector.setOnClickListener(this::showOrgDropdown);
        }

        // Вставляем имя организации из кэша
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String orgName = prefs.getString("orgName", "Организация");
        if (tvCurrentOrg != null) tvCurrentOrg.setText(orgName);
    }

    private void loadUserProfile() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        orgId = prefs.getString("orgId", "");
        userId = prefs.getString("userId", prefs.getString("id", ""));
        String fullName = prefs.getString("userName", "Преподаватель");

        tvUserName.setText(fullName);

        // Формирование инициалов
        String initials = "";
        String[] parts = fullName.split(" ");
        if (parts.length > 0 && !parts[0].isEmpty()) initials += parts[0].substring(0, 1);
        if (parts.length > 1 && !parts[1].isEmpty()) initials += parts[1].substring(0, 1);
        tvInitials.setText(initials.toUpperCase());

        // Установка текущей даты
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru", "RU"));
        String dateStr = sdf.format(new Date());
    }

    private void loadCourses() {
        if (orgId.isEmpty()) return;
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationCourses(orgId).enqueue(new Callback<List<CourseResponse>>() {
            @Override
            public void onResponse(Call<List<CourseResponse>> call, Response<List<CourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CourseResponse> courses = response.body();
                    tvActiveCoursesCount.setText(String.valueOf(courses.size()));

                    DashboardCoursesAdapter adapter = new DashboardCoursesAdapter(courses, course -> {
                        // Клик по карточке курса - можно перекинуть в контент курса
                    });
                    rvMyLatestCourses.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<CourseResponse>> call, Throwable t) {}
        });
    }

    private void loadSchedules() {
        if (userId.isEmpty()) return;
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getUserSchedules(userId).enqueue(new Callback<List<ScheduleResponse>>() {
            @Override
            public void onResponse(Call<List<ScheduleResponse>> call, Response<List<ScheduleResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    processSchedules(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<ScheduleResponse>> call, Throwable t) {}
        });
    }

    private void processSchedules(List<ScheduleResponse> schedules) {
        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = dayFormat.format(new Date());
        long currentTime = System.currentTimeMillis();

        int todayCount = 0;
        long closestTimeDiff = Long.MAX_VALUE;
        ScheduleResponse nextSchedule = null;

        for (ScheduleResponse schedule : schedules) {
            if (schedule.getStartTime() == null) continue;

            if (schedule.getStartTime().startsWith(todayStr)) {
                todayCount++;
            }

            Date startDate = null;
            try {
                // Сначала пробуем с секундами
                startDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(schedule.getStartTime());
            } catch (ParseException e1) {
                try {
                    // Если сервер обрезал секунды, парсим без них
                    startDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault()).parse(schedule.getStartTime());
                } catch (ParseException e2) {
                    e2.printStackTrace();
                }
            }

            if (startDate != null && startDate.getTime() > currentTime) {
                long diff = startDate.getTime() - currentTime;
                if (diff < closestTimeDiff) {
                    closestTimeDiff = diff;
                    nextSchedule = schedule;
                }
            }
        }

        tvWebinarsTodayCount.setText(String.valueOf(todayCount));

        if (nextSchedule != null) {
            llTimerContainer.setVisibility(View.VISIBLE);
            String room = nextSchedule.getRoomNumber() != null ? nextSchedule.getRoomNumber() : "Онлайн";
            tvNextCourseTitle.setText(nextSchedule.getLessonTitle() + " · " + room);
            startTimer(closestTimeDiff);
        } else {
            llTimerContainer.setVisibility(View.GONE);
            tvNextCourseTitle.setText("Нет ближайших занятий");
            if (countDownTimer != null) countDownTimer.cancel();
        }
    }

    private void startTimer(long millisUntilFinished) {
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(millisUntilFinished, 1000) {
            @Override
            public void onTick(long millis) {
                long days = TimeUnit.MILLISECONDS.toDays(millis);
                long hours = TimeUnit.MILLISECONDS.toHours(millis);
                long mins = TimeUnit.MILLISECONDS.toMinutes(millis);
                long secs = TimeUnit.MILLISECONDS.toSeconds(millis);

                if (days > 0) {
                    // Больше суток: показываем Дни, Часы, Минуты
                    tvTimerLabel1.setText("ДНЕЙ");
                    tvTimerLabel2.setText("ЧАСОВ");
                    tvTimerLabel3.setText("МИНУТ");

                    tvTimerHours.setText(String.format(Locale.getDefault(), "%02d", days));
                    tvTimerMinutes.setText(String.format(Locale.getDefault(), "%02d", hours % 24));
                    tvTimerSeconds.setText(String.format(Locale.getDefault(), "%02d", mins % 60));
                } else {
                    // Меньше суток: показываем Часы, Минуты, Секунды
                    tvTimerLabel1.setText("ЧАС");
                    tvTimerLabel2.setText("МИН");
                    tvTimerLabel3.setText("СЕК");

                    tvTimerHours.setText(String.format(Locale.getDefault(), "%02d", hours));
                    tvTimerMinutes.setText(String.format(Locale.getDefault(), "%02d", mins % 60));
                    tvTimerSeconds.setText(String.format(Locale.getDefault(), "%02d", secs % 60));
                }
            }

            @Override
            public void onFinish() {
                loadSchedules(); // Обновляем данные, когда таймер истек
            }
        }.start();
    }

    private void showOrgDropdown(View anchor) {
        View popupView = getLayoutInflater().inflate(R.layout.item_org_dropdown_menu, null);

        android.widget.PopupWindow popupWindow = new android.widget.PopupWindow(
                popupView,
                (int) (342 * getResources().getDisplayMetrics().density),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );

        popupWindow.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popupWindow.setElevation(16f);

        View btnAddOrg = popupView.findViewById(R.id.btnAddOrg);
        if (btnAddOrg != null) {
            btnAddOrg.setOnClickListener(v -> {
                popupWindow.dismiss();
                new TeacherAddOrgDialog().show(getChildFragmentManager(), "AddOrgDialog");
            });
        }

        RecyclerView rvOrganizations = popupView.findViewById(R.id.rvOrganizations);
        rvOrganizations.setLayoutManager(new LinearLayoutManager(getContext()));

        // 1. ПОКАЗЫВАЕМ ОКНО СРАЗУ ЖЕ ПРИ КЛИКЕ!
        popupWindow.showAsDropDown(anchor, 0, 16);

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        // 2. А ТЕПЕРЬ ИДЕМ ЗА ДАННЫМИ
        api.getUserOrganizations(userId).enqueue(new Callback<List<ActiveOrganizationResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveOrganizationResponse>> call, Response<List<ActiveOrganizationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    OrgDropdownAdapter adapter = new OrgDropdownAdapter(response.body(), orgId, clickedOrg -> {
                        popupWindow.dismiss();
                        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                        prefs.edit()
                                .putString("orgId", clickedOrg.getId())
                                .putString("orgName", clickedOrg.getName())
                                .apply();

                        if (getActivity() instanceof TeacherActivity) {
                            ((TeacherActivity) getActivity()).loadFragment(new TeacherDashboardFragment());
                        }
                    });

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> rvOrganizations.setAdapter(adapter));
                    }
                } else {
                    // ЕСЛИ СЕРВЕР ВЕРНУЛ ОШИБКУ, ВЫВОДИМ В ЛОГ:
                    android.util.Log.e("MY_ORG", "Ошибка API: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<List<ActiveOrganizationResponse>> call, Throwable t) {
                android.util.Log.e("MY_ORG", "Ошибка сети: " + t.getMessage());
            }
        });
    }

}