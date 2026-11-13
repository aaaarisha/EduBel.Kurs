package com.example.edubelkurs;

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

import com.example.edubelkurs.models.LocalQuestionModel;
import com.google.android.material.card.MaterialCardView;
import com.example.edubelkurs.adapters.TestQuestionsAdapter;

import java.util.ArrayList;
import java.util.List;

public class TeacherNewTestFragment extends Fragment {

    private String courseId;
    private String testId;
    private String orgId;

    private RecyclerView rvQuestions;
    private TestQuestionsAdapter adapter;
    private List<LocalQuestionModel> questionsList = new ArrayList<>();

    // ИСПРАВЛЕННЫЙ МЕТОД: передаем testId как параметр
    public static TeacherNewTestFragment newInstance(String courseId, String testId) {
        TeacherNewTestFragment fragment = new TeacherNewTestFragment();
        Bundle args = new Bundle();
        args.putString("courseId", courseId);
        args.putString("testId", testId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teacher_new_test, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
            testId = getArguments().getString("testId");
        }

        orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);

        View btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        }

        MaterialCardView btnAddQuestion = view.findViewById(R.id.btnAddQuestion);
        if (btnAddQuestion != null) {
            btnAddQuestion.setOnClickListener(v -> {
                QuestionTypeFragment bottomSheet = new QuestionTypeFragment();
                bottomSheet.setOnQuestionTypeSelectedListener(type -> {
                    questionsList.add(new LocalQuestionModel(type));
                    adapter.notifyItemInserted(questionsList.size() - 1);
                    rvQuestions.scrollToPosition(questionsList.size() - 1);
                });
                bottomSheet.show(getChildFragmentManager(), "QuestionTypeBottomSheet");
            });
        }

        rvQuestions = view.findViewById(R.id.rvQuestions);
        rvQuestions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TestQuestionsAdapter(questionsList);
        rvQuestions.setAdapter(adapter);

        // Если это режим редактирования, вытягиваем старые вопросы с сервера
        if (testId != null && !testId.isEmpty()) {
            loadTestFromServer(view);
        }

        // Кнопка Сохранить
        TextView btnSave = view.findViewById(R.id.btnSave);
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                android.widget.EditText etTestTitle = view.findViewById(R.id.etTestTitle);
                android.widget.EditText etPassingScore = view.findViewById(R.id.etPassingScore);

                String testTitle = etTestTitle.getText().toString().trim();
                String scoreStr = etPassingScore.getText().toString().trim();

                // Фикс бага с 10065: убираем текстовую часть, если она есть
                scoreStr = scoreStr.replace("Проходной балл (из 100):", "").trim();
                int score = 50;

                try {
                    String numberOnly = scoreStr.replaceAll("[^0-9]", "");
                    if (!numberOnly.isEmpty()) score = Integer.parseInt(numberOnly);
                    if (score > 100) score = 100; // Ограничиваем потолок
                } catch (Exception e) {
                    score = 50;
                }

                if (testTitle.isEmpty()) {
                    Toast.makeText(getContext(), "Введите название теста", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (questionsList.isEmpty()) {
                    Toast.makeText(getContext(), "Добавьте хотя бы один вопрос", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Собираем данные в DTO
                List<com.example.edubelkurs.models.CreateTestRequest.CreateQuestionRequest> dtoQuestions = new java.util.ArrayList<>();
                for (int i = 0; i < questionsList.size(); i++) {
                    LocalQuestionModel localQ = questionsList.get(i);

                    if (localQ.getText().isEmpty()) {
                        Toast.makeText(getContext(), "Вопрос " + (i+1) + " не заполнен", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<com.example.edubelkurs.models.CreateTestRequest.CreateOptionRequest> dtoOptions = new java.util.ArrayList<>();
                    if (!"free_text".equals(localQ.getType())) {
                        for (int j = 0; j < localQ.getOptions().size(); j++) {
                            LocalQuestionModel.LocalOptionModel localOpt = localQ.getOptions().get(j);
                            if (localOpt.text.isEmpty()) {
                                Toast.makeText(getContext(), "Заполните все варианты ответа в вопросе " + (i+1), Toast.LENGTH_SHORT).show();
                                return;
                            }
                            dtoOptions.add(new com.example.edubelkurs.models.CreateTestRequest.CreateOptionRequest(localOpt.text, localOpt.isCorrect, j));
                        }
                    }

                    dtoQuestions.add(new com.example.edubelkurs.models.CreateTestRequest.CreateQuestionRequest(
                            localQ.getType(), localQ.getText(), localQ.getReferenceAnswer(), i, dtoOptions
                    ));
                }

                com.example.edubelkurs.models.CreateTestRequest request = new com.example.edubelkurs.models.CreateTestRequest(testTitle, score, dtoQuestions);
                com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

                // ОПРЕДЕЛЯЕМ КАКОЙ ЗАПРОС СДЕЛАТЬ
                retrofit2.Call<java.util.Map<String, String>> call;
                if (testId == null || testId.isEmpty()) {
                    call = api.createTest(orgId, courseId, request); // Создание
                } else {
                    call = api.updateTest(orgId, courseId, testId, request); // Обновление
                }

                call.enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
                    @Override
                    public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String targetTestId = response.body().get("testId");
                            Toast.makeText(getContext(), "Вопросы сохранены!", Toast.LENGTH_SHORT).show();

                            // Переход в настройки теста с передачей ID созданного/обновленного теста
                            TeacherTestSettingsFragment fragment = TeacherTestSettingsFragment.newInstance(courseId, targetTestId);
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, fragment)
                                    .addToBackStack(null)
                                    .commit();
                        } else {
                            Toast.makeText(getContext(), "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
    }

    private void loadTestFromServer(View view) {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);
        api.getTest(orgId, courseId, testId).enqueue(new retrofit2.Callback<com.example.edubelkurs.models.TestFullResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.edubelkurs.models.TestFullResponse> call, retrofit2.Response<com.example.edubelkurs.models.TestFullResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.edubelkurs.models.TestFullResponse test = response.body();

                    ((android.widget.EditText) view.findViewById(R.id.etTestTitle)).setText(test.getTitle());
                    // Записываем только само число. Текст "Проходной балл (из 100):" останется виден в виде hint (подсказки) из XML
                    ((android.widget.EditText) view.findViewById(R.id.etPassingScore)).setText(String.valueOf(test.getPassingScore()));

                    questionsList.clear();
                    for (com.example.edubelkurs.models.TestFullResponse.QuestionFullResponse q : test.getQuestions()) {
                        LocalQuestionModel localQ = new LocalQuestionModel(q.getType());
                        localQ.setText(q.getQuestionText());
                        localQ.setReferenceAnswer(q.getReferenceAnswer() != null ? q.getReferenceAnswer() : "");

                        localQ.getOptions().clear();
                        if (q.getOptions() != null) {
                            for (com.example.edubelkurs.models.TestFullResponse.OptionFullResponse opt : q.getOptions()) {
                                LocalQuestionModel.LocalOptionModel localOpt = new LocalQuestionModel.LocalOptionModel();
                                localOpt.text = opt.getText();
                                localOpt.isCorrect = opt.isCorrect();
                                localQ.getOptions().add(localOpt);
                            }
                        }
                        questionsList.add(localQ);
                    }
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.edubelkurs.models.TestFullResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки теста", Toast.LENGTH_SHORT).show();
            }
        });
    }
}