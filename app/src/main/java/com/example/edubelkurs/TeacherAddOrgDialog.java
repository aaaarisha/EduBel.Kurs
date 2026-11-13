package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TeacherAddOrgDialog extends DialogFragment {

    private AutoCompleteTextView actvOrganization;
    private String selectedOrganizationId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Переиспользуем тот же самый дизайн
        return inflater.inflate(R.layout.fragment_local_adm_first_screen, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            // Calculate 90% of screen width for a narrower, centered dialog
            android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
            getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int width = (int) (displayMetrics.widthPixels * 0.90);

            getDialog().getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        actvOrganization = view.findViewById(R.id.actvOrganization);

        // "Пропустить" теперь просто закрывает окно
        view.findViewById(R.id.btnSkip).setOnClickListener(v -> dismiss());

        view.findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            if (selectedOrganizationId != null) {
                // TODO: Здесь будет вызов API (как в LocalAdmFirstScreenFragment)
                Toast.makeText(getContext(), "Заявка успешно отправлена!", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                Toast.makeText(getContext(), "Выберите организацию", Toast.LENGTH_SHORT).show();
            }
        });

        loadOrganizations();
    }

    private void loadOrganizations() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getActiveOrganizations().enqueue(new Callback<List<ActiveOrganizationResponse>>() {
            @Override
            public void onResponse(Call<List<ActiveOrganizationResponse>> call, Response<List<ActiveOrganizationResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ArrayAdapter<ActiveOrganizationResponse> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_dropdown_item_1line,
                            response.body()
                    );
                    actvOrganization.setAdapter(adapter);
                    actvOrganization.setOnItemClickListener((parent, v, position, id) -> {
                        selectedOrganizationId = ((ActiveOrganizationResponse) parent.getItemAtPosition(position)).getId();
                    });
                }
            }
            @Override
            public void onFailure(Call<List<ActiveOrganizationResponse>> call, Throwable t) {}
        });
    }
}