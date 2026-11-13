package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.CertificatesAdapter;
import com.example.edubelkurs.models.CertificateResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AllCertificatesFragment extends Fragment {

    private String userId;
    private EduBelApi api;
    private RecyclerView rvAllCertificates;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_certificates, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        api = ApiClient.getClient().create(EduBelApi.class);

        view.findViewById(R.id.btnBack).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        rvAllCertificates = view.findViewById(R.id.rvAllCertificates);
        rvAllCertificates.setLayoutManager(new LinearLayoutManager(getContext()));

        loadAllCertificates();
    }

    private void loadAllCertificates() {
        api.getStudentCertificates(userId).enqueue(new Callback<List<CertificateResponse>>() {
            @Override
            public void onResponse(Call<List<CertificateResponse>> call, Response<List<CertificateResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
                    String fullName = prefs.getString("userName", "Студент");

                    // Используем тот же адаптер, но можно создать отдельный, если нужен другой дизайн
                    rvAllCertificates.setAdapter(new CertificatesAdapter(response.body(), fullName));
                }
            }

            @Override
            public void onFailure(Call<List<CertificateResponse>> call, Throwable t) {}
        });
    }

    // Скрываем нижнее меню при открытии списка сертификатов
    @Override
    public void onResume() {
        super.onResume();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard); // Убедись, что ID совпадает с твоим
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    // Возвращаем нижнее меню при уходе с экрана
    @Override
    public void onPause() {
        super.onPause();
        View bottomNav = requireActivity().findViewById(R.id.bottomNavCard);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }



}