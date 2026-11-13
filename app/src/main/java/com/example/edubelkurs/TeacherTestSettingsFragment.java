package com.example.edubelkurs;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.edubelkurs.models.CourseHierarchyResponse;
import com.example.edubelkurs.models.PublishTestRequest;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherTestSettingsFragment extends Fragment {

    private String orgId, courseId, testId;

    // Состояние настроек
    private int timeLimit = 45;
    private int maxAttempts = 1;
    private boolean isShowCorrect = true;
    private boolean isShowScore = true;
    private boolean isShuffleQuestions = true;
    private boolean isShuffleOptions = false;
    private boolean isFinalExam = false;

    private TextView tvTimeLimitValue, tvAttemptsLimitValue;
    private Spinner spinnerModules;
    private List<com.example.edubelkurs.models.ModuleResponse> courseModules = new ArrayList<>();
    private String selectedModuleId = null;

    public static TeacherTestSettingsFragment newInstance(String courseId, String testId) {
        TeacherTestSettingsFragment fragment = new TeacherTestSettingsFragment();
        Bundle args = new Bundle();
        args.putString("courseId", courseId);
        args.putString("testId", testId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_test_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);
        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
            testId = getArguments().getString("testId"); // Получаем ID созданного теста
        }

        // Инициализация UI
        tvTimeLimitValue = view.findViewById(R.id.tvTimeLimitValue);
        tvAttemptsLimitValue = view.findViewById(R.id.tvAttemptsLimitValue);
        spinnerModules = view.findViewById(R.id.spinnerModules);

        loadModulesForSpinner();

        ImageView btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Настройка диалогов
        view.findViewById(R.id.btnTimeLimit).setOnClickListener(v -> showNumberDialog("Время на прохождение (мин)", timeLimit, val -> {
            timeLimit = val;
            tvTimeLimitValue.setText(val + " минут");
        }));

        view.findViewById(R.id.btnAttemptsLimit).setOnClickListener(v -> showNumberDialog("Количество попыток", maxAttempts, val -> {
            maxAttempts = val;
            tvAttemptsLimitValue.setText(val + " попытка");
        }));

        // Настройка тумблеров (согласно ID из твоего XML)
        setupSwitch(view.findViewById(R.id.switchSortPopular1), view.findViewById(R.id.switchThumb1), isShowCorrect, state -> isShowCorrect = state);
        setupSwitch(view.findViewById(R.id.switchSortPopular2), view.findViewById(R.id.switchThumb2), isShowScore, state -> isShowScore = state);
        setupSwitch(view.findViewById(R.id.switchSortPopular3), view.findViewById(R.id.switchThumb3), isShuffleQuestions, state -> isShuffleQuestions = state);
        setupSwitch(view.findViewById(R.id.switchSortPopular4), view.findViewById(R.id.switchThumb4), isShuffleOptions, state -> isShuffleOptions = state);
        setupSwitch(view.findViewById(R.id.switchFinalExamTrack), view.findViewById(R.id.switchFinalExamThumb), isFinalExam, state -> isFinalExam = state);

        // Публикация
        view.findViewById(R.id.btnPublishTest).setOnClickListener(v -> publishTest());
    }

    private void publishTest() {
        // 1. Проверяем, что тест реально создан и мы получили его ID
        if (testId == null || testId.isEmpty()) {
            Toast.makeText(getContext(), "Ошибка: ID теста не передан!", Toast.LENGTH_LONG).show();
            return;
        }

        int selectedPosition = spinnerModules.getSelectedItemPosition();
        if (selectedPosition != android.widget.AdapterView.INVALID_POSITION && !courseModules.isEmpty()) {
            selectedModuleId = courseModules.get(selectedPosition).getId();
        }

        if (selectedModuleId == null) {
            Toast.makeText(getContext(), "Выберите модуль для публикации", Toast.LENGTH_SHORT).show();
            return;
        }

        PublishTestRequest request = new PublishTestRequest(
                selectedModuleId, timeLimit, maxAttempts, isShowCorrect, isShowScore, isShuffleQuestions, isShuffleOptions, isFinalExam
        );

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.publishTest(orgId, courseId, testId, request).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                // Защита от краша: проверяем, что фрагмент еще жив, пока шел запрос
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Тест успешно опубликован!", Toast.LENGTH_SHORT).show();

                    // БЕЗОПАСНЫЙ ВОЗВРАТ:
                    // Цифра 0 означает, что мы сбрасываем всё ДО экрана контента курса.
                    // Сам экран контента при этом "проснется" (onViewCreated) и автоматически
                    // вызовет loadCourseHierarchy(), обновив список!
                    requireActivity().getSupportFragmentManager().popBackStack("TeacherCourseContentFragment", 0);
                } else {
                    Toast.makeText(getContext(), "Ошибка публикации: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // --- УТИЛИТЫ ДЛЯ UI ---

    private void showNumberDialog(String title, int currentValue, OnValueSelectedListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(title);
        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(currentValue));
        builder.setView(input);
        builder.setPositiveButton("OK", (dialog, which) -> {
            try { listener.onValueSelected(Integer.parseInt(input.getText().toString())); }
            catch (Exception ignored) {}
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void setupSwitch(MaterialCardView track, MaterialCardView thumb, boolean defaultState, OnSwitchChangeListener listener) {
        setSwitchUI(track, thumb, defaultState);
        track.setOnClickListener(v -> {
            boolean newState = !isSwitchOn(thumb);
            setSwitchUI(track, thumb, newState);
            listener.onChanged(newState);
        });
    }

    private boolean isSwitchOn(MaterialCardView thumb) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) thumb.getLayoutParams();
        return (params.gravity & Gravity.END) == Gravity.END;
    }

    private void setSwitchUI(MaterialCardView track, MaterialCardView thumb, boolean isOn) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) thumb.getLayoutParams();
        if (isOn) {
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#2563EB"));
            params.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
            params.setMarginStart(0);
            params.setMarginEnd(dipToPixels(3));
        } else {
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"));
            params.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
            params.setMarginStart(dipToPixels(3));
            params.setMarginEnd(0);
        }
        thumb.setLayoutParams(params);
        thumb.requestLayout();
    }

    private int dipToPixels(float dipValue) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dipValue, getResources().getDisplayMetrics());
    }

    private void loadModulesForSpinner() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getCourseHierarchy(orgId, courseId).enqueue(new Callback<CourseHierarchyResponse>() {
            @Override
            public void onResponse(Call<CourseHierarchyResponse> call, Response<CourseHierarchyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    courseModules = response.body().getModules();
                    if (courseModules != null && !courseModules.isEmpty()) {
                        List<String> moduleTitles = new ArrayList<>();
                        for (com.example.edubelkurs.models.ModuleResponse module : courseModules) {
                            moduleTitles.add(module.getTitle());
                        }
                        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, moduleTitles);
                        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerModules.setAdapter(spinnerAdapter);
                    }
                }
            }
            @Override
            public void onFailure(Call<CourseHierarchyResponse> call, Throwable t) {}
        });
    }

    interface OnValueSelectedListener { void onValueSelected(int val); }
    interface OnSwitchChangeListener { void onChanged(boolean state); }
}