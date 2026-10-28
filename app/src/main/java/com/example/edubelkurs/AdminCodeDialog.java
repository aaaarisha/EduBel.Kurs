package com.example.edubelkurs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.WindowManager; // Обязательный импорт для флага
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.TimeUnit;


public class AdminCodeDialog extends BottomSheetDialogFragment {
    private Disposable pollingDisposable;

    private TextInputEditText etInviteCode;
    private MaterialButton btnSubmitRequest, btnCancel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Больше никаких хаков с фоном здесь, просто грузим макет
        return inflater.inflate(R.layout.fragment_admin_code_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etInviteCode = view.findViewById(R.id.etInviteCode);
        btnSubmitRequest = view.findViewById(R.id.btnSubmitRequest);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> dismiss());

        // Получаем доступ к нашему Activity, чтобы узнать статус заявки и email
        if (getActivity() instanceof RegistrationActivity) {
            RegistrationActivity activity = (RegistrationActivity) getActivity();
            String status = activity.requestStatus;
            String userEmail = activity.registrationData.email;

            // 1. БЛОКИРУЕМ КНОПКУ, ЕСЛИ ЗАЯВКА УЖЕ ВИСИТ
            if ("pending".equals(status)) {
                btnSubmitRequest.setEnabled(false);
                btnSubmitRequest.setText("Ожидание кода...");

                // ЗАПУСКАЕМ ТАЙМЕР ВМЕСТО ОДНОГО ЗАПРОСА
                startPolling(userEmail);
            } else if ("approved".equals(status)) {
                // ЗАПУСКАЕМ ТАЙМЕР
                startPolling(userEmail);
            }

            // 2. СЛУШАТЕЛЬ ВВОДА: МЕНЯЕТ КНОПКУ ПРИ ПОЯВЛЕНИИ КОДА
            etInviteCode.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() > 0) {
                        // Если в поле появился текст (от сервера или руками)
                        btnSubmitRequest.setEnabled(true);
                        btnSubmitRequest.setText("Активировать");
                    } else if ("pending".equals(activity.requestStatus)) {
                        // Если стерли текст, а заявка еще висит
                        btnSubmitRequest.setEnabled(false);
                        btnSubmitRequest.setText("Ожидание кода...");
                    } else {
                        // Обычный режим
                        btnSubmitRequest.setEnabled(true);
                        btnSubmitRequest.setText("Запросить");
                    }
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }

        // 3. ЛОГИКА НАЖАТИЯ
        btnSubmitRequest.setOnClickListener(v -> {
            String code = etInviteCode.getText() != null ? etInviteCode.getText().toString().trim() : "";

            if (code.isEmpty()) {
                sendRequestToSuperAdmin(); // Отправляет заявку
            } else {
                activateAdminRights(code); // Активирует готовый код
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);

        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;

            // Находим системный контейнер шторки
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                // 1. Убиваем белый фон, оставляем только твой прозрачный шейп из XML
                bottomSheet.setBackgroundResource(android.R.color.transparent);

                // 2. МАГИЯ ЗДЕСЬ: Возвращаем нормальное поведение шторки!
                // Заставляем её открываться полностью снизу и не застревать
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        if (dialog.getWindow() != null) {
            dialog.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            );
        }
        return dialog;
    }
    // === НОВЫЕ МЕТОДЫ ДЛЯ ТАЙМЕРА ===
    private void startPolling(String email) {
        // Запускаем таймер: старт сразу (0), повтор каждые 5 секунд
        pollingDisposable = Observable.interval(0, 5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread()) // Возвращаемся в главный поток для UI
                .subscribe(tick -> {
                    checkForApprovedCode(email); // Дергаем сервер
                }, error -> {
                    // Игнорируем ошибки таймера
                });
    }

    private void stopPolling() {
        if (pollingDisposable != null && !pollingDisposable.isDisposed()) {
            pollingDisposable.dispose(); // Уничтожаем таймер
        }
    }

    // Обязательно отключаем таймер, если юзер смахнул шторку вниз!
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPolling();
    }
    // =================================
    // --- Методы логики ---

    private void checkForApprovedCode(String email) {
        if (email == null || email.isEmpty()) return;

        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        api.checkApprovedCode(email).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {

            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String status = response.body().get("status");
                    String approvedCode = response.body().get("code");

                    if ("rejected".equals(status)) {
                        // 1. СУПЕР-АДМИН ОТКЛОНИЛ ЗАЯВКУ!
                        stopPolling(); // Глушим таймер

                        if (getActivity() instanceof RegistrationActivity) {
                            RegistrationActivity activity = (RegistrationActivity) getActivity();

                            // Меняем статус в родительском окне на отказ
                            activity.requestStatus = "rejected";

                            // Перезагружаем фрагмент выбора роли, чтобы он перерисовался (скрыл карточку админа)
                            activity.loadFragment(new RoleSelectionFragment());
                        }

                        // 2. Уничтожаем шторку
                        dismiss();

                    } else if ("approved".equals(status) && approvedCode != null && !approvedCode.isEmpty()) {
                        // ЗАЯВКА ОДОБРЕНА
                        stopPolling();
                        etInviteCode.setText(approvedCode);
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                // Если нет интернета — ничего страшного, поле просто останется пустым
            }
        });
    }

    private void sendRequestToSuperAdmin() {
        if (!(getActivity() instanceof RegistrationActivity)) return;
        RegistrationActivity activity = (RegistrationActivity) getActivity();

        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        // Достаем ID пользователя, который был создан на Шаге 2
        String userId = activity.userId;

        if (userId != null && !userId.isEmpty()) {
            // 1. Отправляем ТОЛЬКО заявку в очередь модерации
            java.util.Map<String, String> rolePayload = new java.util.HashMap<>();
            rolePayload.put("userId", userId);
            rolePayload.put("requestedRole", activity.registrationData.requestedRole != null ? activity.registrationData.requestedRole : "admin_level_2");

            api.requestRole(rolePayload).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Заявка отправлена! Ожидайте подтверждения.", Toast.LENGTH_LONG).show();

                        // 2. Перекидываем на экран логина (пользователь может идти отдыхать)
                        android.content.Intent intent = new android.content.Intent(getActivity(), LoginActivity.class);
                        startActivity(intent);
                        activity.finish();
                        dismiss();
                    } else {
                        Toast.makeText(getContext(), "Ошибка отправки заявки", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {
                    Toast.makeText(getContext(), "Ошибка отправки: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "Ошибка: ID пользователя не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void activateAdminRights(String code) {
        Toast.makeText(getContext(), "Права успешно активированы! Выполните вход.", Toast.LENGTH_LONG).show();

        if (getActivity() != null) {
            // Перекидываем обратно на логин для получения нового токена админа
            android.content.Intent intent = new android.content.Intent(getActivity(), LoginActivity.class);
            // Очищаем историю экранов, чтобы нельзя было вернуться назад
            intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
        }
        dismiss();
    }
}