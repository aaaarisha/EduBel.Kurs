package com.example.edubelkurs;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edubelkurs.models.LoginRequest;
import com.example.edubelkurs.models.LoginResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialButton btnLogin;
    private TextView tvGoToRegistration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Привязываем переменные к дизайну
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegistration = findViewById(R.id.tvGoToRegistration);

        // Обработка кнопки "Войти в аккаунт"
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            // Блокируем кнопку от двойного нажатия
            btnLogin.setEnabled(false);
            btnLogin.setText("Загрузка...");

            // Отправляем данные на бэкенд
            loginUser(email, password);
        });

        // Переход на экран регистрации
        tvGoToRegistration.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser(String email, String password) {
        // 1. Создаем запрос
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        LoginRequest request = new LoginRequest(email, password);

        // 2. Отправляем на сервер асинхронно
        api.loginUser(request).enqueue(new retrofit2.Callback<LoginResponse>() {
            @Override
            public void onResponse(retrofit2.Call<LoginResponse> call, retrofit2.Response<LoginResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Войти в аккаунт");

                if (response.isSuccessful() && response.body() != null) {
                    String globalRole = response.body().getRole();
                    String uiMode = response.body().getUiMode();
                    String requestStatus = response.body().getRequestStatus();

                    // === 1. ДОСТАЕМ И СКЛЕИВАЕМ ИМЯ ИЗ ОТВЕТА ===
                    String name = response.body().getName();
                    String surname = response.body().getSurname();

                    String fullName = "";
                    if (name != null && !name.isEmpty()) fullName += name;
                    if (surname != null && !surname.isEmpty()) fullName += " " + surname;

                    // Если с бэкенда пришла пустота, ставим заглушку
                    if (fullName.trim().isEmpty()) {
                        fullName = "Администратор";
                    }

                    Toast.makeText(LoginActivity.this, "Успешный вход!", Toast.LENGTH_SHORT).show();

                    // === 2. СОХРАНЯЕМ ВСЁ В SharedPreferences ===
                    android.content.SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                    prefs.edit()
                            .putString("userId", response.body().getUserId())
                            .putString("uiMode", response.body().getUiMode())
                            .putString("orgId", response.body().getOrganizationId())
                            .putString("orgName", response.body().getOrganizationName())
                            .putString("userName", fullName.trim()) // <--- ВОТ ТУТ МЫ СОХРАНЯЕМ ИМЯ
                            .apply();

                    // === 1. ПРОВЕРКА ВЫСШИХ ПРАВ (Игнорируем uiMode) ===
                    if ("super_admin".equals(globalRole)) {
                        startActivity(new Intent(LoginActivity.this, SuperAdminDashboardActivity.class));
                        finish();
                        return;
                    }

                    // ... дальше идет твой старый код с проверками admin_level_2 и т.д. ...

                    // === 1. ПРОВЕРКА ВЫСШИХ ПРАВ (Игнорируем uiMode) ===
                    if ("super_admin".equals(globalRole)) {
                        startActivity(new Intent(LoginActivity.this, SuperAdminDashboardActivity.class));
                        finish();
                        return;
                    }

                    if ("admin_level_2".equals(globalRole)) {
                        Toast.makeText(LoginActivity.this, "Загружаем дашборд глобального админа...", Toast.LENGTH_SHORT).show();
                        // ПОДКЛЮЧИЛИ ТВОЙ НОВЫЙ ИНТЕРФЕЙС:
                        startActivity(new Intent(LoginActivity.this, GlobalAdminActivity.class));
                        finish();
                        return;
                    }

                    // === 2. ОБРАБОТКА ОБЫЧНЫХ ЮЗЕРОВ ПО uiMode И СТАТУСУ ===

                    // 1. Сначала проверяем, висит ли АКТИВНАЯ заявка или получен отказ
                    if ("pending".equals(requestStatus) || "rejected".equals(requestStatus)) {
                        // Юзер ждет аппрува или получил отказ! Кидаем его на экран ожидания.
                        Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
                        intent.putExtra("START_STEP", 3);
                        intent.putExtra("USER_EMAIL", email);

                        if (requestStatus != null && !requestStatus.isEmpty()) {
                            intent.putExtra("REQUEST_STATUS", requestStatus);
                        }

                        startActivity(intent);
                        finish();
                        return; // Обязательно выходим отсюда!
                    }

                    // 2. Если заявок нет (или они одобрены), спокойно пускаем по интерфейсу!
                    if ("local_admin".equals(uiMode)) {
                        Toast.makeText(LoginActivity.this, "Загружаем дашборд локального админа...", Toast.LENGTH_SHORT).show();
                        // Как создашь активность для локального админа - раскомментируй эту строку:
                        startActivity(new Intent(LoginActivity.this, LocalAdminActivity.class));
                        finish();

                    } else if ("teacher".equals(uiMode)) {
                        Toast.makeText(LoginActivity.this, "Загружаем UI Преподавателя...", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, TeacherActivity.class));
                        finish();

                    } else {
                        // По умолчанию для uiMode = "student"
                        Toast.makeText(LoginActivity.this, "Загружаем UI Студента...", Toast.LENGTH_SHORT).show();
                        // startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                        // finish();
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<LoginResponse> call, Throwable t) {
                // Сервер выключен, нет интернета
                btnLogin.setEnabled(true);
                btnLogin.setText("Войти в аккаунт");
                Toast.makeText(LoginActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}