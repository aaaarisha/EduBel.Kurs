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

import com.example.edubelkurs.adapters.StudentGradesAdapter;
import com.example.edubelkurs.models.TestResultResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentGradesFragment extends Fragment {

    private RecyclerView rvTestHistory;
    private TextView tvGradesSubtitle, tvGradesAverageScore;
    private String userId;
    private EduBelApi api;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_grades, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userId", "");
        api = ApiClient.getClient().create(EduBelApi.class);

        rvTestHistory = view.findViewById(R.id.rvTestHistory);
        rvTestHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        tvGradesSubtitle = view.findViewById(R.id.tvGradesSubtitle);
        tvGradesAverageScore = view.findViewById(R.id.tvGradesAverageScore);

        view.findViewById(R.id.btnBack).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        if (!userId.isEmpty()) {
            loadGrades();
        }
    }

    private void loadGrades() {
        api.getStudentGrades(userId).enqueue(new Callback<List<TestResultResponse>>() {
            @Override
            public void onResponse(Call<List<TestResultResponse>> call, Response<List<TestResultResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<TestResultResponse> gradesList = response.body();
                    rvTestHistory.setAdapter(new StudentGradesAdapter(gradesList));

                    // Высчитываем статистику на лету
                    int totalTests = gradesList.size();
                    if (totalTests > 0) {
                        int sumScores = 0;
                        for (TestResultResponse grade : gradesList) {
                            sumScores += grade.getScore();
                        }
                        int avgScore = sumScores / totalTests;

                        tvGradesSubtitle.setText("Пройдено " + totalTests + " тестов");
                        tvGradesAverageScore.setText(avgScore + "%");
                    } else {
                        tvGradesSubtitle.setText("Нет пройденных тестов");
                        tvGradesAverageScore.setText("0%");
                    }
                }
            }
            @Override
            public void onFailure(Call<List<TestResultResponse>> call, Throwable t) {}
        });
    }
}