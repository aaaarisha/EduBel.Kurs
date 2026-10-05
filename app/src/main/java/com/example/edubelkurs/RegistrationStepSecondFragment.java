package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// Импорты для твоего Ktor-бэкенда (убедись, что пути к файлам ApiClient и EduBelApi верные)
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrationStepSecondFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registration_step_second, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputEditText etPhone = view.findViewById(R.id.etRegPhone);
        AutoCompleteTextView etRegion = view.findViewById(R.id.etRegRegion);
        TextInputEditText etCity = view.findViewById(R.id.etRegCity);
        MaterialButton btnNext = view.findViewById(R.id.btnNextStep2);
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);

        // Список областей Беларуси
        String[] regions = new String[]{
                "Минская", "Брестская", "Витебская",
                "Гомельская", "Гродненская", "Могилевская"
        };

        // Подключаем список к выпадающему меню
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.item_region_dropdown,
                R.id.tvDropdownItem,
                regions
        );
        etRegion.setAdapter(adapter);

        btnNext.setOnClickListener(v -> {
            // 1. Считываем данные
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
            String region = etRegion.getText() != null ? etRegion.getText().toString().trim() : "";
            String city = etCity.getText() != null ? etCity.getText().toString().trim() : "";

            // 2. Сбрасываем старые ошибки
            etPhone.setError(null);
            etRegion.setError(null);
            etCity.setError(null);

            boolean isValid = true;

            // 3. ЖЕСТКАЯ ВАЛИДАЦИЯ
            if (phone.isEmpty() || phone.length() < 9) {
                etPhone.setError("Введите корректный номер (минимум 9 цифр)");
                isValid = false;
            }

            if (region.isEmpty()) {
                etRegion.setError("Выберите область");
                isValid = false;
            }

            if (city.isEmpty()) {
                etCity.setError("Укажите город");
                isValid = false;
            }

            // 4. Если всё четко — собираем объект и отправляем на бэкенд
            if (isValid) {
                RegistrationActivity activity = (RegistrationActivity) getActivity();
                if (activity != null && activity.registrationData != null) {

                    // Дописываем контакты в общую коробку
                    activity.registrationData.phone = phone;
                    activity.registrationData.region = region;
                    activity.registrationData.city = city;

                    // Блокируем кнопку на время загрузки
                    btnNext.setEnabled(false);
                    btnNext.setText("Отправка...");

                    // === ОТПРАВЛЯЕМ POST-ЗАПРОС НА KTOR ===
                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.registerUser(activity.registrationData).enqueue(new Callback<Object>() {
                        @Override
                        public void onResponse(Call<Object> call, Response<Object> response) {
                            // Возвращаем кнопку в исходное состояние
                            btnNext.setEnabled(true);
                            btnNext.setText("Далее");

                            if (response.isSuccessful()) {
                                // Юзер успешно создан в БД (роль по умолчанию 'user')
                                Toast.makeText(getContext(), "Аккаунт успешно создан!", Toast.LENGTH_SHORT).show();
                                // Перелистываем на Шаг 3 (выбор роли)
                                activity.loadFragment(new RoleSelectionFragment());
                            } else {
                                // Ошибка от сервера (например, дубликат email)
                                Toast.makeText(getContext(), "Ошибка регистрации: " + response.message(), Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Object> call, Throwable t) {
                            // Ошибка интернета или падение сервера
                            btnNext.setEnabled(true);
                            btnNext.setText("Далее");
                            Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });

        // Кнопка Назад (возврат на Шаг 1)
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }
}