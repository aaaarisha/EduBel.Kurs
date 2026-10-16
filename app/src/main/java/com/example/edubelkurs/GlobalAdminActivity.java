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
        }

        // (Опционально) Здесь же позже настроишь клики по BottomNavigationView
    }

    // Метод для удобной смены фрагментов
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main, fragment) // ID контейнера из activity_global_admin.xml
                .commit();
    }
}