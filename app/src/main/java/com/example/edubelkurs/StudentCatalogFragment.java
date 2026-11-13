package com.example.edubelkurs;

import android.content.Context;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.CatalogAdapter;
import com.example.edubelkurs.models.CourseCatalogResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentCatalogFragment extends Fragment {

    private RecyclerView rvCatalogCourses;
    private String userId;
    private List<CourseCatalogResponse> allCourses = new ArrayList<>();
    private CatalogAdapter adapter;

    // Переменные для чипов (сложность)
    private MaterialCardView filterAll, filterBasic, filterMedium, filterAdvanced;
    private String currentLevelChip = "";

    // Переменные состояния для шторки фильтров
    private String currentOrgName = "Все организации";
    private String currentDate = null;
    private boolean currentSortPopular = true;
    private String currentStatus = "ALL";

    public StudentCatalogFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userId", "");
        rvCatalogCourses = view.findViewById(R.id.rvCatalogCourses);
        rvCatalogCourses.setLayoutManager(new LinearLayoutManager(getContext()));
        TextView tvTitle = view.findViewById(R.id.tvTitle);

        initChips(view);

        // При создании фрагмента, например в onViewCreated:
        boolean isFavoritesMode = false;
        if (getArguments() != null) {
            isFavoritesMode = getArguments().getBoolean("isFavoritesMode", false);
        }

        if (tvTitle != null) {
            if (isFavoritesMode) {
                tvTitle.setText("Мои избранные курсы");
            } else {
                tvTitle.setText("Каталог курсов");
            }
        }
        loadCatalog();

        // Кнопка расширенных фильтров (Шторка)
        view.findViewById(R.id.btnAdvancedFilters).setOnClickListener(v -> {
            FilterFragment filterSheet = new FilterFragment();
            // Передаем текущие сохраненные фильтры и слушатель
            filterSheet.setFilterData(currentOrgName, currentDate, currentSortPopular, currentStatus,
                    (orgName, date, sortPopular, status) -> {
                        // Сохраняем новые фильтры в сессии фрагмента
                        currentOrgName = orgName;
                        currentDate = date;
                        currentSortPopular = sortPopular;
                        currentStatus = status;

                        // Применяем все фильтры сразу
                        applyAllFilters();
                    });
            filterSheet.show(getChildFragmentManager(), "FiltersBottomSheet");
        });

        loadCatalog();
    }

    private void initChips(View view) {
        filterAll = view.findViewById(R.id.filterAll);
        filterBasic = view.findViewById(R.id.filterBasic);
        filterMedium = view.findViewById(R.id.filterMedium);
        filterAdvanced = view.findViewById(R.id.filterAdvanced);

        View.OnClickListener chipListener = v -> {
            resetChips();
            setActiveChip((MaterialCardView) v);

            if (v.getId() == R.id.filterBasic) currentLevelChip = "Базовый";
            else if (v.getId() == R.id.filterMedium) currentLevelChip = "Средний";
            else if (v.getId() == R.id.filterAdvanced) currentLevelChip = "Продвинутый";
            else currentLevelChip = ""; // Все

            applyAllFilters();
        };

        filterAll.setOnClickListener(chipListener);
        filterBasic.setOnClickListener(chipListener);
        filterMedium.setOnClickListener(chipListener);
        filterAdvanced.setOnClickListener(chipListener);
    }

    // Комбинированный метод фильтрации (Чипы + Шторка)
    private void applyAllFilters() {
        if (allCourses.isEmpty()) return;

        List<CourseCatalogResponse> filteredList = new ArrayList<>();

        for (CourseCatalogResponse course : allCourses) {
            String courseComplexity = course.getComplexity() != null ? course.getComplexity() : "Базовый";
            String courseOrg = course.getOrganizationName() != null ? course.getOrganizationName() : "";
            String courseDate = course.getStartDate() != null ? course.getStartDate() : "";

            // 1. Проверка чипа (сложность)
            boolean matchLevel = currentLevelChip.isEmpty() || courseComplexity.equalsIgnoreCase(currentLevelChip);

            // 2. Проверка организации
            boolean matchOrg = currentOrgName.equals("Все организации") || courseOrg.equals(currentOrgName);

            // 3. Проверка даты (начинается с выбранной даты)
            boolean matchDate = currentDate == null || courseDate.startsWith(currentDate);

            // 4. Проверка статуса участия
            boolean matchStatus = true;
            if (currentStatus.equals("ENROLLED")) {
                matchStatus = course.isEnrolled();
            } else if (currentStatus.equals("NOT_ENROLLED")) {
                matchStatus = !course.isEnrolled();
            }

            if (matchLevel && matchOrg && matchDate && matchStatus) {
                filteredList.add(course);
            }
        }

        // 5. Сортировка по популярности
        if (currentSortPopular) {
            filteredList.sort((c1, c2) -> Integer.compare(c2.getStudentsCount(), c1.getStudentsCount()));
        }

        // Обновляем адаптер
        if (adapter != null) {
            adapter.setCourses(filteredList);
            adapter.notifyDataSetChanged();
        }
    }

    private void resetChips() {
        MaterialCardView[] chips = {filterAll, filterBasic, filterMedium, filterAdvanced};
        for (MaterialCardView chip : chips) {
            chip.setCardBackgroundColor(Color.WHITE);
            chip.setStrokeColor(Color.parseColor("#E2E8F0"));
            chip.setStrokeWidth(1);
            TextView tv = (TextView) chip.getChildAt(0);
            tv.setTextColor(Color.parseColor("#5A6B85"));
        }
    }

    private void setActiveChip(MaterialCardView chip) {
        chip.setCardBackgroundColor(Color.parseColor("#2563EB"));
        chip.setStrokeWidth(0);
        TextView tv = (TextView) chip.getChildAt(0);
        tv.setTextColor(Color.WHITE);
    }

    private void loadCatalog() {
        if (userId.isEmpty()) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        // ПРОВЕРЯЕМ РЕЖИМ (Каталог или Избранное)
        boolean isFavoritesMode = false;
        if (getArguments() != null) {
            isFavoritesMode = getArguments().getBoolean("isFavoritesMode", false);
        }

        // ВЫБИРАЕМ НУЖНЫЙ ЭНДПОИНТ
        Call<List<CourseCatalogResponse>> call = isFavoritesMode
                ? api.getFavoriteCourses(userId)
                : api.getCatalogCourses(userId);

        call.enqueue(new Callback<List<CourseCatalogResponse>>() {
            @Override
            public void onResponse(Call<List<CourseCatalogResponse>> call, Response<List<CourseCatalogResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allCourses = response.body();

                    adapter = new CatalogAdapter(new ArrayList<>(allCourses), new CatalogAdapter.OnCourseClickListener() {
                        @Override
                        public void onEnrollClick(String courseId, int position) {
                            enrollCourse(courseId, position);
                        }

                        @Override
                        public void onOpenCourseClick(CourseCatalogResponse course) {
                            StudentCourseDetailedFragment fragment = new StudentCourseDetailedFragment();
                            Bundle args = new Bundle();
                            args.putString("courseId", course.getId());
                            args.putString("title", course.getTitle());
                            args.putString("complexity", course.getComplexity());
                            args.putString("startDate", course.getStartDate());
                            args.putString("endDate", course.getEndDate());
                            args.putString("teacherName", course.getTeacherName());
                            args.putString("organizationName", course.getOrganizationName());
                            args.putInt("studentsCount", course.getStudentsCount());

                            fragment.setArguments(args);

                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, fragment)
                                    .addToBackStack(null)
                                    .commit();
                        }

                        // ОБРАБАТЫВАЕМ КЛИК ПО ИЗБРАННОМУ
                        @Override
                        public void onFavoriteClick(String courseId, int position) {
                            api.toggleFavorite(userId, courseId).enqueue(new Callback<java.util.Map<String, String>>() {
                                @Override
                                public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                                    if (!response.isSuccessful()) {
                                        Toast.makeText(getContext(), "Ошибка синхронизации избранного", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {}
                            });
                        }
                    });

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            rvCatalogCourses.setAdapter(adapter);
                            applyAllFilters();
                        });
                    }
                }
            }

            @Override
            public void onFailure(Call<List<CourseCatalogResponse>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки каталога", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enrollCourse(String courseId, int position) {

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(getContext(), "Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            return;
        }

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.enrollInCourse(userId, courseId).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Вы успешно записались на курс!", Toast.LENGTH_SHORT).show();

                    // 1. Обновляем в базовом списке (чтобы фильтры не сбросили состояние)
                    for (CourseCatalogResponse c : allCourses) {
                        if (c.getId().equals(courseId)) {
                            c.setEnrolled(true);
                            break;
                        }
                    }

                    // 2. Мгновенно перерисовываем кнопку через адаптер
                    if (adapter != null) {
                        adapter.updateCourseEnrollment(courseId);
                    }
                } else {
                    Toast.makeText(getContext(), "Не удалось записаться. Возможно, вы уже на этом курсе.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }




}