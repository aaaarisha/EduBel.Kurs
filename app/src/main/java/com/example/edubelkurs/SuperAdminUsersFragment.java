package com.example.edubelkurs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.edubelkurs.adapters.UsersAdapter;
import com.example.edubelkurs.models.UserModel;
import com.google.android.material.button.MaterialButton;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.concurrent.TimeUnit;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminUsersFragment extends Fragment {

    private RecyclerView rvUsers;
    private TextView tvUsersCount;
    private MaterialButton btnAddUser;
    private UsersAdapter adapter;

    private List<UserModel> fullUserList = new ArrayList<>();
    private String currentSearchQuery = "";
    private String currentRoleFilter = "Все"; // "Все", "Global Admins", "Local Admins"
    // НОВЫЕ ПЕРЕМЕННЫЕ ДЛЯ RXJAVA
    private PublishSubject<String> searchSubject = PublishSubject.create();
    private Disposable searchDisposable;
    private MaterialButton btnFilterAll, btnFilterGlobal, btnFilterLocal, btnFilterTeachers, btnFilterStudents;

    public SuperAdminUsersFragment() {
        // Пустой конструктор обязателен
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_super_admin_users, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ВОЗВРАЩАЕМ ПОТЕРЯННЫЕ СТРОКИ
        rvUsers = view.findViewById(R.id.rvUsers);
        tvUsersCount = view.findViewById(R.id.tvUsersCount);
        btnAddUser = view.findViewById(R.id.btnAddUser);

        // Находим кнопки
        btnFilterAll = view.findViewById(R.id.btnFilterAll);
        btnFilterGlobal = view.findViewById(R.id.btnFilterGlobal);
        btnFilterLocal = view.findViewById(R.id.btnFilterLocal);
        btnFilterTeachers = view.findViewById(R.id.btnFilterTeachers);
        btnFilterStudents = view.findViewById(R.id.btnFilterStudents);

        View chipGlobalAdmins = view.findViewById(R.id.btnFilterGlobal);

        if (getActivity() instanceof GlobalAdminActivity) {
            if (chipGlobalAdmins != null) {
                chipGlobalAdmins.setVisibility(View.GONE);
            }
        }

        // Вешаем слушатели кликов
        if (btnFilterAll != null) btnFilterAll.setOnClickListener(v -> {
            currentRoleFilter = "Все";
            setActiveFilterButton(btnFilterAll); // Двигаем синий фон
            applyFilters();
        });

        if (btnFilterGlobal != null) btnFilterGlobal.setOnClickListener(v -> {
            currentRoleFilter = "Global Admins";
            setActiveFilterButton(btnFilterGlobal);
            applyFilters();
        });

        if (btnFilterLocal != null) btnFilterLocal.setOnClickListener(v -> {
            currentRoleFilter = "Local Admins";
            setActiveFilterButton(btnFilterLocal);
            applyFilters();
        });

        if (btnFilterTeachers != null) btnFilterTeachers.setOnClickListener(v -> {
            currentRoleFilter = "Преподаватели";
            setActiveFilterButton(btnFilterTeachers);
            applyFilters();
        });

        if (btnFilterStudents != null) btnFilterStudents.setOnClickListener(v -> {
            currentRoleFilter = "Студенты";
            setActiveFilterButton(btnFilterStudents);
            applyFilters();
        });

        // Устанавливаем кнопку "Все" активной по умолчанию при старте
        setActiveFilterButton(btnFilterAll);

        rvUsers.setLayoutManager(new LinearLayoutManager(getContext()));

        // Инициализируем адаптер и слушаем клик по кнопке "Редактировать"
        adapter = new UsersAdapter(new ArrayList<>(),false, user -> {
            EditUserFragment editFragment = new EditUserFragment();

            // Упаковываем данные выбранного юзера, чтобы передать на следующий экран
            Bundle args = new Bundle();
            args.putSerializable("USER_DATA", user);
            editFragment.setArguments(args);

            // Открываем экран редактирования (замени R.id.fragment_container на ID твоего главного контейнера)
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, editFragment)
                    .addToBackStack(null)
                    .commit();
        });

        rvUsers.setAdapter(adapter);

        // Клик по синей кнопке "+ Добавить"
        btnAddUser.setOnClickListener(v -> {
            AddUserBottomSheet bottomSheet = new AddUserBottomSheet();
            bottomSheet.show(getChildFragmentManager(), "AddUserBottomSheet");
        });

        // Находим строку поиска (замени R.id.etSearch на свой ID)
        android.widget.EditText etSearch = view.findViewById(R.id.etSearch); // Убедись, что ID твой

        if (etSearch != null) {
            // 1. Отправляем вводимый текст в Rx-поток
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchSubject.onNext(s.toString()); // Передаем текст в RxJava
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });

            // 2. Настраиваем реактивную цепочку
            searchDisposable = searchSubject
                    .debounce(300, TimeUnit.MILLISECONDS) // Ждем 300мс после ввода последней буквы
                    .distinctUntilChanged() // Игнорируем, если текст такой же, как был
                    .observeOn(AndroidSchedulers.mainThread()) // Возвращаемся в главный UI-поток
                    .subscribe(query -> {
                        // Этот код сработает, когда пользователь сделал паузу в печати
                        android.widget.Toast.makeText(getContext(), "Ищем: " + query, android.widget.Toast.LENGTH_SHORT).show();
                        currentSearchQuery = query;
                        applyFilters();
                    }, throwable -> {
                        throwable.printStackTrace();
                    });
        }

        loadUsers();
    }

    private void loadUsers() {
        com.example.edubelkurs.network.EduBelApi api = com.example.edubelkurs.network.ApiClient.getClient().create(com.example.edubelkurs.network.EduBelApi.class);

        String currentRole = "super_admin"; // По умолчанию
        if (getActivity() instanceof GlobalAdminActivity) {
            currentRole = "global_admin";
        }

        api.getAllUsers(currentRole).enqueue(new retrofit2.Callback<List<UserModel>>() {
            @Override
            public void onResponse(retrofit2.Call<List<UserModel>> call, retrofit2.Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<UserModel> allUsers = response.body();

                    // 1. ОЧИЩАЕМ глобальный список перед новым заполнением
                    fullUserList.clear();

                    // 2. ЗАПОЛНЯЕМ его всеми юзерами, кроме суперадмина
                    for (UserModel user : allUsers) {
                        if (!"super_admin".equals(user.getRole())) {
                            fullUserList.add(user);
                        }
                    }

                    // 3. Запускаем фильтрацию (она сама обновит адаптер и счетчик)
                    applyFilters();
                } else {
                    android.widget.Toast.makeText(getContext(), "Ошибка загрузки пользователей", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<UserModel>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        if (adapter == null) return;

        List<UserModel> filteredList = new ArrayList<>();
        String query = currentSearchQuery.toLowerCase().trim();

        for (UserModel user : fullUserList) {
            // --- 1. Проверяем роль ---
            boolean matchesRole = true;

            String globalRole = user.getRole() != null ? user.getRole().toLowerCase() : "";
            String uiMode = user.getUiMode() != null ? user.getUiMode().toLowerCase() : "";

            // Вычисляем фактическую роль точно так же, как в адаптере
            String actualRole = globalRole;
            if (globalRole.equals("user") || globalRole.isEmpty()) {
                actualRole = uiMode;
            }

            // Теперь фильтруем по ACTUAL ROLE, а не по базе
            if (currentRoleFilter.equals("Global Admins") && !("global_admin".equals(actualRole) || "admin_level_2".equals(actualRole))) {
                matchesRole = false;
            } else if (currentRoleFilter.equals("Local Admins") && !("local_admin".equals(actualRole) || "admin_level_1".equals(actualRole))) {
                matchesRole = false;
            } else if (currentRoleFilter.equals("Преподаватели") && !"teacher".equals(actualRole)) {
                matchesRole = false;
            } else if (currentRoleFilter.equals("Студенты") && !("student".equals(actualRole) || "user".equals(actualRole))) {
                matchesRole = false;
            }

            // --- 2. Проверяем поиск по тексту ---
            boolean matchesSearch = true;
            if (!query.isEmpty()) {
                String fName = user.getFirstName() != null ? user.getFirstName().toLowerCase() : "";
                String lName = user.getLastName() != null ? user.getLastName().toLowerCase() : "";
                String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";

                // Если строка поиска не найдена ни в имени, ни в фамилии, ни в почте
                if (!fName.contains(query) && !lName.contains(query) && !email.contains(query)) {
                    matchesSearch = false;
                }
            }

            // Если юзер подходит и по роли, и по тексту — добавляем
            if (matchesRole && matchesSearch) {
                filteredList.add(user);
            }
        }

        // Обновляем список на экране
        adapter.setItems(filteredList);
        if (tvUsersCount != null) {
            tvUsersCount.setText(filteredList.size() + " юзеров");
        }
    }

    private void setActiveFilterButton(MaterialButton activeBtn) {
        MaterialButton[] allButtons = {btnFilterAll, btnFilterGlobal, btnFilterLocal, btnFilterTeachers, btnFilterStudents};

        for (MaterialButton btn : allButtons) {
            if (btn == null) continue;

            if (btn == activeBtn) {
                // Активная кнопка: синий фон, белый текст, убираем серую обводку
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2563EB")));
                btn.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
                btn.setStrokeWidth(0);
            } else {
                // Неактивная кнопка: БЕЛЫЙ фон, темный текст, серая обводка
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFFFFF"))); // <-- ИЗМЕНЕНИЕ ЗДЕСЬ
                btn.setTextColor(android.graphics.Color.parseColor("#0F172A"));

                // Возвращаем обводку (примерно 1dp)
                float density = getResources().getDisplayMetrics().density;
                btn.setStrokeWidth(Math.round(1 * density));
                btn.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E2E8F0")));
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Убиваем подписку RxJava при выходе с экрана
        if (searchDisposable != null && !searchDisposable.isDisposed()) {
            searchDisposable.dispose();
        }
    }

}