package com.example.edubelkurs;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;

public class StudentHomeActivity extends AppCompatActivity {

    private MaterialCardView navDashboard;
    private FrameLayout navCatalog, navCalendar, navProfile; // Замени на свои ID из activity_student_home.xml

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация кнопок меню (Сверь ID с activity_student_home.xml)
        // Инициализация кнопок меню
        navDashboard = findViewById(R.id.navDashboard);
        navCatalog = findViewById(R.id.navCatalog);
        navCalendar = findViewById(R.id.navCalendar);
        navProfile = findViewById(R.id.navProfile);

        // По умолчанию загружаем дашборд
        // По умолчанию загружаем дашборд
        if (savedInstanceState == null) {
            loadFragment(new StudentHomeFragment());
            selectNavItem(R.id.navDashboard);
        }

        // Обработчики кликов
        navDashboard.setOnClickListener(v -> {
            loadFragment(new StudentHomeFragment());
            selectNavItem(R.id.navDashboard);
        });

        navCatalog.setOnClickListener(v -> {
            loadFragment(new StudentCatalogFragment()); // Загружаем именно каталог!
            selectNavItem(R.id.navCatalog);
        });

        navCalendar.setOnClickListener(v -> {
            loadFragment(new ScheduleFragment());
            selectNavItem(R.id.navCalendar);
        });

        navProfile.setOnClickListener(v -> {
            loadFragment(new StudentProfileFragment());
            selectNavItem(R.id.navProfile);
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void selectNavItem(int activeId) {
        // Контейнер для анимации
        android.view.ViewGroup navContainer = findViewById(R.id.bottomNavCard);
        android.transition.TransitionManager.beginDelayedTransition(navContainer, new android.transition.AutoTransition());

        // Массивы с ID элементов из activity_student_home.xml
        int[] navIds = {R.id.navDashboard, R.id.navCatalog, R.id.navCalendar, R.id.navProfile};
        int[] iconIds = {R.id.iconDashboard, R.id.iconCatalog, R.id.iconCalendar, R.id.iconProfile};
        int[] textIds = {R.id.textDashboard, R.id.textCatalog, R.id.textCalendar, R.id.textProfile};

        for (int i = 0; i < navIds.length; i++) {
            com.google.android.material.card.MaterialCardView card = findViewById(navIds[i]);
            android.widget.ImageView icon = findViewById(iconIds[i]);
            android.widget.TextView text = findViewById(textIds[i]);

            boolean isActive = (navIds[i] == activeId);
            android.widget.LinearLayout.LayoutParams params = (android.widget.LinearLayout.LayoutParams) card.getLayoutParams();

            if (isActive) {
                params.width = android.widget.LinearLayout.LayoutParams.WRAP_CONTENT;
                params.weight = 0;
                card.setCardBackgroundColor(android.graphics.Color.parseColor("#2563EB"));
                icon.setColorFilter(android.graphics.Color.parseColor("#FFFFFF"));
                text.setVisibility(android.view.View.VISIBLE);
            } else {
                params.width = 0;
                params.weight = 1;
                card.setCardBackgroundColor(android.graphics.Color.TRANSPARENT);
                icon.setColorFilter(android.graphics.Color.parseColor("#64748B"));
                text.setVisibility(android.view.View.GONE);
            }
            card.setLayoutParams(params);
        }
    }


}