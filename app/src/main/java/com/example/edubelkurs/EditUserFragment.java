package com.example.edubelkurs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class EditUserFragment extends Fragment {

    private UserModel currentUser;

    public EditUserFragment() {
        // Пустой конструктор
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_user, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Получаем данные пользователя из списка
        if (getArguments() != null) {
            currentUser = (UserModel) getArguments().getSerializable("USER_DATA");
        }

        // 2. Настраиваем кнопку "Назад"
        View btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        // 3. Находим поля ввода (проверь, чтобы ID совпадали с твоим XML)
        TextInputEditText etFirstName = view.findViewById(R.id.etName);
        TextInputEditText etLastName = view.findViewById(R.id.etLastName);
        TextInputEditText etPatronymic = view.findViewById(R.id.etPatronymic);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etRegPhone = view.findViewById(R.id.etRegPhone);
        TextInputEditText etRegion = view.findViewById(R.id.etRegion);
        TextInputEditText etCity = view.findViewById(R.id.etCity);
        TextInputEditText etPosition = view.findViewById(R.id.etPosition);
        android.widget.AutoCompleteTextView etOrg = view.findViewById(R.id.etOrg);


        MaterialButton btnUpdate = view.findViewById(R.id.btnUpdate);
        MaterialButton btnDelete = view.findViewById(R.id.btnDelete);

        // 4. Заполняем поля текущими данными юзера
        if (currentUser != null) {
            if (etFirstName != null) etFirstName.setText(currentUser.getFirstName());
            if (etLastName != null) etLastName.setText(currentUser.getLastName());
            if (etPatronymic != null) etPatronymic.setText(currentUser.getPatronymic());
            if (etEmail != null) etEmail.setText(currentUser.getEmail());
            if (etRegPhone != null) etRegPhone.setText(currentUser.getPhone());
            if (etRegion != null) etRegion.setText(currentUser.getRegion());
            if (etCity != null) etCity.setText(currentUser.getCity());
            if (etPosition != null) etPosition.setText(currentUser.getPosition());
            //if (etOrg != null) etOrg.setText(currentUser.getEmail());

        }

        // === НАСТРОЙКА ВЫПАДАЮЩЕГО СПИСКА РОЛЕЙ ===
        // Убедись, что ID совпадает с тем, что у тебя в XML (например, roleDropdown или autocompleteRole)
        android.widget.AutoCompleteTextView dropdownRole = view.findViewById(R.id.etRole);

        if (dropdownRole != null) {
            // Массив красивых названий ролей для UI
            String[] roles = new String[]{"Студент", "Преподаватель", "Local Admin", "Global Admin"};

            // Создаем адаптер
            android.widget.ArrayAdapter<String> roleAdapter = new android.widget.ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    roles
            );
            dropdownRole.setAdapter(roleAdapter);

            // Если мы редактируем юзера (а не создаем), подставляем его текущую роль
            if (currentUser != null && currentUser.getRole() != null) {
                String dbRole = currentUser.getRole();
                String displayRole = "Студент"; // по умолчанию

                // Превращаем системную роль из БД в красивую для списка
                if ("admin_level_2".equals(dbRole) || "global_admin".equals(dbRole)) {
                    displayRole = "Global Admin";
                } else if ("local_admin".equals(dbRole)) {
                    displayRole = "Local Admin";
                } else if ("teacher".equals(dbRole)) {
                    displayRole = "Преподаватель";
                }

                // false нужен, чтобы при программной установке текста список не выпадал сам по себе
                dropdownRole.setText(displayRole, false);

                // === ДОБАВЛЯЕМ ОБНОВЛЕНИЕ БЕЙДЖА ПОД АВАТАРОМ ===
                android.widget.TextView tvRoleBadge = view.findViewById(R.id.tvRoleBadge);
                if (tvRoleBadge != null) {
                    tvRoleBadge.setText(displayRole.toUpperCase()); // Делаем большими буквами
                }

            }
        }

        // === ГЕНЕРАЦИЯ ИНИЦИАЛОВ ДЛЯ АВАТАРА ===
        // Убедись, что ID текстового поля внутри кружочка правильный
        android.widget.TextView tvAvatarInitials = view.findViewById(R.id.icon);

        if (currentUser != null && tvAvatarInitials != null) {
            String firstLetter = (currentUser.getFirstName() != null && !currentUser.getFirstName().isEmpty())
                    ? currentUser.getFirstName().substring(0, 1).toUpperCase() : "";

            String lastLetter = (currentUser.getLastName() != null && !currentUser.getLastName().isEmpty())
                    ? currentUser.getLastName().substring(0, 1).toUpperCase() : "";

            tvAvatarInitials.setText(firstLetter + lastLetter);
        }

        // 5. Кнопка "Обновить"
        // 5. Кнопка "Обновить"
        if (btnUpdate != null) {
            btnUpdate.setOnClickListener(v -> {
                if (currentUser == null) return;

                // Считываем текстовые поля
                if (etFirstName != null) currentUser.setFirstName(etFirstName.getText().toString().trim());
                if (etLastName != null) currentUser.setLastName(etLastName.getText().toString().trim());
                if (etEmail != null) currentUser.setEmail(etEmail.getText().toString().trim());

                // === СЧИТЫВАЕМ И КОНВЕРТИРУЕМ РОЛЬ ИЗ ВЫПАДАЮЩЕГО СПИСКА ===
                if (dropdownRole != null) {
                    String selectedRoleText = dropdownRole.getText().toString();
                    String roleForDb = "student"; // Роль по умолчанию для БД

                    // Конвертируем красивый текст обратно в системный ключ для БД
                    if ("Global Admin".equals(selectedRoleText)) {
                        roleForDb = "admin_level_2";
                    } else if ("Local Admin".equals(selectedRoleText)) {
                        roleForDb = "local_admin";
                    } else if ("Преподаватель".equals(selectedRoleText)) {
                        roleForDb = "teacher";
                    } else if ("Студент".equals(selectedRoleText)) {
                        roleForDb = "student";
                    }

                    currentUser.setRole(roleForDb);
                }

                // Отправляем обновленный объект (теперь с новой ролью!) на сервер
                updateUserOnServer(currentUser);
            });
        }

        // 6. Кнопка "Удалить"
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                if (currentUser != null && currentUser.getId() != null) {
                    deleteUserFromServer(currentUser.getId());
                }
            });
        }
    }

    // --- МЕТОДЫ ДЛЯ СЕТИ ---

    private void updateUserOnServer(UserModel user) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.updateUser(user.getId(), user).enqueue(new retrofit2.Callback<UserModel>() {
            @Override
            public void onResponse(retrofit2.Call<UserModel> call, retrofit2.Response<UserModel> response) {
                if (response.isSuccessful()) {
                    android.widget.Toast.makeText(getContext(), "Данные обновлены!", android.widget.Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack(); // Возвращаемся к списку
                } else {
                    android.widget.Toast.makeText(getContext(), "Ошибка обновления", android.widget.Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(retrofit2.Call<UserModel> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка сети", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteUserFromServer(String userId) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.deleteUser(userId).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(retrofit2.Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    android.widget.Toast.makeText(getContext(), "Пользователь удален!", android.widget.Toast.LENGTH_SHORT).show();
                    getParentFragmentManager().popBackStack(); // Возвращаемся к списку
                } else {
                    android.widget.Toast.makeText(getContext(), "Ошибка удаления", android.widget.Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(retrofit2.Call<Void> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка сети", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }
}