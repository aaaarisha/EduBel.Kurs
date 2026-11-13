package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edubelkurs.models.TestFullResponse;
import com.example.edubelkurs.models.TestFullResponse.QuestionFullResponse;
import com.example.edubelkurs.models.TestFullResponse.OptionFullResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.HashMap;
import java.util.List;

public class StudentTestResultFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_test_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnClose).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        view.findViewById(R.id.btnReturn).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        if (getArguments() != null) {
            int correct = getArguments().getInt("correctCount", 0);
            int total = getArguments().getInt("totalCount", 1);

            // РАСПАКОВЫВАЕМ ИЗ ТЕКСТА ОБРАТНО В ОБЪЕКТЫ
            com.google.gson.Gson gson = new com.google.gson.Gson();
            String testDataJson = getArguments().getString("testDataJson");
            String userAnswersJson = getArguments().getString("userAnswersJson");

            TestFullResponse testData = null;
            HashMap<String, List<String>> userAnswers = null;

            if (testDataJson != null) {
                testData = gson.fromJson(testDataJson, TestFullResponse.class);
            }
            if (userAnswersJson != null) {
                java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<HashMap<String, List<String>>>(){}.getType();
                userAnswers = gson.fromJson(userAnswersJson, type);
            }

            if (testData != null) {
                TextView tvTestTitle = view.findViewById(R.id.tvTestTitle);
                if (tvTestTitle != null) tvTestTitle.setText(testData.getTitle());

                // Заполняем счет
                TextView tvScore = view.findViewById(R.id.tvScore);
                if (tvScore != null) {
                    int percent = (int) (((float) correct / total) * 100);
                    tvScore.setText(percent + " из 100");
                }

                TextView tvErrors = view.findViewById(R.id.tvErrors);
                if (tvErrors != null) {
                    int errors = total - correct;
                    tvErrors.setText(errors == 1 ? "1 ошибка" : errors + " ошибки");
                }

                // РЕНДЕР РАЗБОРА ОТВЕТОВ (ЕСЛИ РАЗРЕШЕНО)
                if (testData.isShowCorrectAnswers() && userAnswers != null) {
                    view.findViewById(R.id.tvAnswersTitle).setVisibility(View.VISIBLE);
                    LinearLayout llContainer = view.findViewById(R.id.llAnswersContainer);
                    LayoutInflater inflater = LayoutInflater.from(getContext());

                    int qIndex = 1;
                    for (QuestionFullResponse question : testData.getQuestions()) {
                        List<String> stuAns = userAnswers.get(question.getId());

                        // Создаем карточку вопроса
                        MaterialCardView qCard = new MaterialCardView(getContext());
                        qCard.setCardBackgroundColor(Color.WHITE);
                        qCard.setRadius(dpToPx(16));
                        qCard.setStrokeColor(Color.parseColor("#E2E8F0"));
                        qCard.setStrokeWidth(dpToPx(1));
                        qCard.setCardElevation(0);

                        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        cardParams.setMargins(0, 0, 0, dpToPx(16));
                        qCard.setLayoutParams(cardParams);

                        LinearLayout qLayout = new LinearLayout(getContext());
                        qLayout.setOrientation(LinearLayout.VERTICAL);
                        qLayout.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));

                        // Заголовок вопроса (ВОПРОС 1)
                        TextView tvTag = new TextView(getContext());
                        tvTag.setText("ВОПРОС " + qIndex++);
                        tvTag.setTextColor(Color.parseColor("#2563EB"));
                        tvTag.setTextSize(11);
                        tvTag.setTypeface(null, android.graphics.Typeface.BOLD);
                        qLayout.addView(tvTag);

                        // Текст вопроса
                        TextView tvText = new TextView(getContext());
                        tvText.setText(question.getQuestionText());
                        tvText.setTextColor(Color.parseColor("#0F172A"));
                        tvText.setTextSize(14);
                        tvText.setTypeface(null, android.graphics.Typeface.BOLD);
                        tvText.setPadding(0, dpToPx(12), 0, dpToPx(16));
                        qLayout.addView(tvText);

                        // Рендерим варианты
                        if ("free_text".equals(question.getType())) {
                            String stuText = (stuAns != null && !stuAns.isEmpty()) ? stuAns.get(0) : "";
                            boolean isRight = question.getReferenceAnswer() != null && question.getReferenceAnswer().trim().equalsIgnoreCase(stuText);
                            qLayout.addView(createOptionView(inflater, qLayout, stuText, isRight, isRight));
                            if (!isRight) {
                                // Показываем правильный, если ответил неверно
                                qLayout.addView(createOptionView(inflater, qLayout, "Правильно: " + question.getReferenceAnswer(), true, false));
                            }
                        } else {
                            for (OptionFullResponse opt : question.getOptions()) {
                                boolean isSelected = stuAns != null && stuAns.contains(opt.getId());
                                // Показываем вариант, только если студент его выбрал ИЛИ он правильный
                                if (isSelected || opt.isCorrect()) {
                                    qLayout.addView(createOptionView(inflater, qLayout, opt.getText(), opt.isCorrect(), isSelected));
                                }
                            }
                        }

                        qCard.addView(qLayout);
                        llContainer.addView(qCard);
                    }
                }
            }
        }
    }

    private View createOptionView(LayoutInflater inflater, ViewGroup parent, String text, boolean isCorrect, boolean isSelected) {
        View view = inflater.inflate(R.layout.item_result_option, parent, false);
        MaterialCardView cv = view.findViewById(R.id.cvResultOption);
        ImageView ivIcon = view.findViewById(R.id.ivResultIcon);
        TextView tvText = view.findViewById(R.id.tvResultText);

        tvText.setText(text);

        if (isCorrect) {
            // Зеленая карточка
            cv.setCardBackgroundColor(Color.parseColor("#F0FDF4"));
            cv.setStrokeColor(Color.parseColor("#BBF7D0"));
            ivIcon.setImageResource(R.drawable.correct); // Замени на свою иконку галочки
            ivIcon.setColorFilter(Color.parseColor("#22C55E"));
        } else if (isSelected) {
            // Красная карточка (выбрал неверно)
            cv.setCardBackgroundColor(Color.parseColor("#FEF2F2"));
            cv.setStrokeColor(Color.parseColor("#FECACA"));
            ivIcon.setImageResource(R.drawable.not_correct); // Замени на свою иконку крестика
            ivIcon.setColorFilter(Color.parseColor("#EF4444"));
        }
        return view;
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Прячем нижнюю панель навигации, когда открыты результаты
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Возвращаем панель, когда уходим с экрана (например, жмем "Вернуться к курсу")
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }

}