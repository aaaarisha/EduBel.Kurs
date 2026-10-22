package com.example.edubelkurs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.edubelkurs.adapters.OrganizationsAdapter;
import com.example.edubelkurs.models.OrganizationModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class SuperAdminOrganizationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrganizationsAdapter adapter;
    private TextView tvTitleCount;
    private EditText etSearchOrg;

    // Кнопки фильтров
    private MaterialButton btnFilterAll, btnFilterPrivate, btnFilterPublic, btnFilterActive, btnFilterInactive;

    private List<OrganizationModel> fullOrgList = new ArrayList<>();
    private String currentSearchQuery = "";
    private String currentFilter = "Все"; // Строковое значение текущего фильтра

    public SuperAdminOrganizationsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_super_admin_organizations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerViewOrganizations);
        tvTitleCount = view.findViewById(R.id.tvTitle);
        etSearchOrg = view.findViewById(R.id.etSearchOrg);
        MaterialCardView btnAddOrg = view.findViewById(R.id.btnAddOrganization);

        // Находим кнопки
        btnFilterAll = view.findViewById(R.id.btnFilterAll);
        btnFilterPrivate = view.findViewById(R.id.btnFilterPrivate);
        btnFilterPublic = view.findViewById(R.id.btnFilterPublic);
        btnFilterActive = view.findViewById(R.id.btnFilterActive);
        btnFilterInactive = view.findViewById(R.id.btnFilterInactive);

        // Вешаем слушатели кликов на кнопки
        if (btnFilterAll != null) btnFilterAll.setOnClickListener(v -> setFilter("Все", btnFilterAll));
        if (btnFilterPrivate != null) btnFilterPrivate.setOnClickListener(v -> setFilter("Частные", btnFilterPrivate));
        if (btnFilterPublic != null) btnFilterPublic.setOnClickListener(v -> setFilter("Государственные", btnFilterPublic));
        if (btnFilterActive != null) btnFilterActive.setOnClickListener(v -> setFilter("Активные", btnFilterActive));
        if (btnFilterInactive != null) btnFilterInactive.setOnClickListener(v -> setFilter("Неактивные", btnFilterInactive));

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new OrganizationsAdapter(new OrganizationsAdapter.OnOrgClickListener() {
            @Override
            public void onEditClick(OrganizationModel org) {
                EditOrganizationFragment editFragment = new EditOrganizationFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable("organization", org);
                editFragment.setArguments(bundle);

                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, editFragment)
                        .addToBackStack(null)
                        .commit();
            }

            @Override
            public void onMembersClick(OrganizationModel org) {
                OrganizationMembersFragment membersFragment = new OrganizationMembersFragment();
                Bundle bundle = new Bundle();
                bundle.putSerializable("organization", org);
                membersFragment.setArguments(bundle);

                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, membersFragment) // Убедись, что ID контейнера правильный
                        .addToBackStack(null)
                        .commit();
            }
        });
        recyclerView.setAdapter(adapter);

        btnAddOrg.setOnClickListener(v -> {
            AddOrganizationFragment bottomSheet = new AddOrganizationFragment();
            bottomSheet.show(getChildFragmentManager(), "AddOrgBottomSheet");
        });

        etSearchOrg.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadOrganizations();
    }

    private void setFilter(String filterName, MaterialButton activeBtn) {
        currentFilter = filterName;
        setActiveFilterButton(activeBtn);
        applyFilters();
    }

    private void setActiveFilterButton(MaterialButton activeBtn) {
        MaterialButton[] allButtons = {btnFilterAll, btnFilterPrivate, btnFilterPublic, btnFilterActive, btnFilterInactive};

        for (MaterialButton btn : allButtons) {
            if (btn == null) continue;

            if (btn == activeBtn) {
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2563EB")));
                btn.setTextColor(android.graphics.Color.parseColor("#FFFFFF"));
                btn.setStrokeWidth(0);
            } else {
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFFFFF")));
                btn.setTextColor(android.graphics.Color.parseColor("#0F172A"));
                float density = getResources().getDisplayMetrics().density;
                btn.setStrokeWidth(Math.round(1 * density));
                btn.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#E2E8F0")));
            }
        }
    }

    private void loadOrganizations() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getAllOrganizations().enqueue(new retrofit2.Callback<List<OrganizationModel>>() {
            @Override
            public void onResponse(retrofit2.Call<List<OrganizationModel>> call, retrofit2.Response<List<OrganizationModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fullOrgList.clear();
                    fullOrgList.addAll(response.body());
                    applyFilters();
                } else {
                    Toast.makeText(getContext(), "Ошибка загрузки организаций", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<OrganizationModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        if (adapter == null) return;

        List<OrganizationModel> filteredList = new ArrayList<>();
        String query = currentSearchQuery.toLowerCase().trim();

        for (OrganizationModel org : fullOrgList) {
            boolean matchesSearch = true;
            boolean matchesFilter = true;

            if (!query.isEmpty()) {
                String name = org.getName() != null ? org.getName().toLowerCase() : "";
                if (!name.contains(query)) matchesSearch = false;
            }

            if (currentFilter.equals("Частные") && !"private".equalsIgnoreCase(org.getType())) {
                matchesFilter = false;
            } else if (currentFilter.equals("Государственные") && !"public".equalsIgnoreCase(org.getType())) {
                matchesFilter = false;
            } else if (currentFilter.equals("Активные") && !"active".equalsIgnoreCase(org.getStatus())) {
                matchesFilter = false;
            } else if (currentFilter.equals("Неактивные") && !"inactive".equalsIgnoreCase(org.getStatus())) {
                matchesFilter = false;
            }

            if (matchesSearch && matchesFilter) {
                filteredList.add(org);
            }
        }

        adapter.setItems(filteredList);
        if (tvTitleCount != null) tvTitleCount.setText(filteredList.size() + " организаций");
    }
}