package com.example.edubelkurs;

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
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.models.ActiveCourseResponse;
import com.example.edubelkurs.models.StudentProgressResponse;
import com.example.edubelkurs.models.StudentScheduleResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentHomeFragment extends Fragment {

    private TextView tvUserNameGreeting, tvAvatarInitials;
    private TextView tvOverallProgressPercentage;
    private View vProgressFill;
    private RecyclerView rvActiveCoursesHorizontal, rvTodayClasses;

    private String userId;
    private EduBelApi api;

    public StudentHomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData();

        api = ApiClient.getClient().create(EduBelApi.class);
        if (!userId.isEmpty()) {
            loadProgress();
            loadActiveCourses();
            loadTodaySchedules();
        }
    }

    private void initViews(View view) {

        tvUserNameGreeting = view.findViewById(R.id.tvUserNameGreeting);
        tvAvatarInitials = view.findViewById(R.id.tvAvatarInitials);
        tvOverallProgressPercentage = view.findViewById(R.id.tvOverallProgressPercentage);
        vProgressFill = view.findViewById(R.id.vProgressFill);

        rvActiveCoursesHorizontal = view.findViewById(R.id.rvActiveCoursesHorizontal);
        rvActiveCoursesHorizontal.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        rvTodayClasses = view.findViewById(R.id.rvTodayClasses);
        rvTodayClasses.setLayoutManager(new LinearLayoutManager(getContext()));

        View cardFavorites = view.findViewById(R.id.cardFavorites); // Укажи ID карточки "Избранные курсы" из XML
        if (cardFavorites != null) {
            cardFavorites.setOnClickListener(v -> {
                Fragment catalogFragment = new StudentCatalogFragment();
                Bundle args = new Bundle();
                args.putBoolean("isFavoritesMode", true); // Включаем режим избранного
                catalogFragment.setArguments(args);

                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, catalogFragment)
                        .addToBackStack(null)
                        .commit();
            });
        }

        View btnSeeAllActiveCourses = view.findViewById(R.id.btnSeeAllActiveCourses);
        if (btnSeeAllActiveCourses != null) {
            btnSeeAllActiveCourses.setOnClickListener(v -> {
                // Переключаемся на фрагмент каталога
                if (getActivity() instanceof StudentHomeActivity) {
                    StudentHomeActivity activity = (StudentHomeActivity) getActivity();
                    activity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragmentContainer, new StudentCatalogFragment())
                            .addToBackStack(null)
                            .commit();

                    // Обновляем нижнюю панель навигации (подсвечиваем иконку каталога)
                    activity.selectNavItem(R.id.navCatalog);
                }
            });
        }

        View btnGrades = view.findViewById(R.id.btnGrades);
        if (btnGrades != null) {
            btnGrades.setOnClickListener(v -> {
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new StudentGradesFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }


    }

    private void loadUserData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        String fullName = prefs.getString("userName", "Студент");

        // "Привет, Алеся!" -> берем только имя
        String firstName = fullName.split(" ")[0];
        tvUserNameGreeting.setText("Привет, " + firstName + "!");

        // Инициалы
        String initials = "";
        String[] parts = fullName.split(" ");
        if (parts.length > 0 && !parts[0].isEmpty()) initials += parts[0].substring(0, 1);
        if (parts.length > 1 && !parts[1].isEmpty()) initials += parts[1].substring(0, 1);
        tvAvatarInitials.setText(initials.toUpperCase());
    }

    private void loadProgress() {
        api.getStudentProgress(userId).enqueue(new Callback<StudentProgressResponse>() {
            @Override
            public void onResponse(Call<StudentProgressResponse> call, Response<StudentProgressResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    StudentProgressResponse data = response.body();
                    tvOverallProgressPercentage.setText(data.getAvg() + "%");

                    // Находим TextView с текстом "Пройдено X из Y..."
                    // Так как у него нет ID в твоем макете, мы найдем его по позиции или лучше - давай добавим ему ID в коде.
                    // Если ты не хочешь менять XML, можно найти его так:
                    View parentLayout = (View) tvOverallProgressPercentage.getParent();
                    if (parentLayout instanceof android.view.ViewGroup) {
                        android.view.ViewGroup group = (android.view.ViewGroup) parentLayout;
                        for (int i = 0; i < group.getChildCount(); i++) {
                            View child = group.getChildAt(i);
                            if (child instanceof android.widget.LinearLayout) {
                                android.widget.LinearLayout innerGroup = (android.widget.LinearLayout) child;
                                for (int j = 0; j < innerGroup.getChildCount(); j++) {
                                    View innerChild = innerGroup.getChildAt(j);
                                    if (innerChild instanceof TextView && ((TextView) innerChild).getText().toString().contains("Пройдено")) {
                                        // Нашли! Подставляем реальный текст
                                        ((TextView) innerChild).setText("Пройдено " + data.getCompleted() + " из " + data.getTotal() + " курсов");
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    // Динамическая ширина прогресс-бара
                    if (vProgressFill != null) {
                        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) vProgressFill.getLayoutParams();
                        params.matchConstraintPercentWidth = data.getAvg() / 100f;
                        vProgressFill.setLayoutParams(params);
                    }
                }
            }
            @Override
            public void onFailure(Call<StudentProgressResponse> call, Throwable t) {}
        });
    }

    private void loadActiveCourses() {
        api.getStudentActiveCourses(userId).enqueue(new Callback<List<ActiveCourseResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveCourseResponse>> call, Response<List<ActiveCourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    com.example.edubelkurs.adapters.ActiveCoursesAdapter adapter =
                            new com.example.edubelkurs.adapters.ActiveCoursesAdapter(response.body(), course -> {

                                // Открываем детальную страницу курса
                                StudentCourseDetailedFragment fragment = new StudentCourseDetailedFragment();
                                Bundle args = new Bundle();

                                // Передаем данные выбранного курса
                                // Передаем данные выбранного курса
                                args.putString("courseId", course.getCourseId()); // ВНИМАНИЕ: тут getCourseId(), а не getId()
                                args.putString("title", course.getTitle());
                                args.putString("complexity", course.getComplexity());
                                args.putString("startDate", course.getStartDate());
                                args.putString("endDate", course.getEndDate());
                                args.putString("teacherName", course.getTeacherName() != null ? course.getTeacherName() : "Преподаватель");
                                args.putString("organizationName", course.getOrganizationName() != null ? course.getOrganizationName() : "Организация");
                                args.putInt("studentsCount", course.getStudentsCount());

                                fragment.setArguments(args);

                                requireActivity().getSupportFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainer, fragment)
                                        .addToBackStack(null)
                                        .commit();;

                                // В ActiveCourseResponse могут быть другие названия полей для преподавателя и организации.
                                // Если в модели они не предусмотрены, можно передать заглушки или обновить модель ActiveCourseResponse.
                                args.putString("teacherName", course.getTeacherName() != null ? course.getTeacherName() : "Преподаватель");
                                args.putString("organizationName", course.getOrganizationName() != null ? course.getOrganizationName() : "Организация");
                                args.putInt("studentsCount", course.getStudentsCount());

                                fragment.setArguments(args);

                                requireActivity().getSupportFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainer, fragment)
                                        .addToBackStack(null)
                                        .commit();

                            });

                    rvActiveCoursesHorizontal.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<ActiveCourseResponse>> call, Throwable t) {
                // Ошибка загрузки
            }
        });
    }

    private void loadTodaySchedules() {
        api.getStudentTodaySchedules(userId).enqueue(new Callback<List<StudentScheduleResponse>>() {
            @Override
            public void onResponse(Call<List<StudentScheduleResponse>> call, Response<List<StudentScheduleResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Создаем наш новый адаптер и передаем ему список занятий с бэкенда
                    com.example.edubelkurs.adapters.TodayScheduleAdapter adapter =
                            new com.example.edubelkurs.adapters.TodayScheduleAdapter(response.body());

                    // Привязываем к RecyclerView на главной странице
                    rvTodayClasses.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<StudentScheduleResponse>> call, Throwable t) {
                // Ошибка сети - можно оставить пустым или вывести Toast
            }
        });
    }



}