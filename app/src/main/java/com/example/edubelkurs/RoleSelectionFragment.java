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

            // Если ты сохранил должность в отдельную переменную активности:
            if (activity.userPosition != null) {
                position = activity.userPosition.toLowerCase();
            }
            // (Если должность уже лежит внутри registrationData, используй это)
            // else if (activity.registrationData.position != null) {
            //     position = activity.registrationData.position.toLowerCase();
            // }
        }

        if (position.contains("админ") || position.contains("администратор") || position.contains("глобальный")) {
            // Оставляем только запрос прав
            cardStudent.setVisibility(View.GONE);
            cardTeacher.setVisibility(View.GONE);
            cardAdmin.setVisibility(View.VISIBLE);
            selectedRole = "admin"; // Сразу ставим админа, так как другие скрыты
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
        cardAdmin.setOnClickListener(v -> selectedRole = "admin");

        // === 3. ОБРАБОТКА КНОПКИ "ПРОДОЛЖИТЬ" ===
        btnContinue.setOnClickListener(v -> {
            RegistrationActivity activity = (RegistrationActivity) getActivity();
            if (activity != null) {
                // Записываем выбранную роль
                activity.registrationData.requestedRole = selectedRole;

                if (selectedRole.equals("admin")) {
                    // Если выбран админ — открываем модальное окно для подтягивания кода!
                    AdminCodeDialog dialog = new AdminCodeDialog();
                    dialog.show(getParentFragmentManager(), "AdminCodeDialog");
                } else {
                    // Если студент или препод — отправляем данные на сервер и завершаем регистрацию
                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.registerUser(activity.registrationData).enqueue(new Callback<Object>() {
                        @Override
                        public void onResponse(Call<Object> call, Response<Object> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(getContext(), "Успешная регистрация!", Toast.LENGTH_SHORT).show();
                                activity.finish(); // Закрываем экран регистрации
                            } else {
                                Toast.makeText(getContext(), "Ошибка регистрации", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Object> call, Throwable t) {
                            Toast.makeText(getContext(), "Сетевая ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });

        // === 4. КНОПКА "НАЗАД" ===
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                // Откатываем именно фрагмент, а не закрываем активность
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }
}