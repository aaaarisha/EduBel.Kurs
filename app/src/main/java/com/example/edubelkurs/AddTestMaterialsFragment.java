package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddTestMaterialsFragment extends BottomSheetDialogFragment {

    private OnContentSelectListener listener;

    // Интерфейс для передачи кликов обратно в TeacherCourseContentFragment
    public interface OnContentSelectListener {
        void onAddModule();
        void onAddSection();
        void onAddTest();
    }

    // Метод для установки слушателя извне
    public void setOnContentSelectListener(OnContentSelectListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_test_materials, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Находим карточки по порядку их расположения в твоем XML
        com.google.android.material.card.MaterialCardView btnNewModule = (com.google.android.material.card.MaterialCardView) ((android.widget.LinearLayout) view).getChildAt(2);
        com.google.android.material.card.MaterialCardView btnNewSection = (com.google.android.material.card.MaterialCardView) ((android.widget.LinearLayout) view).getChildAt(3);
        com.google.android.material.card.MaterialCardView btnNewTest = (com.google.android.material.card.MaterialCardView) ((android.widget.LinearLayout) view).getChildAt(4);

        if (btnNewModule != null) {
            btnNewModule.setOnClickListener(v -> {
                if (listener != null) listener.onAddModule();
                dismiss();
            });
        }

        if (btnNewSection != null) {
            btnNewSection.setOnClickListener(v -> {
                if (listener != null) listener.onAddSection();
                dismiss();
            });
        }

        if (btnNewTest != null) {
            btnNewTest.setOnClickListener(v -> {
                if (listener != null) listener.onAddTest();
                dismiss();
            });
        }
    }
}