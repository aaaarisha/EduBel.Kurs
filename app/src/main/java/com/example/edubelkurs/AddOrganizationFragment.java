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

import com.example.edubelkurs.models.CreateOrgRequest;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddOrganizationFragment extends BottomSheetDialogFragment {

    private TextInputEditText etOrgName, etOrgCity, etOrgAddress;
    private AutoCompleteTextView actvAdminEmail;
    private MaterialButton btnCreateOrg;

    private List<String> userEmails = new ArrayList<>();

    public AddOrganizationFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_organization, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация полей
        etOrgName = view.findViewById(R.id.etOrgName);
        etOrgCity = view.findViewById(R.id.etOrgCity);
        etOrgAddress = view.findViewById(R.id.etOrgAddress);
        actvAdminEmail = view.findViewById(R.id.actvAdminEmail);
        btnCreateOrg = view.findViewById(R.id.btnCreateOrg);

        // 1. Загружаем список email-ов для динамического поиска
        loadUsersForAutocomplete();

        // 2. Обработка нажатия на "Создать Организацию"
        btnCreateOrg.setOnClickListener(v -> createOrganization());
    }

    private void loadUsersForAutocomplete() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        // Заменили Map<String, String> на твой UserModel

        String currentRole = "super_admin"; // По умолчанию
        if (getActivity() instanceof GlobalAdminActivity) {
            currentRole = "global_admin";
        }

        api.getAllUsers(currentRole).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    userEmails.clear();
                    // Вытаскиваем email каждого пользователя через геттер
                    for (UserModel user : response.body()) {
                        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                            userEmails.add(user.getEmail());
                        }
                    }

                    // Настраиваем адаптер для выпадающего списка
                    if (getContext() != null) {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                getContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                userEmails
                        );
                        actvAdminEmail.setAdapter(adapter);
                        // Показывать подсказки уже после 1-го введенного символа
                        actvAdminEmail.setThreshold(1);
                    }
                }
            }

            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {
                // Если не загрузилось - ничего страшного, просто не будет подсказок
            }
        });
    }

    private void createOrganization() {
        String name = etOrgName.getText() != null ? etOrgName.getText().toString().trim() : "";
        String city = etOrgCity.getText() != null ? etOrgCity.getText().toString().trim() : "";
        String address = etOrgAddress.getText() != null ? etOrgAddress.getText().toString().trim() : "";
        String adminEmail = actvAdminEmail.getText() != null ? actvAdminEmail.getText().toString().trim() : "";

        // Валидация (название обязательно)
        if (name.isEmpty()) {
            etOrgName.setError("Введите название");
            return;
        }

        // По умолчанию пусть будет частная (можно добавить RadioButton или Dropdown позже, если нужно)
        String type = "private";

        // Формируем тело запроса
        CreateOrgRequest request = new CreateOrgRequest(name, type, city, address, adminEmail);

        // Отправляем на сервер
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        btnCreateOrg.setEnabled(false); // Блокируем кнопку от двойного клика

        api.createOrganization(request).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                btnCreateOrg.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Организация создана!", Toast.LENGTH_SHORT).show();
                    dismiss(); // Закрываем шторку

                    // TODO: Здесь можно добавить вызов обновления списка в родительском фрагменте
                } else {
                    Toast.makeText(getContext(), "Ошибка создания", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                btnCreateOrg.setEnabled(true);
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

}