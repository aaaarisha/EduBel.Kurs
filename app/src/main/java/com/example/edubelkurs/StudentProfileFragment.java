package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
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

import com.example.edubelkurs.adapters.CertificatesAdapter;
import com.example.edubelkurs.models.CertificateResponse;
import com.example.edubelkurs.models.StudentProgressResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentProfileFragment extends Fragment {

    private String userId;
    private EduBelApi api;
    private RecyclerView rvCertificates;

    // Поля статистики
    private TextView tvTotalCourses, tvAverageProgress, tvCertificatesCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        api = ApiClient.getClient().create(EduBelApi.class);

        rvCertificates = view.findViewById(R.id.rvCertificates);
        rvCertificates.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        // Инициализируем текстовые поля статистики
        tvTotalCourses = view.findViewById(R.id.tvTotalCourses);
        tvAverageProgress = view.findViewById(R.id.tvAverageProgress);
        tvCertificatesCount = view.findViewById(R.id.tvCertificatesCount);

        // Имя и инициалы
        String fullName = prefs.getString("userName", "Студент");
        // TODO: Подставь fullName в нужный TextView профиля

        view.findViewById(R.id.btnShowAllCertificates).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new AllCertificatesFragment())
                    .addToBackStack(null)
                    .commit();
        });

        loadProgress(); // Грузим курсы и успеваемость
        loadCertificates(); // Грузим сертификаты и их количество
    }

    private void loadProgress() {
        api.getStudentProgress(userId).enqueue(new Callback<StudentProgressResponse>() {
            @Override
            public void onResponse(Call<StudentProgressResponse> call, Response<StudentProgressResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (tvTotalCourses != null) {
                        tvTotalCourses.setText(String.valueOf(response.body().getTotal()));
                    }
                    if (tvAverageProgress != null) {
                        tvAverageProgress.setText(response.body().getAvg() + "%");
                    }
                } else {
                    // ЕСЛИ СЕРВЕР ВЕРНУЛ ОШИБКУ (например, 500 или 404)
                    android.util.Log.e("    ", "Ошибка ответа сервера: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<StudentProgressResponse> call, Throwable t) {
                // ЕСЛИ ЗАПРОС ВООБЩЕ НЕ ПРОШЕЛ (нет интернета или упал парсинг JSON)
                android.util.Log.e("ProfileStats", "Ошибка сети/парсинга: " + t.getMessage());
            }
        });
    }

    private void loadCertificates() {
        api.getStudentCertificates(userId).enqueue(new Callback<List<CertificateResponse>>() {
            @Override
            public void onResponse(Call<List<CertificateResponse>> call, Response<List<CertificateResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    String fullName = prefs.getString("userName", "Студент");

                    rvCertificates.setAdapter(new CertificatesAdapter(response.body(), fullName));

                    // Обновляем статистику (Количество сертификатов)
                    if (tvCertificatesCount != null) {
                        tvCertificatesCount.setText(String.valueOf(response.body().size()));
                    }
                }
            }
            @Override
            public void onFailure(Call<List<CertificateResponse>> call, Throwable t) {}
        });
    }



}