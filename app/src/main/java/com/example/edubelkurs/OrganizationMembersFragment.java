package com.example.edubelkurs;

import android.graphics.Color;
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
import android.widget.Toast;

import com.example.edubelkurs.adapters.UsersAdapter;
import com.example.edubelkurs.models.OrganizationModel;
import com.example.edubelkurs.models.UserModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrganizationMembersFragment extends Fragment {

    private OrganizationModel currentOrg;
    private RecyclerView rvMembers;
    private UsersAdapter adapter;
    private List<UserModel> membersList = new ArrayList<>();

    public OrganizationMembersFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_organization_members, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            currentOrg = (OrganizationModel) getArguments().getSerializable("organization");
        }

        if (currentOrg == null) {
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        // Инициализация шапки
        MaterialCardView btnBack = view.findViewById(R.id.btnBack);
        TextView tvOrgTitle = view.findViewById(R.id.tvOrgTitle);
        TextView tvOrgLogoText = view.findViewById(R.id.tvOrgLogoText);
        MaterialCardView cardOrgLogo = view.findViewById(R.id.cardOrgLogo);
        TextView tvMembersCount = view.findViewById(R.id.tvMembersCount);
        FloatingActionButton fabAddMember = view.findViewById(R.id.fabAddMember);

        // 1. Инициализация RecyclerView для списка участников
        rvMembers = view.findViewById(R.id.rvMembers);
        rvMembers.setLayoutManager(new LinearLayoutManager(getContext()));

        // 2. ИСПРАВЛЕННЫЙ АДАПТЕР: передаем пустой список первым аргументом!
        adapter = new UsersAdapter(new ArrayList<>(), true, user -> {
            // Тот самый "Are you sure?" диалог
            new android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Удаление участника")
                    .setMessage("Вы уверены, что хотите удалить пользователя " + user.getFullName() + " из организации?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        removeMember(user.getId());
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
        rvMembers.setAdapter(adapter);

        // Заполняем данные шапки
        tvOrgTitle.setText(currentOrg.getName());
        tvMembersCount.setText("Управление участниками (" + currentOrg.getParticipantsCount() + ")");
        tvOrgLogoText.setText(getInitials(currentOrg.getName()));

        int colorIndex = Math.abs(currentOrg.getName().hashCode()) % 3;
        String bgColor = colorIndex == 0 ? "#EFF6FF" : (colorIndex == 1 ? "#F3E8FF" : "#FFF7ED");
        String textColor = colorIndex == 0 ? "#2563EB" : (colorIndex == 1 ? "#9333EA" : "#EA580C");
        cardOrgLogo.setCardBackgroundColor(Color.parseColor(bgColor));
        tvOrgLogoText.setTextColor(Color.parseColor(textColor));

        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        fabAddMember.setOnClickListener(v -> {
            // Теперь открываем промежуточную шторку с выбором (Создать/Найти)
            AddMemberToOrganizationFragment optionsSheet = new AddMemberToOrganizationFragment();

            // Передаем ID текущей организации
            Bundle bundle = new Bundle();
            bundle.putString("orgId", currentOrg.getId());
            bundle.putString("orgName", currentOrg.getName());
            optionsSheet.setArguments(bundle);

            optionsSheet.show(getChildFragmentManager(), "AddMemberOptionsSheet");
        });

        // ЗАПУСКАЕМ ЗАГРУЗКУ УЧАСТНИКОВ
        loadMembers();
    }

    private void loadMembers() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationMembers(currentOrg.getId()).enqueue(new Callback<List<UserModel>>() {
            @Override
            public void onResponse(Call<List<UserModel>> call, Response<List<UserModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    membersList.clear();
                    membersList.addAll(response.body());
                    adapter.setItems(membersList); // Используем правильный метод setItems из твоего UsersAdapter
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки участников", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<UserModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void removeMember(String userId) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.removeOrganizationMember(currentOrg.getId(), userId).enqueue(new Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, String>> call, Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Участник удален", Toast.LENGTH_SHORT).show();
                    loadMembers(); // Обновляем список, чтобы карточка исчезла
                } else {
                    Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<java.util.Map<String, String>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "О";
        String cleanName = name.replaceAll("[^a-zA-Zа-яА-Я0-9\\s]", "").trim();
        String[] words = cleanName.split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) return "О";
        if (words.length == 1) return String.valueOf(words[0].charAt(0)).toUpperCase();
        return (String.valueOf(words[0].charAt(0)) + String.valueOf(words[1].charAt(0))).toUpperCase();
    }
}