package com.example.edubelkurs;

import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.example.edubelkurs.adapters.LocalCoursesAdapter;
import com.example.edubelkurs.models.CourseResponse;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class LocalOrganisationCoursesFragment extends Fragment {

    // Списки для фильтрации
    private List<CourseResponse> allCourses = new ArrayList<>();
    private String currentSearchText = "";
    private String currentFilterCategory = "Все"; // Возможные значения: "Все", "Базовый", "Средний", "Продвинутый"

    // Элементы интерфейса
    private MaterialButton btnFilterAll, btnFilterBasic, btnFilterMedium, btnFilterAdvanced;
    private androidx.recyclerview.widget.RecyclerView rvCoursesList;
    private String orgName;
    private List<UserModel> allMembers = new ArrayList<>();
    private String currentMemberSearchText = "";
    private String currentMemberFilterRole = "Все"; // "Все", "Учителя", "Студенты"
    private androidx.recyclerview.widget.RecyclerView rvParticipantsList;



    public LocalOrganisationCoursesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_local_organisation_courses, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация элементов
        View layoutCourses = view.findViewById(R.id.layoutCoursesContent);
        View layoutParticipants = view.findViewById(R.id.layoutParticipantsContent);
        MaterialCardView tabCourses = view.findViewById(R.id.tabCourses);
        MaterialCardView tabParticipants = view.findViewById(R.id.tabParticipants);
        rvCoursesList = view.findViewById(R.id.rvCoursesList);



        View fabAddMember = view.findViewById(R.id.fabAddMember);
        // Настройка вкладок
        tabCourses.setOnClickListener(v -> {
            layoutCourses.setVisibility(View.VISIBLE);
            layoutParticipants.setVisibility(View.GONE);
            tabCourses.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            tabParticipants.setCardBackgroundColor(Color.TRANSPARENT);
            fabAddMember.setVisibility(View.VISIBLE); // Показываем кнопку на вкладке курсов
        });

        tabParticipants.setOnClickListener(v -> {
            layoutParticipants.setVisibility(View.VISIBLE);
            layoutCourses.setVisibility(View.GONE);
            tabParticipants.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            tabCourses.setCardBackgroundColor(Color.TRANSPARENT);
            fabAddMember.setVisibility(View.GONE); // Скрываем кнопку на вкладке участников
        });

        // Кнопка (+) для создания курса
        view.findViewById(R.id.fabAddMember).setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new CreateCourseFragment())
                    .addToBackStack(null)
                    .commit();
        });

        rvParticipantsList = view.findViewById(R.id.rvParticipantsList);

        // Настройка поиска участников (используем тот же EditText, но меняем логику в зависимости от активной вкладки)
        EditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString().trim().toLowerCase();
                if (layoutCourses.getVisibility() == View.VISIBLE) {
                    currentSearchText = text;
                    applyFilters();
                } else {
                    currentMemberSearchText = text;
                    applyMemberFilters();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Настройка чипов фильтрации участников
        com.google.android.material.chip.ChipGroup cgParticipantRoles = view.findViewById(R.id.cgParticipantRoles);
        cgParticipantRoles.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chipParticipantTeachers) {
                    currentMemberFilterRole = "Учителя";
                } else if (checkedId == R.id.chipParticipantStudents) {
                    currentMemberFilterRole = "Студенты";
                } else {
                    currentMemberFilterRole = "Все";
                }
                applyMemberFilters();
            }
        });

        // Инициализация поиска и фильтров
        setupSearch(view);
        setupFilters(view);
    }

    private void setupSearch(View view) {
        EditText etSearch = view.findViewById(R.id.etSearch);

    }

    private void setupFilters(View view) {
        btnFilterAll = view.findViewById(R.id.btnFilterCourseAll);
        btnFilterBasic = view.findViewById(R.id.btnFilterCourseBasic);
        btnFilterMedium = view.findViewById(R.id.btnFilterCourseMedium);
        btnFilterAdvanced = view.findViewById(R.id.btnFilterCourseAdvanced);

        View.OnClickListener filterClickListener = v -> {
            // Сброс визуального состояния всех кнопок
            resetFilterButtons();

            // Выделяем нажатую кнопку
            MaterialButton clickedBtn = (MaterialButton) v;
            clickedBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2563EB")));
            clickedBtn.setTextColor(Color.WHITE);
            clickedBtn.setStrokeWidth(0);

            // Сохраняем текущую категорию и применяем фильтр
            currentFilterCategory = clickedBtn.getText().toString();
            applyFilters();
        };

        btnFilterAll.setOnClickListener(filterClickListener);
        btnFilterBasic.setOnClickListener(filterClickListener);
        btnFilterMedium.setOnClickListener(filterClickListener);
        btnFilterAdvanced.setOnClickListener(filterClickListener);
    }

    private void resetFilterButtons() {
        MaterialButton[] buttons = {btnFilterAll, btnFilterBasic, btnFilterMedium, btnFilterAdvanced};
        for (MaterialButton btn : buttons) {
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT));
            btn.setTextColor(Color.parseColor("#475569"));
            btn.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#E2E8F0"))); // Или Color.parseColor("#E2E8F0") если нет ресурса
            btn.setStrokeWidth(3); // Около 1dp
        }
    }

    private void applyFilters() {
        List<CourseResponse> filteredList = new ArrayList<>();

        for (CourseResponse course : allCourses) {
            boolean matchesSearch = course.getTitle().toLowerCase().contains(currentSearchText);

            // Предполагается, что getCategoryName() возвращает "Базовый", "Средний" или "Продвинутый"
            boolean matchesCategory = currentFilterCategory.equals("Все") ||
                    (course.getCategoryName() != null && course.getCategoryName().equalsIgnoreCase(currentFilterCategory));

            if (matchesSearch && matchesCategory) {
                filteredList.add(course);
            }
        }

        updateAdapter(filteredList);
    }

    private void updateAdapter(List<CourseResponse> coursesToDisplay) {
        LocalCoursesAdapter adapter = new LocalCoursesAdapter(coursesToDisplay, orgName, course -> {
            CreateCourseFragment fragment = new CreateCourseFragment();
            Bundle args = new Bundle();
            args.putString("courseId", course.getId());
            args.putString("courseTitle", course.getTitle());
            args.putString("courseComplexity", course.getCategoryName());
            args.putString("courseStartDate", course.getStartDate());
            args.putString("courseEndDate", course.getEndDate());
            args.putString("courseTeacherName", course.getTeacherName());
            fragment.setArguments(args);

            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit();
        });
        rvCoursesList.setAdapter(adapter);
    }

    private void loadCourses(String orgId, String orgName) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);

        api.getOrganizationCourses(orgId).enqueue(new Callback<List<CourseResponse>>() {
            @Override
            public void onResponse(Call<List<CourseResponse>> call, Response<List<CourseResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allCourses = response.body();
                    applyFilters(); // Применяем текущие фильтры (при первой загрузке покажет все)
                }
            }

            @Override
            public void onFailure(Call<List<CourseResponse>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка загрузки курсов", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String orgId = prefs.getString("orgId", null);
        orgName = prefs.getString("orgName", null);

        if (orgId != null) {
            if (rvCoursesList != null) loadCourses(orgId, orgName);
            if (rvParticipantsList != null) loadMembers(orgId); // Загружаем участников
        }
    }

    private void loadMembers(String orgId) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationMembers(orgId).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allMembers.clear();
                    // Фильтруем локальных админов сразу при загрузке
                    for (UserModel user : response.body()) {
                        if (!"local_admin".equals(user.getUiMode())) {
                            allMembers.add(user);
                        }
                    }
                    applyMemberFilters();
                }
            }

            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка загрузки участников", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyMemberFilters() {
        List<UserModel> filteredList = new ArrayList<>();

        for (UserModel member : allMembers) {
            String fullName = (member.getFirstName() + " " + member.getLastName()).toLowerCase();
            String email = member.getEmail().toLowerCase();

            boolean matchesSearch = fullName.contains(currentMemberSearchText) || email.contains(currentMemberSearchText);

            boolean matchesRole = true;
            if (currentMemberFilterRole.equals("Учителя")) {
                matchesRole = "teacher".equals(member.getUiMode());
            } else if (currentMemberFilterRole.equals("Студенты")) {
                matchesRole = "student".equals(member.getUiMode());
            }

            if (matchesSearch && matchesRole) {
                filteredList.add(member);
            }
        }

        updateMembersAdapter(filteredList);
    }

    private void updateMembersAdapter(List<UserModel> membersToDisplay) {
        com.example.edubelkurs.adapters.OrganizationMembersAdapter adapter = new com.example.edubelkurs.adapters.OrganizationMembersAdapter(membersToDisplay, member -> {
            // Логика удаления участника
            new android.app.AlertDialog.Builder(getContext())
                    .setTitle("Удаление")
                    .setMessage("Вы уверены, что хотите удалить " + member.getFirstName() + " " + member.getLastName() + " из организации?")
                    .setPositiveButton("Удалить", (dialog, which) -> deleteMember(member.getId()))
                    .setNegativeButton("Отмена", null)
                    .show();
        });
        rvParticipantsList.setAdapter(adapter);
    }

    private void deleteMember(String userId) {
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE);
        String orgId = prefs.getString("orgId", null);

        if (orgId == null) return;

        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.removeOrganizationMember(orgId, userId).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    android.widget.Toast.makeText(getContext(), "Участник удален", android.widget.Toast.LENGTH_SHORT).show();
                    loadMembers(orgId); // Перезагружаем список
                } else {
                    android.widget.Toast.makeText(getContext(), "Ошибка удаления", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                android.widget.Toast.makeText(getContext(), "Ошибка сети", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }


}