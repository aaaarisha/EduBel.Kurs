package com.example.edubelkurs;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edubelkurs.models.SubmitTestResponse;
import com.example.edubelkurs.models.TestFullResponse;
import com.example.edubelkurs.models.TestFullResponse.QuestionFullResponse;
import com.example.edubelkurs.models.TestFullResponse.OptionFullResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentTestActiveFragment extends Fragment {

    private String userId, courseId, testId;
    private TestFullResponse currentTest;
    private int currentQuestionIndex = 0;

    // Временные данные текущего вопроса
    private List<String> selectedOptionIds = new ArrayList<>();
    private String freeTextAnswer = "";

    // Корзина всех ответов студента (ID вопроса -> Список выбранных ID или текст)
    private HashMap<String, List<String>> userAnswers = new HashMap<>();

    private CountDownTimer timer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_test_active, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userId = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userId", "");

        if (getArguments() != null) {
            courseId = getArguments().getString("courseId");
            testId = getArguments().getString("testId");
        }

        // Кнопка закрытия (крестик) - выходит из теста
        view.findViewById(R.id.btnClose).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Кнопка назад
        view.findViewById(R.id.btnBack).setOnClickListener(v -> {
            if (currentTest != null && currentTest.getQuestions() != null) {
                saveCurrentAnswer(); // Сначала сохраняем то, что студент успел натыкать
            }
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--; // Идем назад
                showQuestion(currentQuestionIndex);
            } else {
                requireActivity().getSupportFragmentManager().popBackStack(); // Если это первый вопрос, выходим в курс
            }
        });

        // Кнопка "Следующий вопрос / Завершить"
        view.findViewById(R.id.btnNext).setOnClickListener(v -> handleNextClick());

        loadTest(view);
    }

    private void loadTest(View view) {
        if (userId.isEmpty() || courseId == null || testId == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getStudentTest(userId, courseId, testId).enqueue(new Callback<TestFullResponse>() {
            @Override
            public void onResponse(Call<TestFullResponse> call, Response<TestFullResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentTest = response.body();

                    // ПРОВЕРКА: ЕСЛИ ТЕСТ УЖЕ БЫЛ ПРОЙДЕН РАНЕЕ
                    if (currentTest.getPreviousScore() != null) {
                        // ЛОГИКА ПЕРЕСДАЧИ: Если прошлый балл больше или равен проходному — показываем результат
                        if (currentTest.getPreviousScore() >= currentTest.getPassingScore()) {

                            Fragment resultFragment = new StudentTestResultFragment();
                            Bundle args = new Bundle();
                            args.putString("testTitle", currentTest.getTitle());

                            int total = currentTest.getQuestions().size();
                            int correct = (int) Math.round((currentTest.getPreviousScore() / 100.0) * total);

                            args.putInt("correctCount", correct);
                            args.putInt("totalCount", total);

                            args.putString("testDataJson", new com.google.gson.Gson().toJson(currentTest));

                            resultFragment.setArguments(args);

                            // Мгновенно закрываем активный тест и переходим к результатам
                            requireActivity().getSupportFragmentManager().popBackStack();
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragmentContainer, resultFragment)
                                    .addToBackStack(null)
                                    .commit();

                            return; // Прерываем загрузку вопросов
                        }
                    }

                    // ЕСЛИ ТЕСТ НОВЫЙ ИЛИ ЭТО ПЕРЕСДАЧА - ЗАГРУЖАЕМ ВОПРОСЫ
                    TextView tvTestTitle = view.findViewById(R.id.tvTestTitle);
                    if (tvTestTitle != null) tvTestTitle.setText(currentTest.getTitle());

                    // ПРИМЕНЯЕМ НАСТРОЙКИ ПРЕПОДАВАТЕЛЯ
                    if (currentTest.isShuffleQuestions()) {
                        java.util.Collections.shuffle(currentTest.getQuestions());
                    }
                    if (currentTest.isShuffleOptions()) {
                        for (QuestionFullResponse q : currentTest.getQuestions()) {
                            if (q.getOptions() != null) java.util.Collections.shuffle(q.getOptions());
                        }
                    }
                    if (currentTest.getTimeLimitMinutes() != null && currentTest.getTimeLimitMinutes() > 0) {
                        startTimer(currentTest.getTimeLimitMinutes());
                    } else {
                        TextView tvTimer = view.findViewById(R.id.tvTimer);
                        if (tvTimer != null) tvTimer.setText("Без лимита");
                    }

                    showQuestion(0);
                }
            }

            @Override
            public void onFailure(Call<TestFullResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки теста", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startTimer(int minutes) {
        long millis = minutes * 60 * 1000L;
        TextView tvTimer = getView() != null ? getView().findViewById(R.id.tvTimer) : null;
        if (tvTimer == null) return;

        timer = new CountDownTimer(millis, 1000) {
            public void onTick(long millisUntilFinished) {
                long mins = millisUntilFinished / 60000;
                long secs = (millisUntilFinished % 60000) / 1000;
                tvTimer.setText(String.format("%02d:%02d", mins, secs));
            }
            public void onFinish() {
                Toast.makeText(getContext(), "Время вышло!", Toast.LENGTH_LONG).show();
                saveCurrentAnswer();
                calculateScoreAndFinish(); // Автоматически сдаем тест, если время вышло
            }
        }.start();
    }

    private void showQuestion(int index) {
        if (currentTest == null || currentTest.getQuestions() == null || currentTest.getQuestions().isEmpty()) return;

        QuestionFullResponse question = currentTest.getQuestions().get(index);

        selectedOptionIds.clear();
        freeTextAnswer = "";

        // Восстанавливаем ответ, если студент нажал "Назад"
        List<String> savedAnswer = userAnswers.get(question.getId());
        if (savedAnswer != null && !savedAnswer.isEmpty()) {
            if ("free_text".equals(question.getType())) freeTextAnswer = savedAnswer.get(0);
            else selectedOptionIds.addAll(savedAnswer);
        }

        TextView tvQuestionText = getView().findViewById(R.id.tvQuestionText);
        TextView tvQuestionCounter = getView().findViewById(R.id.tvQuestionCounter);
        tvQuestionText.setText(question.getQuestionText());
        tvQuestionCounter.setText("Вопрос " + (index + 1) + " из " + currentTest.getQuestions().size());
        TextView tvQuestionNumberTag = getView().findViewById(R.id.tvQuestionNumberTag);
        if (tvQuestionNumberTag != null) {
            tvQuestionNumberTag.setText("ВОПРОС " + (index + 1));
        }

        LinearLayout llOptionsContainer = getView().findViewById(R.id.llOptionsContainer);
        llOptionsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(getContext());

        String qType = question.getType();

        if ("free_text".equals(qType)) {
            View freeTextView = inflater.inflate(R.layout.item_test_answer_free_student, llOptionsContainer, false);
            EditText etAnswer = freeTextView.findViewById(R.id.etStudentAnswer);
            etAnswer.setText(freeTextAnswer);

            etAnswer.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) { freeTextAnswer = s.toString().trim(); }
            });
            llOptionsContainer.addView(freeTextView);

        } else {
            boolean isMultiple = "multiple_choice".equals(qType);
            for (OptionFullResponse option : question.getOptions()) {
                View optionView = inflater.inflate(R.layout.item_test_option, llOptionsContainer, false);
                TextView tvText = optionView.findViewById(R.id.tvOptionText);
                tvText.setText(option.getText());
                optionView.setTag(option.getId());

                optionView.setOnClickListener(v -> {
                    if (isMultiple) {
                        if (selectedOptionIds.contains(option.getId())) selectedOptionIds.remove(option.getId());
                        else selectedOptionIds.add(option.getId());
                    } else {
                        selectedOptionIds.clear();
                        selectedOptionIds.add(option.getId());
                    }
                    updateOptionsUI(llOptionsContainer, isMultiple);
                });
                llOptionsContainer.addView(optionView);
            }
            updateOptionsUI(llOptionsContainer, isMultiple);
        }

        MaterialButton btnNext = getView().findViewById(R.id.btnNext);
        btnNext.setText(index == currentTest.getQuestions().size() - 1 ? "Завершить тест" : "Следующий вопрос");
    }

    private void updateOptionsUI(LinearLayout container, boolean isMultiple) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View optionView = container.getChildAt(i);
            MaterialCardView cvCard = optionView.findViewById(R.id.cvOptionCard);
            ImageView ivIcon = optionView.findViewById(R.id.ivOptionRadio);

            String optionId = (String) optionView.getTag();
            if (selectedOptionIds.contains(optionId)) {
                cvCard.setCardBackgroundColor(Color.parseColor("#EEF5FF"));
                cvCard.setStrokeColor(Color.parseColor("#2563EB"));
                cvCard.setStrokeWidth(4);
                ivIcon.setImageResource(isMultiple ? R.drawable.ic_checkbox_checked : R.drawable.ic_radio_checked_example);
            } else {
                cvCard.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
                cvCard.setStrokeColor(Color.parseColor("#E2E8F0"));
                cvCard.setStrokeWidth(2);
                ivIcon.setImageResource(isMultiple ? R.drawable.ic_checkbox_unchecked : R.drawable.ic_radio_unchecked_example);
            }
        }
    }

    private void saveCurrentAnswer() {
        QuestionFullResponse q = currentTest.getQuestions().get(currentQuestionIndex);
        if ("free_text".equals(q.getType())) {
            if (!freeTextAnswer.isEmpty()) {
                List<String> ans = new ArrayList<>();
                ans.add(freeTextAnswer);
                userAnswers.put(q.getId(), ans);
            } else userAnswers.remove(q.getId());
        } else {
            if (!selectedOptionIds.isEmpty()) userAnswers.put(q.getId(), new ArrayList<>(selectedOptionIds));
            else userAnswers.remove(q.getId());
        }
    }

    private void handleNextClick() {
        saveCurrentAnswer(); // Всегда сохраняем ответ перед переходом

        // Требуем ответа (защита от пустых кликов)
        if (!userAnswers.containsKey(currentTest.getQuestions().get(currentQuestionIndex).getId())) {
            Toast.makeText(getContext(), "Пожалуйста, дайте ответ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentQuestionIndex < currentTest.getQuestions().size() - 1) {
            currentQuestionIndex++;
            showQuestion(currentQuestionIndex);
        } else {
            calculateScoreAndFinish(); // Если дошли до конца — считаем и отправляем
        }
    }

    private void calculateScoreAndFinish() {
        int correctAnswersCount = 0;

        // ПОДСЧЕТ БАЛЛОВ ПО ВСЕМ ВОПРОСАМ
        for (QuestionFullResponse q : currentTest.getQuestions()) {
            List<String> ans = userAnswers.get(q.getId());
            if (ans == null) continue;

            if ("free_text".equals(q.getType())) {
                if (q.getReferenceAnswer() != null && q.getReferenceAnswer().trim().equalsIgnoreCase(ans.get(0))) {
                    correctAnswersCount++;
                }
            } else {
                boolean allCorrect = true;
                int correctOptionsCount = 0;
                for (OptionFullResponse opt : q.getOptions()) {
                    if (opt.isCorrect()) correctOptionsCount++;
                    if (ans.contains(opt.getId()) && !opt.isCorrect()) allCorrect = false;
                    if (!ans.contains(opt.getId()) && opt.isCorrect()) allCorrect = false;
                }
                if (allCorrect && ans.size() == correctOptionsCount) correctAnswersCount++;
            }
        }

        Map<String, Integer> body = new HashMap<>();
        body.put("correctAnswersCount", correctAnswersCount);

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        int finalCorrectAnswersCount = correctAnswersCount;

        api.submitTest(userId, courseId, testId, body).enqueue(new Callback<SubmitTestResponse>() {
            @Override
            public void onResponse(Call<SubmitTestResponse> call, Response<SubmitTestResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SubmitTestResponse result = response.body();

                    if (result.isPassed() && result.isFinalExam()) {
                        // ТЕСТ СДАН + ЭТО ФИНАЛ = ПОКАЗЫВАЕМ СЕРТИФИКАТ
                        String currentDate = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(new java.util.Date());

                        // Достаем имя студента из локальной памяти
                        String userName = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).getString("userName", "Студент");

                        CertificatePassedFragment certFragment = CertificatePassedFragment.newInstance(
                                currentTest.getTitle(), // Название курса (берем название теста/курса)
                                userName,
                                result.getScore(),
                                result.getPassingScore(),
                                currentDate,
                                "ID-СЕРТИФИКАТА"
                        );

                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainer, certFragment)
                                .commit();
                    } else {
                        // ОБЫЧНЫЙ ТЕСТ ИЛИ НЕ СДАЛ = ПОКАЗЫВАЕМ ОБЫЧНЫЕ РЕЗУЛЬТАТЫ
                        Fragment resultFragment = new StudentTestResultFragment();
                        Bundle args = new Bundle();
                        args.putString("testTitle", currentTest.getTitle());
                        args.putInt("correctCount", finalCorrectAnswersCount);
                        args.putInt("totalCount", currentTest.getQuestions().size());
                        args.putString("testDataJson", new com.google.gson.Gson().toJson(currentTest));
                        resultFragment.setArguments(args);

                        requireActivity().getSupportFragmentManager().popBackStack();
                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainer, resultFragment)
                                .addToBackStack(null)
                                .commit();
                    }
                }
            }

            @Override
            public void onFailure(Call<SubmitTestResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel(); // Обязательно убиваем таймер, если студент вышел из теста
    }

    @Override
    public void onResume() {
        super.onResume();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }
}