package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.models.CourseResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherCoursesFragment extends Fragment {

    private List<CourseResponse> allCourses = new ArrayList<>();
    private String currentSearchText = "";
    private String currentFilterCategory = "Все";

    private MaterialButton btnFilterAll, btnFilterBasic, btnFilterMedium, btnFilterAdvanced;
    private RecyclerView rvCourses;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCourses = view.findViewById(R.id.rvCourses);
        setupSearch(view);
        setupFilters(view);

        String orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);
        android.util.Log.d("MY_COURSES", "orgId из памяти: " + orgId); // <--- ЛОГ 1

        if (orgId != null) {
            loadCourses(orgId);
        } else {
            android.util.Log.e("MY_COURSES", "orgId == NULL! Запрос не отправлен.");
        }



    }

    private void setupSearch(View view) {
        EditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchText = s.toString().trim().toLowerCase();
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilters(View view) {
        btnFilterAll = view.findViewById(R.id.btnFilterAll);
        btnFilterBasic = view.findViewById(R.id.btnFilterBasic);
        btnFilterMedium = view.findViewById(R.id.btnFilterMedium);
        btnFilterAdvanced = view.findViewById(R.id.btnFilterAdvanced);

        View.OnClickListener filterListener = v -> {
            resetFilterButtons();
            MaterialButton clickedBtn = (MaterialButton) v;

            // Активное состояние (Синий фон, белый текст)
            clickedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2563EB")));
            clickedBtn.setTextColor(Color.WHITE);
            clickedBtn.setStrokeWidth(0);

            currentFilterCategory = clickedBtn.getText().toString();
            applyFilters();
        };

        btnFilterAll.setOnClickListener(filterListener);
        btnFilterBasic.setOnClickListener(filterListener);
        btnFilterMedium.setOnClickListener(filterListener);
        btnFilterAdvanced.setOnClickListener(filterListener);
    }

    private void resetFilterButtons() {
        MaterialButton[] buttons = {btnFilterAll, btnFilterBasic, btnFilterMedium, btnFilterAdvanced};
        for (MaterialButton btn : buttons) {
            // Неактивное состояние (Прозрачный фон, серый текст, рамка)
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT));
            btn.setTextColor(Color.parseColor("#5A6B85"));
            btn.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#E2E8F0")));
            btn.setStrokeWidth(3);
        }
    }

    private void applyFilters() {
        List<CourseResponse> filteredList = new ArrayList<>();

        // Получаем ID текущего авторизованного преподавателя
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String currentUserId = prefs.getString("userId", "");

        for (CourseResponse course : allCourses) {
            boolean matchesSearch = course.getTitle().toLowerCase().contains(currentSearchText);
            boolean matchesCategory = currentFilterCategory.equals("Все") ||
                    (course.getCategoryName() != null && course.getCategoryName().equalsIgnoreCase(currentFilterCategory));

            // ВЫВОДИМ В ЛОГ ID ДЛЯ СРАВНЕНИЯ:
            android.util.Log.d("MY_COURSES", "Мой ID: '" + currentUserId + "' | ID Препода курса: '" + course.getTeacherId() + "'");

            boolean isMyCourse = currentUserId.equals(course.getTeacherId());

            // ВРЕМЕННО УБИРАЕМ && isMyCourse, чтобы убедиться, что карточки в принципе грузятся
            if (matchesSearch && matchesCategory /* && isMyCourse */) {
                filteredList.add(course);
            }
        }

        // Подключаем адаптер и обрабатываем клик
        com.example.edubelkurs.adapters.MyCoursesAdapter adapter = new com.example.edubelkurs.adapters.MyCoursesAdapter(filteredList, course -> {

            // ПЕРЕХОД ВО ФРАГМЕНТ РЕДАКТИРОВАНИЯ КОНТЕНТА КУРСА
            TeacherCourseContentFragment fragment = new TeacherCourseContentFragment();
            Bundle args = new Bundle();
            args.putString("courseId", course.getId());
            fragment.setArguments(args);

            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null) // Чтобы можно было вернуться по кнопке "Назад"
                    .commit();
        });

        rvCourses.setAdapter(adapter);
    }

    private void loadCourses(String orgId) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationCourses(orgId).enqueue(new retrofit2.Callback<List<CourseResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<List<CourseResponse>> call, retrofit2.Response<List<CourseResponse>> response) {
                android.util.Log.d("MY_COURSES", "Ответ сервера: " + response.code()); // <--- ЛОГ 2

                if (response.isSuccessful() && response.body() != null) {
                    allCourses = response.body();
                    android.util.Log.d("MY_COURSES", "Загружено курсов: " + allCourses.size()); // <--- ЛОГ 3
                    applyFilters();
                } else {
                    android.util.Log.e("MY_COURSES", "Ошибка API: " + response.message());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<CourseResponse>> call, Throwable t) {
                android.util.Log.e("MY_COURSES", "Ошибка сети: " + t.getMessage());
            }
        });
    }



}