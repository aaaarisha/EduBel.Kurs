package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.example.edubelkurs.models.OrganizationModel;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditOrganizationFragment extends Fragment {

    private OrganizationModel currentOrg;
    private List<String> userEmails = new ArrayList<>();
    private String selectedType = "private"; // По умолчанию

    private MaterialCardView cvBadgeBg;
    private TextView tvBadgeText;
    private ImageView ivBadgeArrow;
    private AutoCompleteTextView actvAdminEmail;

    public EditOrganizationFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_organization, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            currentOrg = (OrganizationModel) getArguments().getSerializable("organization");
        }

        if (currentOrg == null) {
            Toast.makeText(getContext(), "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        // Инициализация UI
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);
        TextInputEditText etOrgName = view.findViewById(R.id.etOrgName);
        TextInputEditText etOrgCity = view.findViewById(R.id.etOrgCity);
        TextInputEditText etOrgAddress = view.findViewById(R.id.etOrgAddress);
        actvAdminEmail = view.findViewById(R.id.actvAdminEmail);

        cvBadgeBg = view.findViewById(R.id.cvBadgeBg);
        tvBadgeText = view.findViewById(R.id.tvBadgeText);
        ivBadgeArrow = view.findViewById(R.id.ivBadgeArrow);

        MaterialButton btnUpdate = view.findViewById(R.id.btnUpdate);
        MaterialButton btnDelete = view.findViewById(R.id.btnDelete);

        // Заполнение полей
        if (etOrgName != null) etOrgName.setText(currentOrg.getName());
        if (etOrgCity != null) etOrgCity.setText(currentOrg.getCityName());
        if (etOrgAddress != null) etOrgAddress.setText(currentOrg.getAddress());
        if (actvAdminEmail != null) {
            actvAdminEmail.setText(currentOrg.getLocalAdminEmail() != null ? currentOrg.getLocalAdminEmail() : "");
        }

        // Устанавливаем начальный тип организации
        selectedType = currentOrg.getType() != null ? currentOrg.getType() : "private";
        updateBadgeUI();

        // Клик по бейджу для выбора типа (Popup Menu)
        cvBadgeBg.setOnClickListener(v -> showTypeMenu(v));

        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // КНОПКА ОБНОВИТЬ
        btnUpdate.setOnClickListener(v -> {
            String name = etOrgName.getText() != null ? etOrgName.getText().toString().trim() : "";
            String city = etOrgCity.getText() != null ? etOrgCity.getText().toString().trim() : "";
            String address = etOrgAddress.getText() != null ? etOrgAddress.getText().toString().trim() : "";
            String adminEmail = actvAdminEmail.getText() != null ? actvAdminEmail.getText().toString().trim() : "";

            if (name.isEmpty()) {
                etOrgName.setError("Введите название");
                return;
            }

            btnUpdate.setEnabled(false);
            com.example.edubelkurs.models.CreateOrgRequest request =
                    new com.example.edubelkurs.models.CreateOrgRequest(name, selectedType, city, address, adminEmail);

            EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
            api.updateOrganization(currentOrg.getId(), request).enqueue(new Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                    btnUpdate.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Обновлено успешно", Toast.LENGTH_SHORT).show();
                        requireActivity().getSupportFragmentManager().popBackStack(); // Возвращаемся в список
                    } else {
                        Toast.makeText(getContext(), "Ошибка обновления", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                    btnUpdate.setEnabled(true);
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // КНОПКА УДАЛИТЬ
        btnDelete.setOnClickListener(v -> {
            btnDelete.setEnabled(false);
            EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
            api.deleteOrganization(currentOrg.getId()).enqueue(new Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                    btnDelete.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Организация удалена", Toast.LENGTH_SHORT).show();
                        requireActivity().getSupportFragmentManager().popBackStack(); // Возвращаемся в список
                    } else {
                        Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                    btnDelete.setEnabled(true);
                    Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Загружаем список юзеров для поиска админа
        loadUsersForAutocomplete();
    }

    // Показываем меню выбора типа
    private void showTypeMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(getContext(), view);
        popupMenu.getMenu().add("Частная организация");
        popupMenu.getMenu().add("Государственная");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Частная организация")) {
                selectedType = "private";
            } else {
                selectedType = "public";
            }
            updateBadgeUI();
            return true;
        });
        popupMenu.show();
    }

    // Красим бейдж в зависимости от выбранного типа
    private void updateBadgeUI() {
        if ("private".equalsIgnoreCase(selectedType)) {
            tvBadgeText.setText("частная организация");
            tvBadgeText.setTextColor(Color.parseColor("#D97706")); // Оранжевый текст
            cvBadgeBg.setCardBackgroundColor(Color.parseColor("#FEF3C7")); // Светло-оранжевый фон
            ivBadgeArrow.setColorFilter(Color.parseColor("#D97706"));
        } else {
            tvBadgeText.setText("государственная");
            tvBadgeText.setTextColor(Color.parseColor("#2563EB")); // Синий текст
            cvBadgeBg.setCardBackgroundColor(Color.parseColor("#EFF6FF")); // Светло-синий фон
            ivBadgeArrow.setColorFilter(Color.parseColor("#2563EB"));
        }
    }

    // Загрузка юзеров для выпадающего списка
    private void loadUsersForAutocomplete() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        String currentRole = "super_admin"; // По умолчанию
        if (getActivity() instanceof GlobalAdminActivity) {
            currentRole = "global_admin";
        }

        api.getAllUsers(currentRole).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    userEmails.clear();
                    for (UserModel user : response.body()) {
                        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                            userEmails.add(user.getEmail());
                        }
                    }
                    if (getContext() != null && actvAdminEmail != null) {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                getContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                userEmails
                        );
                        actvAdminEmail.setAdapter(adapter);
                        actvAdminEmail.setThreshold(1);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {}
        });
    }
}