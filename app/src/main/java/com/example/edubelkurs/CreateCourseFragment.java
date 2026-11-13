package com.example.edubelkurs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;

import com.example.edubelkurs.models.CreateCourseRequest;
import com.example.edubelkurs.models.UserModel;

public class CreateCourseFragment extends Fragment {

    private String selectedTeacherId = null;
    private String selectedStartDate = null;
    private String selectedEndDate = null;
    private String selectedStartTime = null;
    private String selectedEndTime = null;

    public CreateCourseFragment() {
        // Обязательный пустой конструктор
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_course, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String orgId = prefs.getString("orgId", null);

        if (orgId != null) {
            loadTeachersIntoDropdown(orgId, view.findViewById(R.id.actvTeacher));
        }

        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().popBackStack();
        });

        final String[] selectedComplexity = {"Базовый"};

        com.google.android.material.button.MaterialButton btnBasic = view.findViewById(R.id.btnFilterBasic);
        com.google.android.material.button.MaterialButton btnMedium = view.findViewById(R.id.btnFilterMedium);
        com.google.android.material.button.MaterialButton btnAdvanced = view.findViewById(R.id.btnFilterAdvanced);

        android.view.View.OnClickListener complexityListener = v -> {
            resetComplexityButton(btnBasic);
            resetComplexityButton(btnMedium);
            resetComplexityButton(btnAdvanced);

            com.google.android.material.button.MaterialButton clickedBtn = (com.google.android.material.button.MaterialButton) v;
            clickedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2563EB")));
            clickedBtn.setTextColor(android.graphics.Color.WHITE);
            clickedBtn.setStrokeWidth(0);

            // ВОТ ТУТ МЫ ЗАПИСЫВАЕМ НОВУЮ СЛОЖНОСТЬ В МАССИВ ПРИ КЛИКЕ
            selectedComplexity[0] = clickedBtn.getText().toString();
        };

        if (btnBasic != null) btnBasic.setOnClickListener(complexityListener);
        if (btnMedium != null) btnMedium.setOnClickListener(complexityListener);
        if (btnAdvanced != null) btnAdvanced.setOnClickListener(complexityListener);

        // Настройка календарей
        setupDatePicker((AutoCompleteTextView) view.findViewById(R.id.actvStartDate), true);
        setupDatePicker((AutoCompleteTextView) view.findViewById(R.id.actvEndDate), false);
        setupTimePicker((AutoCompleteTextView) view.findViewById(R.id.actvStartTime), true);
        setupTimePicker((AutoCompleteTextView) view.findViewById(R.id.actvEndTime), false);
        com.google.android.material.textfield.TextInputEditText etCourseName = view.findViewById(R.id.etCourseName);

        // --- 1. ПРОВЕРКА НА РЕДАКТИРОВАНИЕ (ВАЖНО ДЕЛАТЬ ДО КНОПКИ) ---
        String editCourseId = null;
        if (getArguments() != null && getArguments().getString("courseId") != null) {
            editCourseId = getArguments().getString("courseId");

            // Меняем тексты
            ((android.widget.TextView) view.findViewById(R.id.tvTitle)).setText("Редактировать курс");
            com.google.android.material.button.MaterialButton btnMain = view.findViewById(R.id.btnCreateCourse);
            if (btnMain != null) btnMain.setText("Сохранить изменения");

            // Заполняем название
            if (etCourseName != null) etCourseName.setText(getArguments().getString("courseTitle"));

            String savedTeacher = getArguments().getString("courseTeacherName");
            if (savedTeacher != null && !savedTeacher.equals("Не назначен")) {
                AutoCompleteTextView actvTeacher = view.findViewById(R.id.actvTeacher);
                // Передаем false, чтобы при предзаполнении не выпадал список
                if (actvTeacher != null) actvTeacher.setText(savedTeacher, false);
            }

            // Заполняем дату
            String savedDate = getArguments().getString("courseStartDate");
            if (savedDate != null && !savedDate.isEmpty()) {
                AutoCompleteTextView actvStart = view.findViewById(R.id.actvStartDate);
                if (actvStart != null) actvStart.setText(savedDate);
                selectedStartDate = savedDate;
            }

            String savedEndDate = getArguments().getString("courseEndDate");
            if (savedEndDate != null && !savedEndDate.isEmpty()) {
                AutoCompleteTextView actvEnd = view.findViewById(R.id.actvEndDate);
                if (actvEnd != null) actvEnd.setText(savedEndDate);
                selectedEndDate = savedEndDate;
            }

            String savedStart = getArguments().getString("courseStartDate");
            if (savedStart != null && savedStart.contains("T")) {
                String[] parts = savedStart.split("T");

                AutoCompleteTextView actvStart = view.findViewById(R.id.actvStartDate);
                AutoCompleteTextView actvTime = view.findViewById(R.id.actvStartTime);

                if (actvStart != null) actvStart.setText(parts[0]);
                if (actvTime != null) {
                    actvTime.setText(parts[1].length() >= 5 ? parts[1].substring(0, 5) : parts[1]);
                }

                selectedStartDate = parts[0];
                selectedStartTime = parts[1];
            }

            // 2. Парсим дату и время ОКОНЧАНИЯ
            String savedEnd = getArguments().getString("courseEndDate");
            if (savedEnd != null && savedEnd.contains("T")) {
                String[] endParts = savedEnd.split("T");

                android.widget.AutoCompleteTextView actvEnd = view.findViewById(R.id.actvEndDate);
                android.widget.AutoCompleteTextView actvEndTime = view.findViewById(R.id.actvEndTime);

                if (actvEnd != null) actvEnd.setText(endParts[0]);
                if (actvEndTime != null) {
                    actvEndTime.setText(endParts[1].length() >= 5 ? endParts[1].substring(0, 5) : endParts[1]);
                }

                selectedEndDate = endParts[0];
                selectedEndTime = endParts[1];
            }

            // Нажимаем нужную кнопку сложности
            String complexity = getArguments().getString("courseComplexity");
            if ("Средний".equals(complexity) && btnMedium != null) btnMedium.performClick();
            else if ("Продвинутый".equals(complexity) && btnAdvanced != null) btnAdvanced.performClick();
            else if (btnBasic != null) btnBasic.performClick();
        }

        final String finalEditCourseId = editCourseId;

        // --- 2. ЛОГИКА ОТПРАВКИ ДАННЫХ (СОЗДАНИЕ ИЛИ ОБНОВЛЕНИЕ) ---
        View btnCreateCourse = view.findViewById(R.id.btnCreateCourse);
        if (btnCreateCourse != null) {
            btnCreateCourse.setOnClickListener(v -> {
                // 1. Сначала считываем название курса из поля ввода
                String courseName = etCourseName != null && etCourseName.getText() != null
                        ? etCourseName.getText().toString().trim() : "";

                // 2. Делаем проверки
                if (courseName.isEmpty()) {
                    android.widget.Toast.makeText(getContext(), "Введите название курса", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                if (orgId == null) {
                    android.widget.Toast.makeText(getContext(), "Ошибка: Вы не привязаны к организации", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                // 3. Склеиваем даты
                String finalStart = (selectedStartDate != null && selectedStartTime != null) ? selectedStartDate + "T" + selectedStartTime : null;
                String finalEnd = (selectedEndDate != null && selectedEndTime != null) ? selectedEndDate + "T" + selectedEndTime : null;

                // 4. Формируем запрос
                CreateCourseRequest request = new CreateCourseRequest(
                        courseName,
                        "", // description пока пустой
                        selectedTeacherId,
                        finalStart,
                        finalEnd,
                        selectedComplexity[0] // Сложность летит в правильное поле
                );

                com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

                if (finalEditCourseId != null) {
                    // РЕДАКТИРОВАНИЕ
                    api.updateCourse(orgId, finalEditCourseId, request).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
                        @Override
                        public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                            if (response.isSuccessful()) {
                                android.widget.Toast.makeText(getContext(), "Курс обновлен!", android.widget.Toast.LENGTH_SHORT).show();
                                requireActivity().getSupportFragmentManager().popBackStack();
                            } else {
                                android.widget.Toast.makeText(getContext(), "Ошибка обновления", android.widget.Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                            android.widget.Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    // СОЗДАНИЕ
                    api.createCourse(orgId, request).enqueue(new retrofit2.Callback<com.example.edubelkurs.models.CreateCourseResponse>() {
                        @Override
                        public void onResponse(retrofit2.Call<com.example.edubelkurs.models.CreateCourseResponse> call, retrofit2.Response<com.example.edubelkurs.models.CreateCourseResponse> response) {
                            if (response.isSuccessful()) {
                                android.widget.Toast.makeText(getContext(), "Курс успешно создан!", android.widget.Toast.LENGTH_SHORT).show();
                                requireActivity().getSupportFragmentManager().popBackStack();
                            } else {
                                android.widget.Toast.makeText(getContext(), "Ошибка создания курса", android.widget.Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(retrofit2.Call<com.example.edubelkurs.models.CreateCourseResponse> call, Throwable t) {
                            android.widget.Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        }
    }

    private void resetComplexityButton(com.google.android.material.button.MaterialButton btn) {
        if (btn == null) return;
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT));
        btn.setTextColor(android.graphics.Color.parseColor("#475569"));
        btn.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
        btn.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E2E8F0")));
    }

    private void loadTeachersIntoDropdown(String orgId, android.widget.AutoCompleteTextView actvTeacher) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        api.getOrganizationMembers(orgId).enqueue(new retrofit2.Callback<java.util.List<com.example.edubelkurs.models.UserModel>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> call, retrofit2.Response<java.util.List<com.example.edubelkurs.models.UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<com.example.edubelkurs.models.UserModel> members = response.body();

                    java.util.List<String> teacherNames = new java.util.ArrayList<>();
                    java.util.Map<String, String> nameToIdMap = new java.util.HashMap<>();

                    for (UserModel user : members) {
                        if ("teacher".equals(user.getUiMode())) {
                            String firstName = user.getFirstName() != null ? user.getFirstName() : user.getFirstName();
                            String lastName = user.getLastName() != null ? user.getLastName() : user.getLastName();
                            String fullName = firstName + " " + lastName;
                            teacherNames.add(fullName);
                            nameToIdMap.put(fullName, user.getId());
                        }
                    }

                    android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            teacherNames
                    );
                    actvTeacher.setAdapter(adapter);

                    actvTeacher.setOnItemClickListener((parent, view, position, id) -> {
                        String selectedName = adapter.getItem(position);
                        selectedTeacherId = nameToIdMap.get(selectedName);
                    });
                }
            }
            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Не удалось загрузить список преподавателей", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupTimePicker(android.widget.AutoCompleteTextView actv, boolean isStartTime) {
        if (actv == null) return;
        actv.setOnClickListener(v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            new android.app.TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
                String time = String.format(java.util.Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                actv.setText(time);
                if (isStartTime) selectedStartTime = time + ":00";
                else selectedEndTime = time + ":00";
            }, calendar.get(java.util.Calendar.HOUR_OF_DAY), calendar.get(java.util.Calendar.MINUTE), true).show();
        });
    }

    private void setupDatePicker(android.widget.AutoCompleteTextView actv, boolean isStartDate) {
        if (actv == null) return;
        actv.setOnClickListener(v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                String date = String.format(java.util.Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                actv.setText(date);
                if (isStartDate) selectedStartDate = date;
                else selectedEndDate = date;
            }, calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });
    }
}