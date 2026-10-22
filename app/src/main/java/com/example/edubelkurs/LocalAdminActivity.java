package com.example.edubelkurs;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class LocalAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_local_admin);

        // Настройка отступов (убедись, что в activity_local_admin.xml есть android:id="@+id/main")
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // === ЗАГРУЖАЕМ ФРАГМЕНТ ДАШБОРДА ПРИ СТАРТЕ ===
        if (savedInstanceState == null) {
            loadFragment(new LocalAdminDashboardFragment());
        }
    }

    // Метод для загрузки фрагмента в контейнер
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment) // Убедись, что ID контейнера в XML именно такой
                .commit();
    }
}