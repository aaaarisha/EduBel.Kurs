package com.example.edubelkurs;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.CalendarAdapter;
import com.example.edubelkurs.models.ScheduleResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleFragment extends Fragment {
    private RecyclerView rvCalendarDays, rvScheduleList;
    private TextView tvSelectedDay, tvMonthYear;
    private CalendarAdapter calendarAdapter;
    private List<ScheduleResponse> allSchedules = new ArrayList<>();

    private String orgId;
    private String currentUserId;
    private String currentUserMode = "student";
    private Calendar currentDateSelected = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        orgId = prefs.getString("orgId", null);
        currentUserId = prefs.getString("userId", prefs.getString("id", ""));

        // 1. ОПРЕДЕЛЯЕМ РОЛЬ ПО НАЗВАНИЮ АКТИВНОСТИ (ЖЕЛЕЗОБЕТОННО)
        String activityName = requireActivity().getClass().getSimpleName().toLowerCase();

        if (activityName.contains("student")) {
            currentUserMode = "student";
        } else if (activityName.contains("admin")) {
            currentUserMode = "local_admin";
        } else {
            currentUserMode = "teacher";
        }

        // Всплывашка, чтобы ты сразу видел, кем тебя определило
        Toast.makeText(getContext(), "Режим: " + currentUserMode, Toast.LENGTH_SHORT).show();

        tvSelectedDay = view.findViewById(R.id.tvSelectedDay);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        rvCalendarDays = view.findViewById(R.id.rvCalendarDays);
        rvScheduleList = view.findViewById(R.id.rvScheduleList);
        rvScheduleList.setLayoutManager(new LinearLayoutManager(getContext()));

        // 2. ПОКАЗЫВАЕМ ПЛЮС ТОЛЬКО ЛОКАЛЬНОМУ АДМИНУ
        View fabAddLesson = view.findViewById(R.id.fabAddLesson);
        if (fabAddLesson != null) {
            if ("local_admin".equals(currentUserMode)) {
                fabAddLesson.setVisibility(View.VISIBLE);
                fabAddLesson.setOnClickListener(v ->
                        new DialogAddEventFragment().show(getChildFragmentManager(), "AddEventDialog")
                );
            } else {
                fabAddLesson.setVisibility(View.GONE);
            }
        }

        view.findViewById(R.id.btnCalendar).setOnClickListener(v -> showDatePicker());
        setupCalendar();

        loadSchedules();

        getChildFragmentManager().setFragmentResultListener("schedule_updated", getViewLifecycleOwner(), (requestKey, result) -> {
            loadSchedules();
        });
    }

    private void setupCalendar() {
        List<Calendar> daysList = new ArrayList<>();
        Calendar current = Calendar.getInstance();
        for (int i = 0; i < 90; i++) {
            daysList.add((Calendar) current.clone());
            current.add(Calendar.DAY_OF_YEAR, 1);
        }
        rvCalendarDays.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        calendarAdapter = new CalendarAdapter(daysList, this::onDaySelected);
        rvCalendarDays.setAdapter(calendarAdapter);
        onDaySelected(daysList.get(0));
    }

    private void onDaySelected(Calendar date) {
        currentDateSelected = date;
        SimpleDateFormat monthFormat = new SimpleDateFormat("LLLL yyyy", new Locale("ru", "RU"));
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru", "RU"));

        tvMonthYear.setText(capitalize(monthFormat.format(date.getTime())));
        tvSelectedDay.setText(capitalize(dayFormat.format(date.getTime())));

        filterSchedules();
    }

    private void loadSchedules() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        if ("local_admin".equals(currentUserMode)) {
            // Локальный админ грузит расписание своей школы
            if (orgId == null || orgId.isEmpty()) return;
            api.getSchedules(orgId).enqueue(new Callback<List<ScheduleResponse>>() {
                @Override
                public void onResponse(Call<List<ScheduleResponse>> call, Response<List<ScheduleResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        allSchedules = response.body();
                        filterSchedules();
                    }
                }
                @Override
                public void onFailure(Call<List<ScheduleResponse>> call, Throwable t) {}
            });
        } else if ("teacher".equals(currentUserMode)) {
            // Преподаватель грузит личное расписание
            if (currentUserId == null || currentUserId.isEmpty()) return;
            api.getUserSchedules(currentUserId).enqueue(new Callback<List<ScheduleResponse>>() {
                @Override
                public void onResponse(Call<List<ScheduleResponse>> call, Response<List<ScheduleResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        allSchedules = response.body();
                        filterSchedules();
                    }
                }
                @Override
                public void onFailure(Call<List<ScheduleResponse>> call, Throwable t) {}
            });
        } else {
            // СТУДЕНТ грузит только свои вебинары через новый эндпоинт
            if (currentUserId == null || currentUserId.isEmpty()) return;
            api.getStudentAllSchedules(currentUserId).enqueue(new Callback<List<ScheduleResponse>>() {
                @Override
                public void onResponse(Call<List<ScheduleResponse>> call, Response<List<ScheduleResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        allSchedules = response.body();
                        filterSchedules();
                    }
                }
                @Override
                public void onFailure(Call<List<ScheduleResponse>> call, Throwable t) {}
            });
        }
    }

    private void filterSchedules() {
        List<ScheduleResponse> filteredList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String targetDate = sdf.format(currentDateSelected.getTime());

        // Сервер уже отдал только нужные занятия, нам остается отфильтровать их по дате
        for (ScheduleResponse event : allSchedules) {
            if (event.getStartTime() != null && event.getStartTime().startsWith(targetDate)) {
                filteredList.add(event);
            }
        }

        com.example.edubelkurs.adapters.ScheduleAdapter adapter = new com.example.edubelkurs.adapters.ScheduleAdapter(
                filteredList, currentUserMode, new com.example.edubelkurs.adapters.ScheduleAdapter.OnScheduleActionListener() {

            @Override
            public void onEditClick(ScheduleResponse schedule) {
                DialogAddEventFragment dialog = new DialogAddEventFragment();
                Bundle args = new Bundle();
                args.putString("scheduleId", schedule.getId());
                args.putString("title", schedule.getLessonTitle());
                args.putString("courseId", schedule.getCourseId());
                args.putString("teacherId", schedule.getTeacherId());
                args.putString("courseTitle", schedule.getCourseTitle());
                args.putString("teacherName", schedule.getTeacherName());
                args.putString("startTime", schedule.getStartTime());
                args.putString("endTime", schedule.getEndTime());
                args.putString("room", schedule.getRoomNumber());

                dialog.setArguments(args);
                dialog.show(getChildFragmentManager(), "AddEventDialog");
            }

            @Override
            public void onDeleteClick(ScheduleResponse schedule) {
                EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                api.deleteSchedule(orgId, schedule.getId()).enqueue(new Callback<java.util.Map<String, String>>() {
                    @Override
                    public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Занятие удалено", Toast.LENGTH_SHORT).show();
                            loadSchedules();
                        }
                    }
                    @Override
                    public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
                });
            }
        });

        rvScheduleList.setAdapter(adapter);
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void showDatePicker() {
        Calendar current = currentDateSelected != null ? currentDateSelected : Calendar.getInstance();
        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                getContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth, 0, 0, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);
                    int targetPosition = calendarAdapter.getPositionForDate(selectedDate);
                    if (targetPosition != -1) {
                        rvCalendarDays.smoothScrollToPosition(targetPosition);
                        calendarAdapter.setSelectedPosition(targetPosition);
                        onDaySelected(selectedDate);
                    }
                },
                current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.DAY_OF_YEAR, 89);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        datePickerDialog.show();
    }



}

