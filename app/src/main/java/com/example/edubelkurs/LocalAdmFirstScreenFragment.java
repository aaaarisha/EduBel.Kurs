package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocalAdmFirstScreenFragment extends Fragment {

    private AutoCompleteTextView actvOrganization;
    private List<ActiveOrganizationResponse> organizationsList;
    private String selectedOrganizationId = null;

    public LocalAdmFirstScreenFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_local_adm_first_screen, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actvOrganization = view.findViewById(R.id.actvOrganization);

        // Кнопка "Пропустить" -> Идем на дашборд с пустым выбором
        view.findViewById(R.id.btnSkip).setOnClickListener(v -> goToDashboard());

        // Кнопка "Отправить"
        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            if (selectedOrganizationId != null) {
                sendRoleRequest(selectedOrganizationId);
            } else {
                Toast.makeText(getContext(), "Пожалуйста, выберите организацию", Toast.LENGTH_SHORT).show();
            }
        });

        // Загружаем список из сети
        loadOrganizations();
    }

    private void loadOrganizations() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getActiveOrganizations().enqueue(new Callback<List<ActiveOrganizationResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveOrganizationResponse>> call, Response<List<ActiveOrganizationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    organizationsList = response.body();

                    // Создаем адаптер для выпадающего списка
                    ArrayAdapter<ActiveOrganizationResponse> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            organizationsList
                    );

                    actvOrganization.setAdapter(adapter);

                    // Слушатель выбора элемента из списка
                    actvOrganization.setOnItemClickListener((parent, view, position, id) -> {
                        ActiveOrganizationResponse selectedOrg = (ActiveOrganizationResponse) parent.getItemAtPosition(position);
                        selectedOrganizationId = selectedOrg.getId(); // Запоминаем ID выбранной организации
                    });
                }
            }

            @Override
            public void onFailure(Call<List<ActiveOrganizationResponse>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки списка", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendRoleRequest(String orgId) {
        // Здесь ты делаешь вызов своего API (api/auth/request-role), передавая orgId.
        // Заглушка для примера:
        /*
        RoleRequestPayload payload = new RoleRequestPayload(userId, "local_admin", orgId);
        api.requestRole(payload).enqueue(new Callback<...>() { ... });
        */

        Toast.makeText(getContext(), "Заявка отправлена (ID: " + orgId + ")", Toast.LENGTH_SHORT).show();

        // После успешной отправки переходим на дашборд
        goToDashboard();
    }

    private void goToDashboard() {
        // Если мы пришли сюда из шторки (есть история экранов), просто закрываем этот экран
        if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        // Если это первый вход после логина, проверяем роль и кидаем на нужный дашборд
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String uiMode = prefs.getString("ui_mode", "student");

        androidx.fragment.app.Fragment targetFragment;
        if ("teacher".equals(uiMode)) {
            targetFragment = new TeacherDashboardFragment();
        } else {
            targetFragment = new LocalAdminDashboardFragment();
        }

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, targetFragment)
                .commit();
    }



}