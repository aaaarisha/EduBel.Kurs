package com.example.edubelkurs.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.LocalQuestionModel;
import java.util.List;

public class TestQuestionsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SINGLE = 0;
    private static final int TYPE_MULTIPLE = 1;
    private static final int TYPE_FREE = 2;

    private List<LocalQuestionModel> questions;

    public TestQuestionsAdapter(List<LocalQuestionModel> questions) {
        this.questions = questions;
    }

    @Override
    public int getItemViewType(int position) {
        String type = questions.get(position).getType();
        if ("single_choice".equals(type)) return TYPE_SINGLE;
        if ("multiple_choice".equals(type)) return TYPE_MULTIPLE;
        return TYPE_FREE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_SINGLE) {
            return new OptionsQuestionHolder(inflater.inflate(R.layout.item_test_question_single, parent, false), false);
        } else if (viewType == TYPE_MULTIPLE) {
            return new OptionsQuestionHolder(inflater.inflate(R.layout.item_test_question_multiple, parent, false), true);
        } else {
            return new FreeTextHolder(inflater.inflate(R.layout.item_test_question_free, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        LocalQuestionModel question = questions.get(position);

        if (holder instanceof OptionsQuestionHolder) {
            ((OptionsQuestionHolder) holder).bind(question);
        } else if (holder instanceof FreeTextHolder) {
            ((FreeTextHolder) holder).bind(question);
        }
    }

    @Override
    public int getItemCount() {
        return questions != null ? questions.size() : 0;
    }

    // =========================================================================================
    // HOLDER ДЛЯ ВОПРОСОВ С ВАРИАНТАМИ ОТВЕТОВ (Radio и Checkbox)
    // =========================================================================================
    static class OptionsQuestionHolder extends RecyclerView.ViewHolder {
        EditText etQuestionText;
        LinearLayout optionsContainer;
        TextView btnAddOption;
        boolean isMultipleChoice;
        TextView tvQuestionNumber;

        public OptionsQuestionHolder(@NonNull View itemView, boolean isMultipleChoice) {
            super(itemView);
            this.isMultipleChoice = isMultipleChoice;
            // Убедись, что ID совпадают с твоим XML
            etQuestionText = itemView.findViewById(R.id.etQuestionText);
            optionsContainer = itemView.findViewById(R.id.optionsContainer);
            btnAddOption = itemView.findViewById(R.id.btnAddOption);

            // Если у тебя есть заголовок типа "ВОПРОС 1", можно его тоже найти
            // tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
        }

        public void bind(LocalQuestionModel question) {
            // 1. Привязываем текст вопроса
            etQuestionText.setText(question.getText());
            setupTextWatcher(etQuestionText, text -> question.setText(text));

            // 2. Отрисовываем варианты ответов
            optionsContainer.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(itemView.getContext());
            for (LocalQuestionModel.LocalOptionModel option : question.getOptions()) {
                addOptionView(inflater, question, option);
            }

            // 3. Кнопка "Добавить вариант"
            btnAddOption.setOnClickListener(v -> {
                LocalQuestionModel.LocalOptionModel newOption = new LocalQuestionModel.LocalOptionModel();
                question.getOptions().add(newOption);
                addOptionView(inflater, question, newOption); // Добавляем вьюшку без перерисовки всего списка!
            });
        }

        private void addOptionView(LayoutInflater inflater, LocalQuestionModel question, LocalQuestionModel.LocalOptionModel option) {
            int layoutId = isMultipleChoice ? R.layout.item_test_option_multiple : R.layout.item_test_option_single;
            View optionView = inflater.inflate(layoutId, optionsContainer, false);

            ImageView ivCheck = optionView.findViewById(R.id.ivCheck);
            EditText etOptionText = optionView.findViewById(R.id.etOptionText);
            ImageView ivDelete = optionView.findViewById(R.id.ivDelete);

            // Начальное состояние
            etOptionText.setText(option.text);
            updateIcon(ivCheck, option.isCorrect);

            // Сохранение текста
            setupTextWatcher(etOptionText, text -> option.text = text);

            // Переключение галочки / точки
            ivCheck.setOnClickListener(v -> {
                if (isMultipleChoice) {
                    option.isCorrect = !option.isCorrect;
                    updateIcon(ivCheck, option.isCorrect);
                } else {
                    // Для радио-кнопок: сбрасываем все, выбираем текущую
                    for (LocalQuestionModel.LocalOptionModel opt : question.getOptions()) {
                        opt.isCorrect = false;
                    }
                    option.isCorrect = true;
                    // Визуально обновляем все иконки в этом контейнере
                    for (int i = 0; i < optionsContainer.getChildCount(); i++) {
                        View child = optionsContainer.getChildAt(i);
                        updateIcon(child.findViewById(R.id.ivCheck), question.getOptions().get(i).isCorrect);
                    }
                }
            });

            // Удаление варианта
            ivDelete.setOnClickListener(v -> {
                if (question.getOptions().size() <= 2) {
                    // Минимум 2 варианта ответа (опциональная защита)
                    return;
                }
                question.getOptions().remove(option);
                optionsContainer.removeView(optionView);
            });

            optionsContainer.addView(optionView);
        }

        private void updateIcon(ImageView iv, boolean isCorrect) {
            if (isMultipleChoice) {
                iv.setImageResource(isCorrect ? R.drawable.ic_checkbox_checked : R.drawable.ic_checkbox_unchecked); // ЗАМЕНИ НА СВОИ ИКОНКИ
            } else {
                iv.setImageResource(isCorrect ? R.drawable.ic_radio_checked_example : R.drawable.ic_radio_unchecked_example); // ЗАМЕНИ НА СВОИ ИКОНКИ
            }
        }
    }

    // =========================================================================================
    // HOLDER ДЛЯ СВОБОДНОГО ОТВЕТА
    // =========================================================================================
    static class FreeTextHolder extends RecyclerView.ViewHolder {
        EditText etQuestionText, etReferenceAnswer;

        public FreeTextHolder(@NonNull View itemView) {
            super(itemView);
            etQuestionText = itemView.findViewById(R.id.etQuestionText);
            etReferenceAnswer = itemView.findViewById(R.id.etReferenceAnswer); // Твой ID из XML
        }

        public void bind(LocalQuestionModel question) {
            etQuestionText.setText(question.getText());
            if (etReferenceAnswer != null) {
                etReferenceAnswer.setText(question.getReferenceAnswer());
                setupTextWatcher(etReferenceAnswer, text -> question.setReferenceAnswer(text));
            }
            setupTextWatcher(etQuestionText, text -> question.setText(text));
        }
    }

    // Утилита для безопасного слушателя текста
    private static void setupTextWatcher(EditText editText, OnTextChangedListener listener) {
        // Удаляем старые слушатели, если вьюшка переиспользуется
        if (editText.getTag() instanceof TextWatcher) {
            editText.removeTextChangedListener((TextWatcher) editText.getTag());
        }
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                listener.onTextChanged(s.toString());
            }
        };
        editText.addTextChangedListener(watcher);
        editText.setTag(watcher);
    }

    interface OnTextChangedListener {
        void onTextChanged(String text);
    }
}