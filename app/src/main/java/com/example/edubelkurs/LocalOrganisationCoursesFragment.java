package com.example.edubelkurs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class LocalOrganisationCoursesFragment extends Fragment {

    public LocalOrganisationCoursesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_local_organisation_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view, @androidx.annotation.Nullable android.os.Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        android.view.View layoutCourses = view.findViewById(R.id.layoutCoursesContent);
        android.view.View layoutParticipants = view.findViewById(R.id.layoutParticipantsContent);
        com.google.android.material.card.MaterialCardView tabCourses = view.findViewById(R.id.tabCourses);
        com.google.android.material.card.MaterialCardView tabParticipants = view.findViewById(R.id.tabParticipants);

        // Переключение на Курсы
        tabCourses.setOnClickListener(v -> {
            layoutCourses.setVisibility(android.view.View.VISIBLE);
            layoutParticipants.setVisibility(android.view.View.GONE);
            tabCourses.setCardBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"));
            tabParticipants.setCardBackgroundColor(android.graphics.Color.TRANSPARENT);
        });

        // Переключение на Участников
        tabParticipants.setOnClickListener(v -> {
            layoutParticipants.setVisibility(android.view.View.VISIBLE);
            layoutCourses.setVisibility(android.view.View.GONE);
            tabParticipants.setCardBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"));
            tabCourses.setCardBackgroundColor(android.graphics.Color.TRANSPARENT);
        });

        // Кнопка (+) для перехода к созданию курса (без аргументов)
        view.findViewById(R.id.fabAddMember).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new CreateCourseFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void loadCourses(String orgId, String orgName, androidx.recyclerview.widget.RecyclerView rvCoursesList) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        api.getOrganizationCourses(orgId).enqueue(new retrofit2.Callback<java.util.List<com.example.edubelkurs.models.CourseResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.example.edubelkurs.models.CourseResponse>> call, retrofit2.Response<java.util.List<com.example.edubelkurs.models.CourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.edubelkurs.adapters.LocalCoursesAdapter adapter =
                            new com.example.edubelkurs.adapters.LocalCoursesAdapter(response.body(), orgName, course -> {
                                // КЛИК ПО КНОПКЕ "РЕДАКТИРОВАТЬ"
                                CreateCourseFragment fragment = new CreateCourseFragment();
                                Bundle args = new Bundle();
                                args.putString("courseId", course.getId());
                                args.putString("courseTitle", course.getTitle());
                                args.putString("courseComplexity", course.getCategoryName());
                                args.putString("courseStartDate", course.getStartDate());
                                args.putString("courseEndDate", course.getEndDate());
                                args.putString("courseTeacherName", course.getTeacherName());
                                fragment.setArguments(args);

                                requireActivity().getSupportFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainer, fragment)
                                        .addToBackStack(null)
                                        .commit();
                            });
                    rvCoursesList.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.example.edubelkurs.models.CourseResponse>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка загрузки курсов", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String orgId = prefs.getString("orgId", null);
        String orgName = prefs.getString("orgName", null);

        // Обновляем список каждый раз, когда экран снова становится виден
        if (orgId != null && getView() != null) {
            androidx.recyclerview.widget.RecyclerView rvCoursesList = getView().findViewById(R.id.rvCoursesList);
            if (rvCoursesList != null) {
                loadCourses(orgId, orgName, rvCoursesList);
            }
        }
    }
}