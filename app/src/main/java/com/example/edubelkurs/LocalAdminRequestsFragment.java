package com.example.edubelkurs;

import android.content.Context;
import android.content.SharedPreferences;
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

import com.example.edubelkurs.adapters.LocalRequestAdapter;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocalAdminRequestsFragment extends Fragment {

    private RecyclerView rvRequests;
    private LocalRequestAdapter adapter;
    private TextView tvQueueCount;
    private String orgId;

    public LocalAdminRequestsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Переиспользуем готовую верстку списка заявок
        return inflater.inflate(R.layout.fragment_global_admin_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        orgId = prefs.getString("orgId", null);

        rvRequests = view.findViewById(R.id.rvFullRequestsList);
        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        tvQueueCount = view.findViewById(R.id.tvQueueCount);

        if (orgId != null) {
            loadRequests();
        }
    }

    private void loadRequests() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getOrganizationRequests(orgId).enqueue(new Callback<List<Map<String, String>>>() {
            @Override
            public void onResponse(Call<List<Map<String, String>>> call, Response<List<Map<String, String>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, String>> list = response.body();

                    if (tvQueueCount != null) tvQueueCount.setText(String.valueOf(list.size()));

                    adapter = new LocalRequestAdapter(list, new LocalRequestAdapter.OnRequestActionListener() {
                        @Override
                        public void onApproveClick(Map<String, String> req) {
                            processRequest(req.get("id"), true);
                        }
                        @Override
                        public void onRejectClick(Map<String, String> req) {
                            processRequest(req.get("id"), false);
                        }
                    });
                    rvRequests.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<Map<String, String>>> call, Throwable t) {}
        });
    }

    private void processRequest(String requestId, boolean isApproved) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        Call<Map<String, String>> call = isApproved ? api.approveTeacherRequest(orgId, requestId) : api.rejectTeacherRequest(orgId, requestId);

        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Toast.makeText(getContext(), isApproved ? "Одобрено" : "Отклонено", Toast.LENGTH_SHORT).show();
                loadRequests();
            }
            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {}
        });
    }
}