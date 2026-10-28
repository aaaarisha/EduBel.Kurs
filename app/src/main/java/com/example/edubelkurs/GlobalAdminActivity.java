package com.example.edubelkurs;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class GlobalAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_global_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // === МАГИЯ: ЗАГРУЖАЕМ НАШ ФРАГМЕНТ ПРИ СТАРТЕ ===
        if (savedInstanceState == null) {
            loadFragment(new GlobalAdminDashboardFragment());
            selectNavItem(R.id.navDashboard); // Выделяем при старте
        }

        findViewById(R.id.navDashboard).setOnClickListener(v -> {
            loadFragment(new GlobalAdminDashboardFragment());
            selectNavItem(R.id.navDashboard);
        });

        findViewById(R.id.navOrganizations).setOnClickListener(v -> {
            loadFragment(new SuperAdminOrganizationsFragment());
            selectNavItem(R.id.navOrganizations);
        });

        findViewById(R.id.navUsers).setOnClickListener(v -> {
            loadFragment(new SuperAdminUsersFragment());
            selectNavItem(R.id.navUsers);
        });

        findViewById(R.id.navSettings).setOnClickListener(v -> {
            loadFragment(new SuperAdminSettingsFragment());
            selectNavItem(R.id.navSettings);
        });
    }

    // --- ДОБАВИТЬ ЭТОТ МЕТОД ---
    private void selectNavItem(int activeId) {
        android.view.ViewGroup navContainer = findViewById(R.id.bottomNavCard);
        android.transition.TransitionManager.beginDelayedTransition(navContainer, new android.transition.AutoTransition());

        int[] navIds = {R.id.navDashboard, R.id.navOrganizations, R.id.navUsers, R.id.navSettings};
        int[] iconIds = {R.id.iconDashboard, R.id.iconOrganizations, R.id.iconUsers, R.id.iconSettings};
        int[] textIds = {R.id.textDashboard, R.id.textOrganizations, R.id.textUsers, R.id.textSettings};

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

    // Метод для удобной смены фрагментов
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment) // ID контейнера из activity_global_admin.xml
                .commit();
    }
}