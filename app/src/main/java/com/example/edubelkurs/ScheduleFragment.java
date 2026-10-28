package com.example.edubelkurs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.adapters.ScheduleAdapter;
import com.example.edubelkurs.models.ScheduleResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;

import java.util.List;

public class ScheduleFragment extends Fragment {

    private String orgId;
    private RecyclerView rvScheduleList;

    public ScheduleFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_schedule, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        orgId = requireActivity().getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE).getString("orgId", null);
        rvScheduleList = view.findViewById(R.id.rvScheduleList);

        view.findViewById(R.id.fabAddLesson).setOnClickListener(v -> {
            DialogAddEventFragment bottomSheet = new DialogAddEventFragment();
            bottomSheet.show(getChildFragmentManager(), "AddEventBottomSheet");
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSchedules();
    }

    private void loadSchedules() {
        if (orgId == null) return;
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getSchedules(orgId).enqueue(new retrofit2.Callback<List<ScheduleResponse>>() {
            @Override
            public void onResponse(retrofit2.Call<List<ScheduleResponse>> call, retrofit2.Response<List<ScheduleResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ScheduleAdapter adapter = new ScheduleAdapter(response.body(), schedule -> deleteSchedule(schedule.getId()));
                    rvScheduleList.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(retrofit2.Call<List<ScheduleResponse>> call, Throwable t) {}
        });
    }

    private void deleteSchedule(String scheduleId) {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.deleteSchedule(orgId, scheduleId).enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.Map<String, String>> call, retrofit2.Response<java.util.Map<String, String>> response) {
                if (response.isSuccessful()) loadSchedules(); // Перезагружаем список
            }
            @Override
            public void onFailure(retrofit2.Call<java.util.Map<String, String>> call, Throwable t) {}
        });
    }
}