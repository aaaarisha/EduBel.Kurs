package com.example.edubelkurs;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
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
    private Calendar currentDateSelected = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orgId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("orgId", null);
        tvSelectedDay = view.findViewById(R.id.tvSelectedDay);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        rvCalendarDays = view.findViewById(R.id.rvCalendarDays);
        rvScheduleList = view.findViewById(R.id.rvScheduleList);
        rvScheduleList.setLayoutManager(new LinearLayoutManager(getContext()));

        view.findViewById(R.id.fabAddLesson).setOnClickListener(v ->
                new DialogAddEventFragment().show(getChildFragmentManager(), "AddEventDialog")
        );

        view.findViewById(R.id.btnCalendar).setOnClickListener(v -> showDatePicker());

        setupCalendar();
        if (orgId != null) loadSchedules();

        getChildFragmentManager().setFragmentResultListener("schedule_updated", getViewLifecycleOwner(), (requestKey, result) -> {
            if (orgId != null) loadSchedules();
        });

    }

    private void setupCalendar() {
        List<Calendar> daysList = new ArrayList<>();
        Calendar current = Calendar.getInstance();

        // Автоматическая генерация 90 дней вперед (Java сама меняет месяцы и года)
        for (int i = 0; i < 90; i++) {
            daysList.add((Calendar) current.clone());
            current.add(Calendar.DAY_OF_YEAR, 1);
        }

        rvCalendarDays.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        calendarAdapter = new CalendarAdapter(daysList, this::onDaySelected);
        rvCalendarDays.setAdapter(calendarAdapter);

        // Применяем сегодняшнюю дату при загрузке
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
    }

    private void filterSchedules() {
        List<ScheduleResponse> filteredList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String targetDate = sdf.format(currentDateSelected.getTime());

        for (ScheduleResponse event : allSchedules) {
            if (event.getStartTime() != null && event.getStartTime().startsWith(targetDate)) {
                filteredList.add(event);
            }
        }

        // Подключаем наш новый адаптер
        com.example.edubelkurs.adapters.ScheduleAdapter adapter = new com.example.edubelkurs.adapters.ScheduleAdapter(filteredList, new com.example.edubelkurs.adapters.ScheduleAdapter.OnScheduleActionListener() {

            @Override
            public void onEditClick(ScheduleResponse schedule) {
                DialogAddEventFragment dialog = new DialogAddEventFragment();
                Bundle args = new Bundle();
                args.putString("scheduleId", schedule.getId());
                args.putString("title", schedule.getLessonTitle());
                args.putString("courseId", schedule.getId()); // Убедись, что геттеры существуют в модели
                args.putString("teacherId", schedule.getId());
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
                // Вызываем удаление на сервере
                EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                api.deleteSchedule(orgId, schedule.getId()).enqueue(new Callback<java.util.Map<String, String>>() {
                    @Override
                    public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                        if (response.isSuccessful()) {
                            android.widget.Toast.makeText(getContext(), "Занятие удалено", android.widget.Toast.LENGTH_SHORT).show();
                            loadSchedules(); // Перезагружаем список
                        }
                    }

                    @Override
                    public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                        android.widget.Toast.makeText(getContext(), "Ошибка удаления", android.widget.Toast.LENGTH_SHORT).show();
                    }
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

                    // Ищем индекс выбранной даты в адаптере
                    int targetPosition = calendarAdapter.getPositionForDate(selectedDate);

                    if (targetPosition != -1) {
                        // Дата найдена в нашем сгенерированном диапазоне (90 дней)
                        rvCalendarDays.smoothScrollToPosition(targetPosition);
                        calendarAdapter.setSelectedPosition(targetPosition);
                        onDaySelected(selectedDate);
                    } else {
                        android.widget.Toast.makeText(getContext(), "Выбранная дата вне доступного диапазона", android.widget.Toast.LENGTH_SHORT).show();
                    }
                },
                current.get(Calendar.YEAR),
                current.get(Calendar.MONTH),
                current.get(Calendar.DAY_OF_MONTH)
        );

        // Ограничиваем выбор дат: от сегодня и на 90 дней вперед
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000); // Сегодня

        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.DAY_OF_YEAR, 89);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis()); // +89 дней

        datePickerDialog.show();
    }

}