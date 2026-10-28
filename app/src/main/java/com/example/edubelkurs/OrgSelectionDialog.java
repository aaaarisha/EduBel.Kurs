package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.models.RoleRequestPayload;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrgSelectionDialog extends DialogFragment {

    private AutoCompleteTextView actvOrganization;
    private String selectedOrganizationId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return inflater.inflate(R.layout.fragment_local_adm_first_screen, container, false);
    }

    // === ФИКС ШИРИНЫ ОКНА ===
    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            int width = (int)(getResources().getDisplayMetrics().widthPixels * 0.90);
            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actvOrganization = view.findViewById(R.id.actvOrganization);

        view.findViewById(R.id.btnSkip).setOnClickListener(v -> dismiss());

        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            if (selectedOrganizationId != null) {
                sendRoleRequest();
            } else {
                Toast.makeText(getContext(), "Выберите организацию", Toast.LENGTH_SHORT).show();
            }
        });

        loadOrganizations();
    }

    private void loadOrganizations() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getActiveOrganizations().enqueue(new Callback<List<ActiveOrganizationResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveOrganizationResponse>> call, Response<List<ActiveOrganizationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ArrayAdapter<ActiveOrganizationResponse> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            response.body()
                    );
                    actvOrganization.setAdapter(adapter);
                    actvOrganization.setOnItemClickListener((parent, view, position, id) -> {
                        ActiveOrganizationResponse selectedOrg = (ActiveOrganizationResponse) parent.getItemAtPosition(position);
                        selectedOrganizationId = selectedOrg.getId();
                    });
                }
            }
            @Override
            public void onFailure(Call<List<ActiveOrganizationResponse>> call, Throwable t) {}
        });
    }

    private void sendRoleRequest() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", null);
        String uiMode = prefs.getString("uiMode", "teacher");

        if (userId == null) {
            Toast.makeText(getContext(), "Ошибка: ID пользователя не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        // Формируем payload для отправки на /api/auth/request-role
        RoleRequestPayload payload = new RoleRequestPayload(userId, uiMode, selectedOrganizationId);

        // Если в Retrofit методе ответ приходит в виде Map (замени на свою модель ответа, если она другая)
        api.requestOrganizationJoin(payload).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Заявка отправлена глобальному администратору", Toast.LENGTH_LONG).show();
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Ошибка отправки заявки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }
}