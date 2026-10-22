package com.example.edubelkurs;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

public class SuperAdminSettingsFragment extends Fragment {

    public SuperAdminSettingsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Загружаем макет фрагмента
        return inflater.inflate(R.layout.fragment_super_admin_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Находим кнопку "Выйти из аккаунта" по её ID из XML
        MaterialCardView btnLogout = view.findViewById(R.id.btnLogout);

        // 2. Вешаем слушатель кликов
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // Опционально: очищаем SharedPreferences (токен, роль и т.д.), если они у тебя там хранятся
                // SharedPreferences.Editor editor = requireActivity().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE).edit();
                // editor.clear();
                // editor.apply();

                Toast.makeText(getContext(), "Выход из аккаунта...", Toast.LENGTH_SHORT).show();

                // 3. Создаем Интент для перехода на экран логина
                Intent intent = new Intent(requireActivity(), LoginActivity.class);

                // 4. ВАЖНО: Очищаем стек Activity!
                // FLAG_ACTIVITY_NEW_TASK и FLAG_ACTIVITY_CLEAR_TASK убивают все предыдущие экраны (Дашборды, Списки юзеров и т.д.)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                // 5. Запускаем LoginActivity
                startActivity(intent);
            });
        }
    }
}