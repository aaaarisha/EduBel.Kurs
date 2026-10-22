package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;

// ВАЖНО: Наследуемся от BottomSheetDialogFragment, чтобы выезжало снизу
public class AddMemberToOrganizationFragment extends BottomSheetDialogFragment {

    private String orgId;

    public AddMemberToOrganizationFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Убедись, что имя файла верстки указано правильно
        return inflater.inflate(R.layout.fragment_add_member_to_organization, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Получаем ID организации из предыдущего экрана
        if (getArguments() != null) {
            orgId = getArguments().getString("orgId");
        }

        MaterialCardView btnCreateNew = view.findViewById(R.id.btnCreateNew);
        MaterialCardView btnFindExisting = view.findViewById(R.id.btnFindExisting);

        // 1. ОПЦИЯ: Найти существующего (открываем нашу готовую шторку поиска)
        btnFindExisting.setOnClickListener(v -> {
            dismiss(); // Сначала закрываем текущую шторку

            // Открываем шторку поиска и передаем ей orgId
            SearchUserAddToOrganizationFragment searchFragment = new SearchUserAddToOrganizationFragment();
            Bundle bundle = new Bundle();
            bundle.putString("orgId", orgId);
            searchFragment.setArguments(bundle);
            searchFragment.show(getParentFragmentManager(), "SearchUserBottomSheet");
        });

        // 2. ОПЦИЯ: Создать нового
        btnCreateNew.setOnClickListener(v -> {
            dismiss(); // Сперва закрываем текущую шторку выбора

            // Создаем нашу шторку добавления пользователя
            AddUserBottomSheet addSheet = new AddUserBottomSheet();

            // Передаем orgId, чтобы привязать к организации
            Bundle bundle = new Bundle();
            bundle.putString("orgId", orgId);
            bundle.putString("orgName", getArguments().getString("orgName"));
            addSheet.setArguments(bundle);

            // Открываем как BottomSheet
            addSheet.show(getParentFragmentManager(), "AddUserBottomSheet");
        });
    }
}