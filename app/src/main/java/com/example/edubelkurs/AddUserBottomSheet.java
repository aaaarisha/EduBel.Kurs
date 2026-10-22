package com.example.edubelkurs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddUserBottomSheet extends BottomSheetDialogFragment {

    // (Здесь нужно найти все твои TextInputEditText по их ID из fragment_add_user.xml)
    private TextInputEditText etLastName, etFirstName, etMiddleName, etEmail, etPhone, etRegion, etCity, etPosition;
    private AutoCompleteTextView dropdownRole, dropdownOrganization;
    private MaterialButton btnAddUser;
    private String preselectedOrgId = null;
    private String preselectedOrgName = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_user, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Находим наши поля по ID, которые ты только что добавил в XML
        TextInputEditText etLastName = view.findViewById(R.id.etLastName);
        TextInputEditText etFirstName = view.findViewById(R.id.etFirstName);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);

        MaterialButton btnAddUser = view.findViewById(R.id.btnAddUser);

        // Ловим переданный ID организации
        if (getArguments() != null) {
            preselectedOrgId = getArguments().getString("orgId");
            preselectedOrgName = getArguments().getString("orgName");
        }

        // Теперь ID точно правильный!
        dropdownOrganization = view.findViewById(R.id.etOrganization);

        if (preselectedOrgId != null) {
            if (dropdownOrganization != null) {
                // Подставляем реальное имя организации
                dropdownOrganization.setText(preselectedOrgName != null ? preselectedOrgName : "", false);

                // Блокируем поле
                dropdownOrganization.setEnabled(false);
                dropdownOrganization.setFocusable(false);
                dropdownOrganization.setAlpha(0.6f);
            }
        }

        dropdownRole = view.findViewById(R.id.etRole);

        if (dropdownRole != null) {
            String[] roles = new String[]{"Студент", "Преподаватель", "Local Admin", "Global Admin"};

            android.widget.ArrayAdapter<String> roleAdapter = new android.widget.ArrayAdapter<>(
                    dropdownRole.getContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    roles
            );
            dropdownRole.setAdapter(roleAdapter);
        }

        btnAddUser.setOnClickListener(v -> {
            // Считываем текст из полей
            String firstName = etFirstName.getText() != null ? etFirstName.getText().toString().trim() : "";
            String lastName = etLastName.getText() != null ? etLastName.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

            // Защита: не отправляем запрос, если не ввели имя или почту
            if (firstName.isEmpty() || email.isEmpty()) {
                Toast.makeText(getContext(), "Заполните имя и email!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Упаковываем в модель
            UserModel newUser = new UserModel();
            // Убедись, что в UserModel есть эти сеттеры (setFirstName и т.д.)
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setEmail(email);
            // newUser.setRole("student"); // Раскомментируй, если хочешь пока жестко задать роль

            // Отправляем реальные данные на сервер
            sendUserToServer(newUser);

            // === НАСТРОЙКА ВЫПАДАЮЩЕГО СПИСКА РОЛЕЙ ===
            // Убедись, что ID совпадает с тем, что у тебя в XML экрана добавления (например, R.id.etRole)
            android.widget.AutoCompleteTextView dropdownRole = view.findViewById(R.id.etRole);



        });
    }

    private void sendUserToServer(UserModel user) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.createUser(user).enqueue(new Callback<UserModel>() {
            @Override
            public void onResponse(Call<UserModel> call, Response<UserModel> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Пользователь создан!", Toast.LENGTH_SHORT).show();
                    dismiss(); // Закрываем шторку

                    // Опционально: можно сказать родительскому фрагменту обновить список
                } else {
                    Toast.makeText(getContext(), "Ошибка создания", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserModel> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(d -> {
            View bottomSheet = ((BottomSheetDialog) d).findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.setBackgroundResource(android.R.color.transparent);
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);

                // Принудительно разворачиваем шторку на весь экран
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);

                // Задаем высоту шторки равной высоте экрана
                ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
                if (layoutParams != null) {
                    layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
                    bottomSheet.setLayoutParams(layoutParams);
                }
            }
        });
        return dialog;
    }
}