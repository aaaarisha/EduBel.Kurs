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

import com.example.edubelkurs.adapters.CourseModulesAdapter;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

public class StudentCourseDetailedFragment extends Fragment {

    private CourseModulesAdapter modulesAdapter;
    private String userId;
    private String courseId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_course_detailed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userId", "");

        view.findViewById(R.id.btnBack).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");

            // Находим все элементы
            TextView tvCourseTitle = view.findViewById(R.id.tvCourseTitle);
            TextView tvLevelTop = view.findViewById(R.id.tvLevelTop);
            TextView tvCategoryBadge = view.findViewById(R.id.tvCategoryBadge);
            TextView tvStartDate = view.findViewById(R.id.tvStartDate);
            TextView tvEndDate = view.findViewById(R.id.tvEndDate);
            TextView tvStudentsCount = view.findViewById(R.id.tvStudentsCount);
            TextView tvTeacherInitials = view.findViewById(R.id.tvTeacherInitials);
            TextView tvTeacherName = view.findViewById(R.id.tvTeacherName);
            TextView tvTeacherOrg = view.findViewById(R.id.tvTeacherOrg);

            // 1. Название и Сложность
            tvCourseTitle.setText(getArguments().getString("title"));
            String complexity = getArguments().getString("complexity");
            if (complexity == null || complexity.isEmpty()) complexity = "Базовый";
            tvLevelTop.setText(complexity);
            tvCategoryBadge.setText("IT · " + complexity.toUpperCase());

            // 2. Даты и Студенты
            String startDate = getArguments().getString("startDate");
            String endDate = getArguments().getString("endDate");

            if (tvStartDate != null) tvStartDate.setText(formatDate(startDate));
            if (tvEndDate != null) tvEndDate.setText(formatDate(endDate));
            if (tvStudentsCount != null) tvStudentsCount.setText(String.valueOf(getArguments().getInt("studentsCount", 0)));

            // 3. Преподаватель и Организация
            String teacherName = getArguments().getString("teacherName", "Не назначен");
            String orgName = getArguments().getString("organizationName", "");

            tvTeacherName.setText(teacherName);
            tvTeacherOrg.setText("Преподаватель · " + orgName);

            // Вычисляем инициалы (Например: "Савицкий И." -> "СИ")
            if (!teacherName.equals("Не назначен") && teacherName.length() > 0) {
                String[] parts = teacherName.split(" ");
                if (parts.length >= 2) {
                    tvTeacherInitials.setText((parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase());
                } else {
                    tvTeacherInitials.setText(teacherName.substring(0, 1).toUpperCase());
                }
            } else {
                tvTeacherInitials.setText("—");
            }
        }

        // Настраиваем RecyclerView
        RecyclerView rvCourseModules = view.findViewById(R.id.rvCourseModules);
        rvCourseModules.setLayoutManager(new LinearLayoutManager(getContext()));
        modulesAdapter = new CourseModulesAdapter((section, moduleIndex, sectionIndex) -> {
            Fragment nextFragment;
            Bundle args = new Bundle();
            args.putString("courseId", courseId);
            args.putString("sectionId", section.getId());
            args.putString("title", section.getTitle());

            // Передаем номера модуля и раздела
            args.putInt("moduleIndex", moduleIndex);
            args.putInt("sectionIndex", sectionIndex);

            if ("test".equals(section.getType())) {
                nextFragment = new StudentTestActiveFragment();
                args.putString("testId", section.getTestId());
            } else {
                nextFragment = new StudentLectureFragment();
            }

            nextFragment.setArguments(args);
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, nextFragment)
                    .addToBackStack(null)
                    .commit();
        });
        rvCourseModules.setAdapter(modulesAdapter);

        // Грузим описание и модули с сервера
        loadCourseDetails(view);
    }

    private void loadCourseDetails(View view) {
        if (userId.isEmpty() || courseId == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getStudentCourseHierarchy(userId, courseId).enqueue(new retrofit2.Callback<com.example.edubelkurs.models.CourseHierarchyResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.edubelkurs.models.CourseHierarchyResponse> call, retrofit2.Response<com.example.edubelkurs.models.CourseHierarchyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.edubelkurs.models.CourseHierarchyResponse hierarchy = response.body();

                    TextView tvDescription = view.findViewById(R.id.tvDescription);
                    if (tvDescription != null && hierarchy.getDescription() != null) {
                        tvDescription.setText(hierarchy.getDescription());
                    }

                    modulesAdapter.setModules(hierarchy.getModules());

                    // ОЖИВЛЯЕМ КНОПКУ "ПРОДОЛЖИТЬ ОБУЧЕНИЕ"
                    view.findViewById(R.id.btnContinueLearning).setOnClickListener(v -> {
                        if (hierarchy.getModules() == null || hierarchy.getModules().isEmpty()) return;

                        com.example.edubelkurs.models.SectionResponse targetSection = null;

                        // Ищем первый доступный, но не пройденный урок
                        for (com.example.edubelkurs.models.ModuleResponse mod : hierarchy.getModules()) {
                            for (com.example.edubelkurs.models.SectionResponse sec : mod.getSections()) {
                                if (sec.isUnlocked() && !sec.isCompleted()) {
                                    targetSection = sec;
                                    break;
                                }
                            }
                            if (targetSection != null) break;
                        }

                        // Если все пройдено, берем самый последний урок курса
                        if (targetSection == null) {
                            java.util.List<com.example.edubelkurs.models.SectionResponse> lastMod = hierarchy.getModules().get(hierarchy.getModules().size() - 1).getSections();
                            if (!lastMod.isEmpty()) {
                                targetSection = lastMod.get(lastMod.size() - 1);
                            }
                        }

                        // Переходим на нужный экран
                        if (targetSection != null) {
                            Fragment nextFragment = "test".equals(targetSection.getType()) ? new StudentTestActiveFragment() : new StudentLectureFragment();
                            Bundle args = new Bundle();
                            args.putString("courseId", courseId);
                            args.putString("sectionId", targetSection.getId());
                            args.putString("title", targetSection.getTitle());
                            if (targetSection.getTestId() != null) args.putString("testId", targetSection.getTestId());

                            nextFragment.setArguments(args);
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, nextFragment)
                                    .addToBackStack(null)
                                    .commit();
                        }
                    });
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.edubelkurs.models.CourseHierarchyResponse> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка загрузки курса", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Скрываем нижнее меню при открытии экрана курса
        com.google.android.material.card.MaterialCardView bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) {
            bottomNav.setVisibility(View.GONE);
            bottomNav.setCardElevation(0f); // Убираем тень!
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Возвращаем нижнее меню при уходе с экрана (нажатии "Назад")
        com.google.android.material.card.MaterialCardView bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) {
            bottomNav.setVisibility(View.VISIBLE);
            bottomNav.setCardElevation(16f * getResources().getDisplayMetrics().density); // Возвращаем тень! (16dp)
        }
    }

    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "Скоро";
        try {
            // Если дата с временем (T), отрезаем время
            String datePart = isoDate.contains("T") ? isoDate.split("T")[0] : isoDate;
            java.text.SimpleDateFormat inFormat = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.text.SimpleDateFormat outFormat = new java.text.SimpleDateFormat("d MMMM", new java.util.Locale("ru"));
            java.util.Date date = inFormat.parse(datePart);
            return date != null ? outFormat.format(date) : isoDate;
        } catch (Exception e) {
            return isoDate; // Если не получилось распарсить, возвращаем как есть
        }
    }



}