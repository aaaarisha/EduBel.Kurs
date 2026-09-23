package com.example.edubelkurs;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;

public class MainActivity extends AppCompatActivity {

    // 1. Интерфейс для Ktor
    public interface EduBelApi {
        @GET("/api/users")
        Call<Object> getUsers();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. Создаем клиент (10.0.2.2 - это IP твоего компа для эмулятора)
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        EduBelApi api = retrofit.create(EduBelApi.class);

        // 3. ПРЯМО ЗДЕСЬ ЗАПУСКАЕМ ЗАПРОС
        Log.d("SERVER_TEST", "Начинаю отправку запроса..."); // Проверим, доходит ли код сюда

        api.getUsers().enqueue(new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("SERVER_TEST", "УСПЕХ! JSON от сервера: " + response.body().toString());
                } else {
                    Log.e("SERVER_TEST", "ОШИБКА: Сервер ответил кодом " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Log.e("SERVER_TEST", "ПРОВАЛ: Сетевая ошибка: " + t.getMessage());
            }
        });
    }
}