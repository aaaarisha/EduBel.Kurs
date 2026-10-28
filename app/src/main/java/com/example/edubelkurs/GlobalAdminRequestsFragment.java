package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.RequestsCardAdapter;
import com.example.edubelkurs.models.PendingRequestModel;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GlobalAdminRequestsFragment extends Fragment {

    private RecyclerView rvRequests;
    private RequestsCardAdapter adapter;
    private TextView tvQueueCount; // Переменная для бейджа

    public GlobalAdminRequestsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_global_admin_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRequests = view.findViewById(R.id.rvFullRequestsList);
        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));

        // Инициализация счетчика
        tvQueueCount = view.findViewById(R.id.tvQueueCount);

        loadRequests();
    }

    private void loadRequests() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getLocalAdminRequests().enqueue(new Callback<List<PendingRequestModel>>() {
            @Override
            public void onResponse(Call<List<PendingRequestModel>> call, Response<List<PendingRequestModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PendingRequestModel> list = response.body();

                    // Обновляем цифру в синем кружке
                    if (tvQueueCount != null) {
                        tvQueueCount.setText(String.valueOf(list.size()));
                    }

                    adapter = new RequestsCardAdapter(list, new RequestsCardAdapter.OnRequestActionListener() {
                        @Override
                        public void onApproveClick(PendingRequestModel req) {
                            processRequest(req.getRequestId(), true);
                        }
                        @Override
                        public void onRejectClick(PendingRequestModel req) {
                            processRequest(req.getRequestId(), false);
                        }
                    });
                    rvRequests.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<PendingRequestModel>> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void processRequest(String requestId, boolean isApproved) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        Call<Void> call = isApproved ? api.approveLocalAdminRequest(requestId) : api.rejectLocalAdminRequest(requestId);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                Toast.makeText(getContext(), isApproved ? "Одобрено" : "Отклонено", Toast.LENGTH_SHORT).show();
                loadRequests(); // Перезагружаем список, счетчик обновится автоматически
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {}
        });
    }
}