package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoleSelectionFragment extends Fragment {

    private String selectedRole = "student"; // Роль по умолчанию

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_role_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Находим карточки
        MaterialCardView cardStudent = view.findViewById(R.id.cardStudent);
        MaterialCardView cardTeacher = view.findViewById(R.id.cardTeacher);
        MaterialCardView cardAdmin = view.findViewById(R.id.cardAdmin);

        // Находим кнопки
        MaterialButton btnContinue = view.findViewById(R.id.btnContinue);
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);

        // === 1. ЛОГИКА ПРОВЕРКИ ДОЛЖНОСТИ И СКРЫТИЯ КАРТОЧЕК ===
        String position = "";
        if (getActivity() instanceof RegistrationActivity) {
            RegistrationActivity activity = (RegistrationActivity) getActivity();

            if (activity.userPosition != null) {
                position = activity.userPosition.toLowerCase();
            }
        }

        if (position.contains("админ") || position.contains("администратор") || position.contains("глобальный")) {
            // Оставляем только запрос прав
            cardStudent.setVisibility(View.GONE);
            cardTeacher.setVisibility(View.GONE);
            cardAdmin.setVisibility(View.VISIBLE);
            selectedRole = "admin_level_2"; // ИСПРАВЛЕНО ЗДЕСЬ
        } else {
            // Оставляем Студента и Преподавателя
            cardStudent.setVisibility(View.VISIBLE);
            cardTeacher.setVisibility(View.VISIBLE);
            cardAdmin.setVisibility(View.GONE);
            selectedRole = "student"; // По умолчанию для остальных
        }

        // === 2. ОБРАБОТКА КЛИКОВ ПО КАРТОЧКАМ ===
        cardStudent.setOnClickListener(v -> selectedRole = "student");
        cardTeacher.setOnClickListener(v -> selectedRole = "teacher");
        cardAdmin.setOnClickListener(v -> selectedRole = "admin_level_2"); // ИСПРАВЛЕНО ЗДЕСЬ

        // === 3. ОБРАБОТКА КНОПКИ "ПРОДОЛЖИТЬ" ===
        btnContinue.setOnClickListener(v -> {
            RegistrationActivity activity = (RegistrationActivity) getActivity();
            if (activity != null) {
                activity.registrationData.requestedRole = selectedRole;

                if (selectedRole.equals("admin_level_2")) { // ИСПРАВЛЕНО ЗДЕСЬ
                    // Открываем шторку (заявка отправится внутри неё)
                    AdminCodeDialog dialog = new AdminCodeDialog();
                    dialog.show(getParentFragmentManager(), "AdminCodeDialog");
                } else {
                    // Обычный юзер просто завершает регистрацию
                    Toast.makeText(getContext(), "Добро пожаловать!", Toast.LENGTH_SHORT).show();
                    activity.finish();
                }
            }
        });

        // === 4. УМНАЯ КНОПКА "НАЗАД" ===
        btnBack.setOnClickListener(v -> {
            RegistrationActivity activity = (RegistrationActivity) getActivity();
            if (activity != null) {
                // Если requestStatus не пустой — юзер пришел из Логина. Он уже есть в БД!
                if (activity.requestStatus != null && !activity.requestStatus.isEmpty()) {
                    // Выкидываем его полностью из регистрации обратно на экран входа
                    android.content.Intent intent = new android.content.Intent(activity, LoginActivity.class);
                    intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    activity.finish();
                } else {
                    // Это обычная регистрация, пускаем назад на ввод данных
                    activity.getSupportFragmentManager().popBackStack();
                }
            }
        });

        // === 5. ОБРАБОТКА СТАТУСОВ (ОЖИДАНИЕ ИЛИ ОТКАЗ) ===
        RegistrationActivity activity = (RegistrationActivity) getActivity();
        if (activity != null && activity.requestStatus != null) {
            String status = activity.requestStatus;

            if ("pending".equals(status)) {
                // Юзер в режиме ожидания
                selectedRole = "admin_level_2";
                btnContinue.setText("Проверить статус заявки");
                cardStudent.setVisibility(View.GONE);
                cardTeacher.setVisibility(View.GONE);
                cardAdmin.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Ваша заявка на рассмотрении", Toast.LENGTH_LONG).show();

            } else if ("rejected".equals(status)) {
                // СУПЕР-АДМИН ОТКЛОНИЛ ЗАЯВКУ
                selectedRole = "student";
                btnContinue.setText("Завершить регистрацию");

                // Оставляем обычные роли, но ПРЯЧЕМ карточку админа, чтобы не спамил
                cardStudent.setVisibility(View.VISIBLE);
                cardTeacher.setVisibility(View.VISIBLE);
                cardAdmin.setVisibility(View.GONE);

                Toast.makeText(getContext(), "Вам отказано в доступе. Выберите другую роль.", Toast.LENGTH_LONG).show();
            }
        }
    }
}