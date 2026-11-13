package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;

public class QuestionTypeFragment extends BottomSheetDialogFragment {

    private OnQuestionTypeSelectedListener listener;

    public interface OnQuestionTypeSelectedListener {
        void onTypeSelected(String type); // Возвращает тип: "single_choice", "multiple_choice", "free_text"
    }

    public void setOnQuestionTypeSelectedListener(OnQuestionTypeSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_question_type, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Находим карточки по порядку их расположения (после ползунка, заголовка и подзаголовка)
        MaterialCardView cardSingleChoice = (MaterialCardView) ((ViewGroup) view).getChildAt(3);
        MaterialCardView cardMultipleChoice = (MaterialCardView) ((ViewGroup) view).getChildAt(4);
        MaterialCardView cardFreeText = (MaterialCardView) ((ViewGroup) view).getChildAt(5);

        if (cardSingleChoice != null) {
            cardSingleChoice.setOnClickListener(v -> {
                if (listener != null) listener.onTypeSelected("single_choice");
                dismiss();
            });
        }

        if (cardMultipleChoice != null) {
            cardMultipleChoice.setOnClickListener(v -> {
                if (listener != null) listener.onTypeSelected("multiple_choice");
                dismiss();
            });
        }

        if (cardFreeText != null) {
            cardFreeText.setOnClickListener(v -> {
                if (listener != null) listener.onTypeSelected("free_text");
                dismiss();
            });
        }
    }
}