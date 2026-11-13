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

import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

public class StudentLectureFragment extends Fragment {

    private String userId, courseId, sectionId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_lecture, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userId", "");

        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
            sectionId = getArguments().getString("sectionId");

            int moduleIndex = getArguments().getInt("moduleIndex", 1);
            int sectionIndex = getArguments().getInt("sectionIndex", 1);

            TextView tvLectureTitle = view.findViewById(R.id.tvLectureTitle);
            if (tvLectureTitle != null) tvLectureTitle.setText(getArguments().getString("title"));

            TextView tvBreadcrumbs = view.findViewById(R.id.tvBreadcrumbs);
            if (tvBreadcrumbs != null) {
                tvBreadcrumbs.setText("МОДУЛЬ " + moduleIndex + " • РАЗДЕЛ " + sectionIndex);
            }
        }

        view.findViewById(R.id.btnBack).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        view.findViewById(R.id.btnNextSection).setOnClickListener(v -> completeAndGoNext());

        loadLectureContent(view); // Запускаем загрузку текста с сервера
    }

    private void loadLectureContent(View view) {
        if (userId.isEmpty() || courseId == null || sectionId == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getSectionMaterial(userId, courseId, sectionId).enqueue(new retrofit2.Callback<com.example.edubelkurs.models.SectionMaterialResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.edubelkurs.models.SectionMaterialResponse> call, retrofit2.Response<com.example.edubelkurs.models.SectionMaterialResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TextView tvContent = view.findViewById(R.id.tvLectureContentText);
                    String text = response.body().getContentText();

                    if (tvContent != null && text != null && !text.isEmpty()) {
                        tvContent.setText(text);
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.edubelkurs.models.SectionMaterialResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Не удалось загрузить конспект", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void completeAndGoNext() {
        if (userId.isEmpty() || courseId == null || sectionId == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.completeSection(userId, courseId, sectionId).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Раздел пройден!", Toast.LENGTH_SHORT).show();
                    requireActivity().getSupportFragmentManager().popBackStack();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Прячем нижнюю навигацию
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Возвращаем нижнюю навигацию
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }
}