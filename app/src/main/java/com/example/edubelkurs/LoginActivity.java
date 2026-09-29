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

        // Привязываем переменные к твоему дизайну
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

            // Отправляем данные на бэкенд
            loginUser(email, password);
        });

        // Переход на экран регистрации (если у тебя уже есть RegistrationActivity)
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
                if (response.isSuccessful() && response.body() != null) {
                    // Сервер ответил 200 OK, пароль верный!
                    String role = response.body().getRole();
                    Toast.makeText(LoginActivity.this, "Успешный вход! Роль: " + role, Toast.LENGTH_LONG).show();

                    // TODO: Здесь мы добавим переход на нужный Dashboard в зависимости от role
                } else {
                    // Сервер ответил ошибкой (например, 401 Неверный пароль)
                    Toast.makeText(LoginActivity.this, "Неверный E-mail или пароль", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<LoginResponse> call, Throwable t) {
                // Сервер выключен, нет интернета или ошибка в JSON
                Toast.makeText(LoginActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}