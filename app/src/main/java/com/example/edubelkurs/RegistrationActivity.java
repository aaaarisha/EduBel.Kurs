package com.example.edubelkurs;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.edubelkurs.models.RegisterRequest;

public class RegistrationActivity extends AppCompatActivity {

    // Глобальная "коробка" для хранения данных между шагами
    public RegisterRequest registrationData = new RegisterRequest();
    public String userPosition = "";
    public String userFirstName = "";
    public String userLastName = "";
    public String userPatronymic = "";
    public String userEmail = "";
    public String userPassword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // При запуске сразу накладываем первый шаг регистрации
        if (savedInstanceState == null) {
            loadFragment(new RegistrationStepFirstFragment());
        }
    }

    // Универсальный метод для наложения/смены фрагментов
    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out, android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null) // Добавляем в стек, чтобы системная кнопка "Назад" возвращала на прошлый шаг
                .commit();
    }
}