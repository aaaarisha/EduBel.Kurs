package com.example.edubelkurs;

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
import java.util.ArrayList;
import java.util.List;

import com.example.edubelkurs.models.RoleRequestResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// === ИМПОРТЫ ДЛЯ RXJAVA 3 ===
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.TimeUnit;

public class ModerationQueueFragment extends Fragment {

    private RecyclerView rvModerationRequests;
    private TextView tvQueueCount;
    private ModerationRequestAdapter adapter;
    private List<ModerationRequestAdapter.RequestModel> requestList = new ArrayList<>();
    private EduBelApi api;

    private Disposable pollingDisposable; // Переменная для таймера

    public ModerationQueueFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_moderation_queue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvModerationRequests = view.findViewById(R.id.rvModerationRequests);
        tvQueueCount = view.findViewById(R.id.tvQueueCount);
        api = ApiClient.getClient().create(EduBelApi.class);

        View btnInviteHistory = view.findViewById(R.id.btnHistory);
        if (btnInviteHistory != null) {
            btnInviteHistory.setOnClickListener(v -> {
                InviteHistoryBottomSheet bottomSheet = new InviteHistoryBottomSheet();
                bottomSheet.show(getParentFragmentManager(), "InviteHistoryBottomSheet");
            });
        }

        rvModerationRequests.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ModerationRequestAdapter(requestList, new ModerationRequestAdapter.OnRequestActionListener() {
            @Override
            public void onSendInvite(ModerationRequestAdapter.RequestModel request, int position) {
                api.approveRequest(request.id).enqueue(new Callback<Object>() {
                    @Override
                    public void onResponse(Call<Object> call, Response<Object> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Инвайт-код сгенерирован и выдан!", Toast.LENGTH_SHORT).show();
                            removeRequest(position);
                        }
                    }
                    @Override
                    public void onFailure(Call<Object> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onReject(ModerationRequestAdapter.RequestModel request, int position) {
                api.rejectRequest(request.id).enqueue(new Callback<Object>() {
                    @Override
                    public void onResponse(Call<Object> call, Response<Object> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Заявка отклонена", Toast.LENGTH_SHORT).show();
                            removeRequest(position);
                        }
                    }
                    @Override
                    public void onFailure(Call<Object> call, Throwable t) {
                        Toast.makeText(getContext(), "Ошибка сети", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        rvModerationRequests.setAdapter(adapter);

        // Запускаем опрос сервера при открытии экрана
        startPolling();
    }

    // === ЛОГИКА ТАЙМЕРА ===
    private void startPolling() {
        pollingDisposable = Observable.interval(0, 5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(tick -> {
                    fetchRequestsFromServer(); // Дергаем заявки
                }, error -> {
                    // Игнорируем сбои таймера
                });
    }

    private void stopPolling() {
        if (pollingDisposable != null && !pollingDisposable.isDisposed()) {
            pollingDisposable.dispose();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPolling(); // Обязательно выключаем таймер при переходе на другие экраны
    }
    // ======================

    private void fetchRequestsFromServer() {
        api.getPendingRequests().enqueue(new Callback<List<RoleRequestResponse>>() {
            @Override
            public void onResponse(Call<List<RoleRequestResponse>> call, Response<List<RoleRequestResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ModerationRequestAdapter.RequestModel> newList = new ArrayList<>();
                    for (RoleRequestResponse r : response.body()) {
                        newList.add(new ModerationRequestAdapter.RequestModel(
                                r.getId(),
                                r.getUserName(),
                                r.getUserPosition() != null ? r.getUserPosition() : "Не указана",
                                r.getUserEmail(),
                                r.getRequestedRole()
                        ));
                    }

                    // Плавно подменяем списки и обновляем бейдж
                    requestList = newList;
                    adapter.setItems(requestList);
                    updateQueueCount();
                }
            }

            @Override
            public void onFailure(Call<List<RoleRequestResponse>> call, Throwable t) {
                // Тост убран, чтобы не мешать админу каждые 5 секунд при плохом интернете
            }
        });
    }

    private void removeRequest(int position) {
        adapter.removeItem(position);
        updateQueueCount();
    }

    private void updateQueueCount() {
        if (tvQueueCount != null) {
            tvQueueCount.setText(String.valueOf(requestList.size()));
        }
    }
}