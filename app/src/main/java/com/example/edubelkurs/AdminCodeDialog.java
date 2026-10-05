package com.example.edubelkurs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.WindowManager; // Обязательный импорт для флага
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AdminCodeDialog extends BottomSheetDialogFragment {

    private TextInputEditText etInviteCode;
    private MaterialButton btnSubmitRequest, btnCancel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Больше никаких хаков с фоном здесь, просто грузим макет
        return inflater.inflate(R.layout.fragment_admin_code_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etInviteCode = view.findViewById(R.id.etInviteCode);
        btnSubmitRequest = view.findViewById(R.id.btnSubmitRequest);
        btnCancel = view.findViewById(R.id.btnCancel);

        checkForApprovedCode();

        btnCancel.setOnClickListener(v -> dismiss()); // Теперь это будет работать!

        btnSubmitRequest.setOnClickListener(v -> {
            String code = etInviteCode.getText() != null ? etInviteCode.getText().toString().trim() : "";

            if (code.isEmpty()) {
                sendRequestToSuperAdmin();
            } else {
                activateAdminRights(code);
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);

        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;

            // Находим системный контейнер шторки
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                // 1. Убиваем белый фон, оставляем только твой прозрачный шейп из XML
                bottomSheet.setBackgroundResource(android.R.color.transparent);

                // 2. МАГИЯ ЗДЕСЬ: Возвращаем нормальное поведение шторки!
                // Заставляем её открываться полностью снизу и не застревать
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        });
        if (dialog.getWindow() != null) {
            dialog.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            );
        }
        return dialog;
    }

    // --- Методы логики ---

    private void checkForApprovedCode() {
        // Заглушка
    }

    private void sendRequestToSuperAdmin() {
        Toast.makeText(getContext(), "Заявка отправлена Супер-админу!", Toast.LENGTH_LONG).show();
        if (getActivity() != null) {
            getActivity().finish();
        }
        dismiss();
    }

    private void activateAdminRights(String code) {
        Toast.makeText(getContext(), "Код " + code + " активирован!", Toast.LENGTH_LONG).show();
        if (getActivity() != null) {
            getActivity().finish();
        }
        dismiss();
    }
}