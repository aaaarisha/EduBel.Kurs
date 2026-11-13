package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CertificatePassedFragment extends Fragment {

    public static CertificatePassedFragment newInstance(String courseName, String studentName, int score, int passingScore, String date, String certId) {
        CertificatePassedFragment fragment = new CertificatePassedFragment();
        Bundle args = new Bundle();
        args.putString("courseName", courseName);
        args.putString("studentName", studentName);
        args.putInt("score", score);
        args.putInt("passingScore", passingScore);
        args.putString("date", date);
        args.putString("certId", certId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_certificate_passed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            // Имя курса и студента
            TextView tvCourseName = view.findViewById(R.id.tvCertCourseName);
            if (tvCourseName != null) tvCourseName.setText(getArguments().getString("courseName"));

            TextView tvStudent = view.findViewById(R.id.tvStudentName);
            if (tvStudent != null) tvStudent.setText(getArguments().getString("studentName"));

            // 1. Оживляем баллы (теперь это раскомментировано)
            TextView tvScoreSubtitle = view.findViewById(R.id.tvScoreSubtitle);
            if (tvScoreSubtitle != null) {
                int score = getArguments().getInt("score");
                int passingScore = getArguments().getInt("passingScore");

                if (passingScore > 0) {
                    // Открыли сразу после теста
                    tvScoreSubtitle.setText("Итоговый балл " + score + " / 100 · проходной " + passingScore);
                } else {
                    // Открыли из профиля (проходной балл скрываем)
                    tvScoreSubtitle.setText("Итоговый балл " + score + " / 100");
                }
            }

            // 2. Оживляем ID сертификата (теперь это раскомментировано)
            TextView tvCertIdVal = view.findViewById(R.id.tvCertIdVal);
            if (tvCertIdVal != null) {
                tvCertIdVal.setText(getArguments().getString("certId"));
            }

            // 3. Оживляем дату (теперь это раскомментировано)
            TextView tvCertDateVal = view.findViewById(R.id.tvCertDateVal);
            if (tvCertDateVal != null) {
                tvCertDateVal.setText(getArguments().getString("date"));
            }
        }

        // Кнопка "Назад" в верхнем углу
        View btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        }

        // Кнопка "Вернуться к обучению" в самом низу
        View btnReturn = view.findViewById(R.id.btnReturn);
        if (btnReturn != null) {
            btnReturn.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        }
    }



    // Скрываем нижнее меню при открытии сертификата
    @Override
    public void onResume() {
        super.onResume();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    // Возвращаем нижнее меню при уходе с экрана
    @Override
    public void onPause() {
        super.onPause();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }



}