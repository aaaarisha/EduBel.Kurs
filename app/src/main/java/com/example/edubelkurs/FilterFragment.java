package com.example.edubelkurs;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilterFragment extends BottomSheetDialogFragment {

    // Интерфейс для передачи данных обратно в каталог
    public interface OnFiltersAppliedListener {
        void onFiltersApplied(String orgName, String date, boolean sortPopular, String status);
    }

    private OnFiltersAppliedListener listener;

    // Состояния фильтров
    private String selectedOrgName = "Все организации";
    private String selectedDate = null; // формат "yyyy-MM-dd"
    private boolean isSortPopular = true;
    private String selectedStatus = "ALL";

    // Элементы UI
    private TextView tvSelectedOrganization, tvSelectedDate;
    private MaterialCardView switchSortPopular, switchThumb;
    private ImageView ivRadioAll, ivRadioNotEnrolled, ivRadioEnrolled;

    public void setFilterData(String orgName, String date, boolean sortPopular, String status, OnFiltersAppliedListener listener) {
        this.selectedOrgName = orgName;
        this.selectedDate = date;
        this.isSortPopular = sortPopular;
        this.selectedStatus = status;
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_filter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSelectedOrganization = view.findViewById(R.id.tvSelectedOrganization);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        switchSortPopular = view.findViewById(R.id.switchSortPopular);
        switchThumb = view.findViewById(R.id.switchThumb);
        ivRadioAll = view.findViewById(R.id.ivRadioAll);
        ivRadioNotEnrolled = view.findViewById(R.id.ivRadioNotEnrolled);
        ivRadioEnrolled = view.findViewById(R.id.ivRadioEnrolled);

        // 1. Восстанавливаем сохраненное состояние
        tvSelectedOrganization.setText(selectedOrgName);
        if (selectedDate != null) {
            tvSelectedDate.setText(selectedDate);
            tvSelectedDate.setTextColor(Color.parseColor("#0F172A")); // Темный цвет для выбранной даты
        }
        updateSwitchUI();
        updateRadioUI();

        // 2. Выбор организации (Диалог со списком)
        view.findViewById(R.id.btnSelectOrganization).setOnClickListener(v -> loadAndShowOrganizations());

        // 3. Выбор даты (Material Date Picker)
        view.findViewById(R.id.btnSelectDate).setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Выберите дату начала")
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                selectedDate = sdf.format(new Date(selection));
                tvSelectedDate.setText(selectedDate);
                tvSelectedDate.setTextColor(Color.parseColor("#0F172A"));
            });
            datePicker.show(getParentFragmentManager(), "DATE_PICKER");
        });

        // 4. Свитч сортировки
        if (switchSortPopular != null) {
            switchSortPopular.setOnClickListener(v -> {
                isSortPopular = !isSortPopular;
                updateSwitchUI();
            });
        }

        // 5. Радиокнопки
        View.OnClickListener radioListener = v -> {
            if (v.getId() == R.id.rbStatusAll) selectedStatus = "ALL";
            else if (v.getId() == R.id.rbStatusNotEnrolled) selectedStatus = "NOT_ENROLLED";
            else if (v.getId() == R.id.rbStatusEnrolled) selectedStatus = "ENROLLED";
            updateRadioUI();
        };

        view.findViewById(R.id.rbStatusAll).setOnClickListener(radioListener);
        view.findViewById(R.id.rbStatusNotEnrolled).setOnClickListener(radioListener);
        view.findViewById(R.id.rbStatusEnrolled).setOnClickListener(radioListener);

        // 6. Кнопка применить
        view.findViewById(R.id.btnApplyFilters).setOnClickListener(v -> {
            if (listener != null) {
                listener.onFiltersApplied(selectedOrgName, selectedDate, isSortPopular, selectedStatus);
            }
            dismiss();
        });
    }

    private void loadAndShowOrganizations() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getActiveOrganizations().enqueue(new Callback<List<ActiveOrganizationResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveOrganizationResponse>> call, Response<List<ActiveOrganizationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ActiveOrganizationResponse> orgs = response.body();
                    List<String> orgNames = new ArrayList<>();
                    orgNames.add("Все организации");
                    for (ActiveOrganizationResponse org : orgs) {
                        orgNames.add(org.getName());
                    }

                    String[] namesArray = orgNames.toArray(new String[0]);
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Выберите организацию")
                            .setItems(namesArray, (dialog, which) -> {
                                selectedOrgName = namesArray[which];
                                tvSelectedOrganization.setText(selectedOrgName);
                            })
                            .show();
                }
            }

            @Override
            public void onFailure(Call<List<ActiveOrganizationResponse>> call, Throwable t) {
                Toast.makeText(getContext(), "Не удалось загрузить организации", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSwitchUI() {
        if (switchSortPopular == null || switchThumb == null) return;
        switchSortPopular.setCardBackgroundColor(isSortPopular ? Color.parseColor("#2563EB") : Color.parseColor("#E2E8F0"));
        android.widget.FrameLayout.LayoutParams params = (android.widget.FrameLayout.LayoutParams) switchThumb.getLayoutParams();
        params.gravity = isSortPopular ? (android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.END)
                : (android.view.Gravity.CENTER_VERTICAL | android.view.Gravity.START);
        params.setMarginEnd(isSortPopular ? dpToPx(3) : 0);
        params.setMarginStart(isSortPopular ? 0 : dpToPx(3));
        switchThumb.setLayoutParams(params);
    }

    private void updateRadioUI() {
        ivRadioAll.setImageResource(selectedStatus.equals("ALL") ? R.drawable.ic_radio_checked_example : R.drawable.ic_radio_unchecked_example);
        ivRadioNotEnrolled.setImageResource(selectedStatus.equals("NOT_ENROLLED") ? R.drawable.ic_radio_checked_example : R.drawable.ic_radio_unchecked_example);
        ivRadioEnrolled.setImageResource(selectedStatus.equals("ENROLLED") ? R.drawable.ic_radio_checked_example : R.drawable.ic_radio_unchecked_example);
    }

    private int dpToPx(int dp) {
        return Math.round((float) dp * getResources().getDisplayMetrics().density);
    }
}