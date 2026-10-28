package com.example.edubelkurs;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.UsersAdapter;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchUserAddToOrganizationFragment extends BottomSheetDialogFragment {

    private String orgId;
    private List<UserModel> allUsers = new ArrayList<>();
    private List<UserModel> filteredUsers = new ArrayList<>(); // Список для вывода на экран
    private UsersAdapter adapter;
    private EditText etSearch;
    private RecyclerView rvSearchResults;

    public SearchUserAddToOrganizationFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search_user_add_to_organization, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orgId = getArguments().getString("orgId");
        }

        View btnBack = view.findViewById(R.id.btnBack);
        etSearch = view.findViewById(R.id.etSearch);
        rvSearchResults = view.findViewById(R.id.rvSearchResults);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> dismiss());
        }

        // 1. НАСТРАИВАЕМ СПИСОК (RecyclerView)
        if (rvSearchResults != null) {
            rvSearchResults.setLayoutManager(new LinearLayoutManager(getContext()));

            // Передаем false, чтобы показывался карандашик. Клик по нему будет добавлять юзера.
            adapter = new UsersAdapter(filteredUsers, false, user -> {
                showAddConfirmation(user); // Показываем алерт "Are you sure?"
            });
            rvSearchResults.setAdapter(adapter);
        }

        // 2. ЗАГРУЖАЕМ ВСЕХ ЮЗЕРОВ
        loadAllUsers();

        // 3. ЖИВОЙ ПОИСК
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterUsers(s.toString().trim());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void loadAllUsers() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        String currentRole = "super_admin"; // По умолчанию
        if (getActivity() instanceof GlobalAdminActivity) {
            currentRole = "global_admin";
        }

        api.getAllUsers(currentRole).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allUsers.clear();
                    allUsers.addAll(response.body());
                }
            }
            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка загрузки базы пользователей", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Фильтрация списка при вводе
    private void filterUsers(String query) {
        filteredUsers.clear();

        // Если поле пустое, ничего не показываем (или можно показывать всех, убрав этот if)
        if (query.isEmpty()) {
            adapter.setItems(filteredUsers);
            return;
        }

        for (UserModel user : allUsers) {
            String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";
            String name = user.getFullName() != null ? user.getFullName().toLowerCase() : "";

            // Ищем по email или ФИО
            if (email.contains(query.toLowerCase()) || name.contains(query.toLowerCase())) {
                filteredUsers.add(user);
            }
        }

        // Обновляем список на экране
        if (adapter != null) {
            adapter.setItems(filteredUsers);
        }
    }

    // Алерт подтверждения добавления
    private void showAddConfirmation(UserModel user) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Добавление участника")
                .setMessage("Добавить пользователя " + user.getFullName() + " в эту организацию?")
                .setPositiveButton("Добавить", (dialog, which) -> {
                    // Передаем роль "teacher" по умолчанию
                    addMemberToOrg(user.getEmail(), "teacher");
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // POST запрос на сервер
    private void addMemberToOrg(String email, String role) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        Map<String, String> request = new HashMap<>();
        request.put("email", email);
        request.put("role", role);

        api.addOrganizationMember(orgId, request).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Участник успешно добавлен!", Toast.LENGTH_SHORT).show();
                    // Закрываем шторку после добавления
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Ошибка (возможно участник уже в организации)", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }
}