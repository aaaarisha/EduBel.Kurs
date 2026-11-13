package com.example.edubelkurs;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link EditCoursContentTeacherFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class EditCoursContentTeacherFragment extends Fragment {

    private boolean isEditMode = false;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public EditCoursContentTeacherFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment EditCoursContentTeacherFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static EditCoursContentTeacherFragment newInstance(String param1, String param2) {
        EditCoursContentTeacherFragment fragment = new EditCoursContentTeacherFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_cours_content_teacher, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
         // Глобальная переменная в классе

        // ... внутри onViewCreated ...
        com.google.android.material.card.MaterialCardView switchEditMode = view.findViewById(R.id.switchEditMode);
        com.google.android.material.card.MaterialCardView switchThumbMode = view.findViewById(R.id.switchThumbMode);

        // Устанавливаем начальное состояние (выключено)
        setSwitchState(switchEditMode, switchThumbMode, isEditMode);

        switchEditMode.setOnClickListener(v -> {
            isEditMode = !isEditMode;
            setSwitchState(switchEditMode, switchThumbMode, isEditMode);

            // Позже здесь мы будем вызывать adapter.setEditMode(isEditMode)
            // чтобы показать/скрыть иконки перетаскивания (шеститочия) и карандаши
        });
    }

    private void setSwitchState(com.google.android.material.card.MaterialCardView track,
                                com.google.android.material.card.MaterialCardView thumb,
                                boolean isOn) {

        android.widget.FrameLayout.LayoutParams params = (android.widget.FrameLayout.LayoutParams) thumb.getLayoutParams();

        if (isOn) {
            // Включено: Синий фон, кружок справа
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#2563EB"));
            params.gravity = android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.END;
            params.setMarginStart(0);
            params.setMarginEnd(dipToPixels(3)); // 3dp отступ
        } else {
            // Выключено: Серый фон, кружок слева
            track.setCardBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"));
            params.gravity = android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START;
            params.setMarginStart(dipToPixels(3));
            params.setMarginEnd(0);
        }

        thumb.setLayoutParams(params);
        thumb.requestLayout();
    }

    private int dipToPixels(float dipValue) {
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        return (int) android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_DIP, dipValue, metrics);
    }


}