package com.example.edubelkurs;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.edubelkurs.models.CourseResponse;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DialogAddEventFragment extends BottomSheetDialogFragment {

    private TextView tvCourse, tvTeacher, tvDate, tvStartTime, tvEndTime;
    private String selectedCourseId = null;
    private String selectedTeacherId = null;
    private String orgId;
    private String editScheduleId = null;

    // Списки для хранения загруженных данных
    private List<CourseResponse> coursesList = new ArrayList<>();
    private List<UserModel> teachersList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_event, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        orgId = prefs.getString("orgId", null);

        // Привязываем TextView из макета
        tvCourse = view.findViewById(R.id.tvCourse);
        tvTeacher = view.findViewById(R.id.tvTeacher);
        tvDate = view.findViewById(R.id.tvDate);
        tvStartTime = view.findViewById(R.id.tvStartTime);
        tvEndTime = view.findViewById(R.id.tvEndTime);

        // 1. Активируем выбор даты и времени
        setupDateAndTimePickers(view);

        // 2. Загружаем курсы и преподавателей с сервера
        if (orgId != null) {
            loadCourses(view);
            loadTeachers(view);
        }

        // Находим кнопку и инпуты
        android.widget.Button btnSchedule = view.findViewById(R.id.btnSchedule);
        android.widget.EditText etEventName = view.findViewById(R.id.etEventName);
        android.widget.EditText etLocation = view.findViewById(R.id.etLocation);

        // 1. ЗАПОЛНЯЕМ ПОЛЯ ПРИ ОТКРЫТИИ ШТОРКИ (ЕСЛИ ЭТО РЕДАКТИРОВАНИЕ)
        Bundle args = getArguments();
        if (args != null && args.containsKey("scheduleId")) {
            editScheduleId = args.getString("scheduleId");

            // Подставляем текст
            etEventName.setText(args.getString("title"));
            etLocation.setText(args.getString("room"));
            tvCourse.setText(args.getString("courseTitle"));
            tvTeacher.setText(args.getString("teacherName"));

            // Восстанавливаем скрытые ID для отправки на бэкенд
            selectedCourseId = args.getString("courseId");
            selectedTeacherId = args.getString("teacherId");

            // Парсим дату и время из ISO-формата
            String startFull = args.getString("startTime");
            String endFull = args.getString("endTime");
            if (startFull != null && startFull.contains("T")) {
                tvDate.setText(startFull.split("T")[0]);
                tvStartTime.setText(startFull.split("T")[1].substring(0, 5));
            }
            if (endFull != null && endFull.contains("T")) {
                tvEndTime.setText(endFull.split("T")[1].substring(0, 5));
            }

            // Меняем текст существующей кнопки без пересоздания переменной
            btnSchedule.setText("Сохранить изменения");
        }

        // 2. ОТПРАВЛЯЕМ ДАННЫЕ ПРИ КЛИКЕ
        btnSchedule.setOnClickListener(v -> {
            String title = etEventName.getText().toString().trim();
            String date = tvDate.getText().toString();
            String startTime = tvStartTime.getText().toString();
            String endTime = tvEndTime.getText().toString();
            String location = etLocation.getText().toString().trim();

            // === 1. ВАЛИДАЦИЯ ПУСТЫХ ПОЛЕЙ ===
            if (title.isEmpty()) {
                android.widget.Toast.makeText(getContext(), "Введите название мероприятия", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedCourseId == null) {
                android.widget.Toast.makeText(getContext(), "Выберите курс из списка", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            // === 2. ВАЛИДАЦИЯ ВРЕМЕНИ (Конец должен быть позже начала) ===
            try {
                String[] startParts = startTime.split(":");
                String[] endParts = endTime.split(":");

                int startMins = Integer.parseInt(startParts[0]) * 60 + Integer.parseInt(startParts[1]);
                int endMins = Integer.parseInt(endParts[0]) * 60 + Integer.parseInt(endParts[1]);

                if (endMins <= startMins) {
                    android.widget.Toast.makeText(getContext(), "Время окончания должно быть позже начала", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                // Опционально: минимальная длительность занятия — 30 минут
                if (endMins - startMins < 30) {
                    android.widget.Toast.makeText(getContext(), "Минимальная длительность занятия — 30 минут", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (Exception e) {
                android.widget.Toast.makeText(getContext(), "Пожалуйста, выберите корректное время", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            // === 3. ПОДГОТОВКА ДАННЫХ ДЛЯ ОТПРАВКИ ===
            String startTimestamp = date + "T" + startTime + ":00";
            String endTimestamp = date + "T" + endTime + ":00";

            if (location.isEmpty()) location = "Онлайн";

            com.example.edubelkurs.models.ScheduleRequest request = new com.example.edubelkurs.models.ScheduleRequest(
                    selectedCourseId,
                    selectedTeacherId,
                    title,
                    startTimestamp,
                    endTimestamp,
                    location
            );

            EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

            retrofit2.Callback<java.util.Map<String, String>> callback = new retrofit2.Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        android.widget.Toast.makeText(getContext(), editScheduleId != null ? "Обновлено!" : "Создано!", android.widget.Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().setFragmentResult("schedule_updated", new Bundle());
                        dismiss();
                    } else {
                        android.widget.Toast.makeText(getContext(), "Ошибка сервера: " + response.code(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                    android.widget.Toast.makeText(getContext(), "Ошибка сети", android.widget.Toast.LENGTH_SHORT).show();
                }
            };

            if (editScheduleId != null) {
                api.updateSchedule(orgId, editScheduleId, request).enqueue(callback);
            } else {
                api.createSchedule(orgId, request).enqueue(callback);
            }
        });

    }

    private void setupDateAndTimePickers(View view) {
        Calendar calendar = Calendar.getInstance();

        // ВЫБОР ДАТЫ
        view.findViewById(R.id.cardDate).setOnClickListener(v -> {
            new DatePickerDialog(getContext(), (picker, year, month, dayOfMonth) -> {
                // Форматируем дату в YYYY-MM-DD для отправки на сервер
                String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                tvDate.setText(date);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // ВЫБОР ВРЕМЕНИ НАЧАЛА
        view.findViewById(R.id.cardStartTime).setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (picker, hourOfDay, minute) -> {
                String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                tvStartTime.setText(time);
            }, 10, 0, true).show(); // true для 24-часового формата
        });

        // ВЫБОР ВРЕМЕНИ ОКОНЧАНИЯ
        view.findViewById(R.id.cardEndTime).setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (picker, hourOfDay, minute) -> {
                String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                tvEndTime.setText(time);
            }, 11, 30, true).show();
        });
    }

    private void loadCourses(View view) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationCourses(orgId).enqueue(new Callback<List<CourseResponse>>() {
            @Override
            public void onResponse(Call<List<CourseResponse>> call, Response<List<CourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    coursesList = response.body();
                    // Передаем 'v' (саму карточку) в метод, чтобы привязать к ней меню
                    view.findViewById(R.id.cardCourse).setOnClickListener(v -> showCoursesDialog(v));
                }
            }
            @Override
            public void onFailure(Call<List<CourseResponse>> call, Throwable t) {}
        });
    }

    private void loadTeachers(View view) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationMembers(orgId).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (UserModel user : response.body()) {
                        if ("teacher".equals(user.getUiMode())) {
                            teachersList.add(user);
                        }
                    }
                    // Передаем 'v' (саму карточку) в метод
                    view.findViewById(R.id.cardTeacher).setOnClickListener(v -> showTeachersDialog(v));
                }
            }
            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {}
        });
    }

    private void showCoursesDialog(View anchor) {
        android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(getContext(), anchor);

        for (int i = 0; i < coursesList.size(); i++) {
            // Добавляем пункт: groupId=0, itemId=i (индекс в списке), order=0, title=Название курса
            popupMenu.getMenu().add(0, i, 0, coursesList.get(i).getTitle());
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int position = item.getItemId(); // Получаем индекс обратно
            selectedCourseId = coursesList.get(position).getId();
            tvCourse.setText(coursesList.get(position).getTitle());
            return true;
        });

        popupMenu.show();
    }

    private void showTeachersDialog(View anchor) {
        android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(getContext(), anchor);

        for (int i = 0; i < teachersList.size(); i++) {
            String firstName = teachersList.get(i).getFirstName() != null ? teachersList.get(i).getFirstName() : "";
            String lastName = teachersList.get(i).getLastName() != null ? teachersList.get(i).getLastName() : "";
            String fullName = (firstName + " " + lastName).trim();

            popupMenu.getMenu().add(0, i, 0, fullName);
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int position = item.getItemId();
            selectedTeacherId = teachersList.get(position).getId();
            tvTeacher.setText(item.getTitle());
            return true;
        });

        popupMenu.show();
    }
}