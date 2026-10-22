package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

public class SuperAdminDashboardActivity extends AppCompatActivity {

    // 1. Дашборд
    private LinearLayout tabDashboard, pillDashboard; private ImageView iconDashboard; private TextView textDashboard;
    // 2. Организации
    private LinearLayout tabOrganizations, pillOrganizations; private ImageView iconOrganizations; private TextView textOrganizations;
    // 3. Юзеры
    private LinearLayout tabUsers, pillUsers; private ImageView iconUsers; private TextView textUsers;
    // 4. Заявки
    private LinearLayout tabRequests, pillRequests; private ImageView iconRequests; private TextView textRequests;
    // 5. Настройки
    private LinearLayout tabSettings, pillSettings; private ImageView iconSettings; private TextView textSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_super_admin_dashboard);

        initViews();

        // По умолчанию загружаем Дашборд
        if (savedInstanceState == null) {
            loadFragment(new SuperAdminDashboardFragment());
            selectTab(1);
        }

        // Обработка кликов
        tabDashboard.setOnClickListener(v -> {
            loadFragment(new SuperAdminDashboardFragment());
            selectTab(1);
        });

        tabOrganizations.setOnClickListener(v -> {
            loadFragment(new SuperAdminOrganizationsFragment());
            selectTab(1);
            selectTab(2);
        });

        tabUsers.setOnClickListener(v -> {
            Toast.makeText(this, "Пользователи", Toast.LENGTH_SHORT).show();
            selectTab(3);
        });

        tabUsers.setOnClickListener(v -> {
            // Загружаем наш новый фрагмент с пользователями
            loadFragment(new SuperAdminUsersFragment());
            selectTab(3);
        });

        // ВОТ ЭТОТ БЛОК НУЖНО ПРОВЕРИТЬ ИЛИ ВЕРНУТЬ НА МЕСТО:
        tabRequests.setOnClickListener(v -> {
            loadFragment(new ModerationQueueFragment());
            selectTab(4);
        });

        tabSettings.setOnClickListener(v -> {
            loadFragment(new SuperAdminSettingsFragment());
            selectTab(5);;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Переключатель визуального стиля
    private void selectTab(int activeIndex) {
        // Выключаем все
        setInactive(tabDashboard, pillDashboard, iconDashboard, textDashboard);
        setInactive(tabOrganizations, pillOrganizations, iconOrganizations, textOrganizations);
        setInactive(tabUsers, pillUsers, iconUsers, textUsers);
        setInactive(tabRequests, pillRequests, iconRequests, textRequests);
        setInactive(tabSettings, pillSettings, iconSettings, textSettings);

        // Включаем нужный
        if (activeIndex == 1) setActive(tabDashboard, pillDashboard, iconDashboard, textDashboard);
        else if (activeIndex == 2) setActive(tabOrganizations, pillOrganizations, iconOrganizations, textOrganizations);
        else if (activeIndex == 3) setActive(tabUsers, pillUsers, iconUsers, textUsers);
        else if (activeIndex == 4) setActive(tabRequests, pillRequests, iconRequests, textRequests);
        else if (activeIndex == 5) setActive(tabSettings, pillSettings, iconSettings, textSettings);
    }

    // Включенная вкладка: Непрозрачная, с синим фоном и белым текстом
    private void setActive(LinearLayout tab, LinearLayout pill, ImageView icon, TextView text) {
        tab.setAlpha(1.0f);
        pill.setBackgroundResource(R.drawable.bg_solid_pill); // Ставим синий фон
        icon.setColorFilter(Color.parseColor("#FFFFFF"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
    }

    // Выключенная вкладка: Полупрозрачная, без фона, с темным текстом
    private void setInactive(LinearLayout tab, LinearLayout pill, ImageView icon, TextView text) {
        tab.setAlpha(0.45f);
        pill.setBackgroundResource(android.R.color.transparent); // Убираем фон
        icon.setColorFilter(Color.parseColor("#0A1425"));
        text.setTextColor(Color.parseColor("#0A1425"));
    }

    private void initViews() {
        tabDashboard = findViewById(R.id.tabDashboard); pillDashboard = findViewById(R.id.pillDashboard); iconDashboard = findViewById(R.id.iconDashboard); textDashboard = findViewById(R.id.textDashboard);
        tabOrganizations = findViewById(R.id.tabOrganizations); pillOrganizations = findViewById(R.id.pillOrganizations); iconOrganizations = findViewById(R.id.iconOrganizations); textOrganizations = findViewById(R.id.textOrganizations);
        tabUsers = findViewById(R.id.tabUsers); pillUsers = findViewById(R.id.pillUsers); iconUsers = findViewById(R.id.iconUsers); textUsers = findViewById(R.id.textUsers);
        tabRequests = findViewById(R.id.tabRequests); pillRequests = findViewById(R.id.pillRequests); iconRequests = findViewById(R.id.iconRequests); textRequests = findViewById(R.id.textRequests);
        tabSettings = findViewById(R.id.tabSettings); pillSettings = findViewById(R.id.pillSettings); iconSettings = findViewById(R.id.iconSettings); textSettings = findViewById(R.id.textSettings);
    }
}
