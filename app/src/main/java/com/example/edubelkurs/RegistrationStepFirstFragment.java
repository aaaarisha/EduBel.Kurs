package com.example.edubelkurs;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns; // Нужен для проверки формата email
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class RegistrationStepFirstFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registration_step_first, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Твои правильные ID из XML
        TextInputEditText etName = view.findViewById(R.id.etRegName);
        TextInputEditText etSurname = view.findViewById(R.id.etRegSurname);
        TextInputEditText etPatronymic = view.findViewById(R.id.etRegPatronymic);
        TextInputEditText etPosition = view.findViewById(R.id.etRegPosition);
        TextInputEditText etEmail = view.findViewById(R.id.etRegEmail);
        TextInputEditText etPassword = view.findViewById(R.id.etRegPassword);

        MaterialButton btnNext = view.findViewById(R.id.btnNextStep1);
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);

        btnNext.setOnClickListener(v -> {

            // 1. Считываем данные
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String surname = etSurname.getText() != null ? etSurname.getText().toString().trim() : "";
            String patronymic = etPatronymic.getText() != null ? etPatronymic.getText().toString().trim() : "";
            String position = etPosition.getText() != null ? etPosition.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            // 2. Сбрасываем старые ошибки (чтобы красная подсветка пропадала при исправлении)
            etName.setError(null);
            etSurname.setError(null);
            etPosition.setError(null);
            etEmail.setError(null);
            etPassword.setError(null);

            boolean isValid = true;

            // 3. ЖЕСТКИЕ ПРОВЕРКИ (Валидация)
            if (name.isEmpty()) {
                etName.setError("Введите имя");
                isValid = false;
            }

            if (surname.isEmpty()) {
                etSurname.setError("Введите фамилию");
                isValid = false;
            }

            if (position.isEmpty()) {
                etPosition.setError("Укажите должность");
                isValid = false;
            }

            // Проверка регулярным выражением, что это реально email (есть @ и домен)
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Введите корректный E-mail");
                isValid = false;
            }

            // Пароль минимум 6 символов
            if (password.length() < 6) {
                etPassword.setError("Пароль должен быть не менее 6 символов");
                isValid = false;
            }

            // 4. Если всё заполнено верно — сохраняем и идем на Шаг 2
            if (isValid) {
                if (getActivity() instanceof RegistrationActivity) {
                    RegistrationActivity activity = (RegistrationActivity) getActivity();

                    // Обязательно сохраняем должность отдельно для проверки на Шаге 3
                    activity.userPosition = position;

                    // Сохраняем введенный текст в твою общую коробку
                    activity.registrationData.name = name;
                    activity.registrationData.surname = surname;
                    activity.registrationData.patronymic = patronymic;
                    activity.registrationData.position = position;
                    activity.registrationData.email = email;
                    activity.registrationData.password = password;

                    // Переходим на шаг 2
                    activity.loadFragment(new RegistrationStepSecondFragment());
                }
            }
        });

        // Кнопка назад (работает как и раньше)
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                // Возвращаемся на экран входа и уничтожаем контейнер регистрации
                Intent intent = new Intent(getActivity(), LoginActivity.class);
                startActivity(intent);
                getActivity().finish();
            }
        });
    }
}