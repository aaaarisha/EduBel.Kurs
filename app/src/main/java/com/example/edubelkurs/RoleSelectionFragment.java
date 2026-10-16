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
        MaterialCardView cardGlobalAdmin = view.findViewById(R.id.cardGlobalAdmin);
        MaterialCardView cardLocalAdmin = view.findViewById(R.id.cardLocalAdmin);

        // Находим кнопки
        MaterialButton btnContinue = view.findViewById(R.id.btnContinue);
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);

        final String[] selectedUiMode = {"student"};
        final String[] selectedDbRole = {"student"};

        // === 1. ЛОГИКА ПРОВЕРКИ ДОЛЖНОСТИ И СКРЫТИЯ КАРТОЧЕК ===
        String position = "";
        if (getActivity() instanceof RegistrationActivity) {
            RegistrationActivity activity = (RegistrationActivity) getActivity();

            if (activity.userPosition != null) {
                position = activity.userPosition.toLowerCase();
            }
        }

        if (position.contains("админ") || position.contains("администратор") || position.contains("глобальный")) {
            // Оставляем только админские карточки
            if (cardStudent != null) cardStudent.setVisibility(View.GONE);
            if (cardTeacher != null) cardTeacher.setVisibility(View.GONE);
            cardGlobalAdmin.setVisibility(View.VISIBLE);
            cardLocalAdmin.setVisibility(View.VISIBLE);

            // По умолчанию выбираем Локального админа (как более безопасный вариант)
            selectedUiMode[0] = "global_admin";
            selectedDbRole[0] = "admin_level_2";

            // Включаем визуал по умолчанию!
            setCardActive(cardGlobalAdmin, true);
            setCardActive(cardLocalAdmin, false);
        } else {
            // Оставляем Студента и Преподавателя
            if (cardStudent != null) cardStudent.setVisibility(View.VISIBLE);
            if (cardTeacher != null) cardTeacher.setVisibility(View.VISIBLE);
            cardGlobalAdmin.setVisibility(View.GONE);
            cardLocalAdmin.setVisibility(View.GONE);

            selectedUiMode[0] = "student";
            selectedDbRole[0] = "student";

            // Включаем визуал по умолчанию!
            setCardActive(cardStudent, true);
            setCardActive(cardTeacher, false);
        }

        // === 2. ОБРАБОТКА КЛИКОВ ПО КАРТОЧКАМ ===
        if (cardStudent != null) {
            cardStudent.setOnClickListener(v -> {
                selectedUiMode[0] = "student";
                selectedDbRole[0] = "student";
                setCardActive(cardStudent, true);
                setCardActive(cardTeacher, false);
            });
        }

        if (cardTeacher != null) {
            cardTeacher.setOnClickListener(v -> {
                selectedUiMode[0] = "teacher";
                selectedDbRole[0] = "teacher";
                setCardActive(cardTeacher, true);
                setCardActive(cardStudent, false);
            });
        }

        if (cardGlobalAdmin != null) {
            cardGlobalAdmin.setOnClickListener(v -> {
                selectedUiMode[0] = "global_admin";
                selectedDbRole[0] = "admin_level_2";
                setCardActive(cardGlobalAdmin, true);
                setCardActive(cardLocalAdmin, false); // Гасим локального
            });
        }

        if (cardLocalAdmin != null) {
            cardLocalAdmin.setOnClickListener(v -> {
                selectedUiMode[0] = "local_admin";
                selectedDbRole[0] = "local_admin";
                setCardActive(cardLocalAdmin, true);
                setCardActive(cardGlobalAdmin, false); // Гасим глобального
            });
        }

        // === 3. ОБРАБОТКА КНОПКИ "ПРОДОЛЖИТЬ" ===
        btnContinue.setOnClickListener(v -> {
            RegistrationActivity activity = (RegistrationActivity) getActivity();
            if (activity != null) {
                // Разделяем: интерфейс отдельно, запрос в БД отдельно
                activity.registrationData.uiMode = selectedUiMode[0];
                activity.registrationData.requestedRole = selectedDbRole[0];

                if (selectedDbRole[0].equals("admin_level_2") || selectedDbRole[0].equals("local_admin")) {
                    AdminCodeDialog dialog = new AdminCodeDialog();
                    dialog.show(getParentFragmentManager(), "AdminCodeDialog");
                } else {
                    // === ЭТО СТУДЕНТ ИЛИ ПРЕПОД! ОТПРАВЛЯЕМ ИХ ВЫБОР НА СЕРВЕР ===
                    java.util.Map<String, String> payload = new java.util.HashMap<>();
                    payload.put("uiMode", selectedUiMode[0]);

                    EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
                    api.updateUiMode(activity.userId, payload).enqueue(new Callback<Object>() {
                        @Override
                        public void onResponse(Call<Object> call, Response<Object> response) {
                            Toast.makeText(getContext(), "Добро пожаловать!", Toast.LENGTH_SHORT).show();
                            activity.finish(); // Закрываем экран только после успешного сохранения!
                        }

                        @Override
                        public void onFailure(Call<Object> call, Throwable t) {
                            Toast.makeText(getContext(), "Ошибка сохранения роли", Toast.LENGTH_SHORT).show();
                            activity.finish();
                        }
                    });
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
                selectedUiMode[0] = "local_admin"; // По умолчанию ставим локального, он все равно пойдет проверять статус
                selectedDbRole[0] = "local_admin";

                btnContinue.setText("Проверить статус заявки");

                if (cardStudent != null) cardStudent.setVisibility(View.GONE);
                if (cardTeacher != null) cardTeacher.setVisibility(View.GONE);

                // Показываем обе админские карточки
                cardGlobalAdmin.setVisibility(View.VISIBLE);
                cardLocalAdmin.setVisibility(View.VISIBLE);

                Toast.makeText(getContext(), "Ваша заявка на рассмотрении", Toast.LENGTH_LONG).show();

            } else if ("rejected".equals(status)) {
                // СУПЕР-АДМИН ОТКЛОНИЛ ЗАЯВКУ
                selectedUiMode[0] = "student";
                selectedDbRole[0] = "student";

                btnContinue.setText("Завершить регистрацию");

                // Возвращаем обычные роли, но ПРЯЧЕМ обе админские
                if (cardStudent != null) cardStudent.setVisibility(View.VISIBLE);
                if (cardTeacher != null) cardTeacher.setVisibility(View.VISIBLE);
                cardGlobalAdmin.setVisibility(View.GONE);
                cardLocalAdmin.setVisibility(View.GONE);

                Toast.makeText(getContext(), "Вам отказано в доступе. Выберите другую роль.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // Метод для анимации и перекраски карточек
    private void setCardActive(MaterialCardView card, boolean isActive) {
        if (card == null) return;

        try {
            // Магия: аккуратно достаем элементы по их порядку в твоем XML
            android.widget.LinearLayout mainLayout = (android.widget.LinearLayout) card.getChildAt(0);

            MaterialCardView iconContainer = (MaterialCardView) mainLayout.getChildAt(0);
            android.widget.ImageView leftIcon = (android.widget.ImageView) iconContainer.getChildAt(0);

            android.widget.LinearLayout textContainer = (android.widget.LinearLayout) mainLayout.getChildAt(1);
            android.widget.TextView tvTitle = (android.widget.TextView) textContainer.getChildAt(0);
            android.widget.TextView tvSubtitle = (android.widget.TextView) textContainer.getChildAt(1);

            android.widget.ImageView rightIcon = (android.widget.ImageView) mainLayout.getChildAt(2);

            if (isActive) {
                // === АКТИВНОЕ СОСТОЯНИЕ (Синее) ===
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#EEF5FF"));
                card.setStrokeColor(android.graphics.Color.parseColor("#2563EB"));

                iconContainer.setCardBackgroundColor(android.graphics.Color.parseColor("#2563EB"));
                leftIcon.setColorFilter(android.graphics.Color.parseColor("#FFFFFF")); // Белая иконка

                tvTitle.setTextColor(android.graphics.Color.parseColor("#2563EB"));
                tvSubtitle.setTextColor(android.graphics.Color.parseColor("#802563EB"));

                rightIcon.setImageResource(R.drawable.ic_example_check_circle); // Ставим галочку
            } else {
                // === НЕАКТИВНОЕ СОСТОЯНИЕ (Белое/Серое) ===
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"));
                card.setStrokeColor(android.graphics.Color.parseColor("#E2E8F0"));

                iconContainer.setCardBackgroundColor(android.graphics.Color.parseColor("#EEF5FF"));
                leftIcon.setColorFilter(android.graphics.Color.parseColor("#2563EB")); // Синяя иконка

                tvTitle.setTextColor(android.graphics.Color.parseColor("#0A1425"));
                tvSubtitle.setTextColor(android.graphics.Color.parseColor("#5A6B85"));

                rightIcon.setImageResource(R.drawable.ic_example_radio_unselected); // Убираем галочку
            }
        } catch (Exception e) {
            e.printStackTrace(); // Защита от краша
        }
    }

}