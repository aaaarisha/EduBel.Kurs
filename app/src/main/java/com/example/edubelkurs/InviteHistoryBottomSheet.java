package com.example.edubelkurs;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.models.InviteCodeHistoryResponse;
import com.example.edubelkurs.network.ApiClient;
import com.example.edubelkurs.network.EduBelApi;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

// === ИМПОРТЫ ДЛЯ RXJAVA 3 ===
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InviteHistoryBottomSheet extends BottomSheetDialogFragment {

    private RecyclerView rvInviteHistory;
    private View btnClose;

    private InviteHistoryAdapter adapter; // Вынесли адаптер на уровень класса
    private Disposable pollingDisposable; // Переменная для таймера

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_invite_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvInviteHistory = view.findViewById(R.id.rvInviteHistory);
        btnClose = view.findViewById(R.id.btnClose);

        rvInviteHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        // Сразу создаем пустой адаптер и привязываем его к списку
        adapter = new InviteHistoryAdapter(new ArrayList<>());
        rvInviteHistory.setAdapter(adapter);

        btnClose.setOnClickListener(v -> dismiss());

        // Запускаем опрос при открытии шторки
        startPolling();
    }

    // === ЛОГИКА ТАЙМЕРА ===
    private void startPolling() {
        pollingDisposable = Observable.interval(0, 5, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(tick -> {
                    loadHistory(); // Дергаем сервер
                }, error -> {
                    // Игнорируем ошибки таймера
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
        stopPolling(); // Обязательно глушим таймер при закрытии шторки!
    }
    // =====================

    private void loadHistory() {
        EduBelApi api = ApiClient.getClient().create(EduBelApi.class);
        api.getInviteCodesHistory().enqueue(new Callback<List<InviteCodeHistoryResponse>>() {
            @Override
            public void onResponse(Call<List<InviteCodeHistoryResponse>> call, Response<List<InviteCodeHistoryResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Обновляем данные в УЖЕ СУЩЕСТВУЮЩЕМ адаптере
                    adapter.setItems(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<InviteCodeHistoryResponse>> call, Throwable t) {
                // Если нет интернета — ничего не делаем, чтобы не спамить тостами каждые 5 секунд
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);

        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                bottomSheet.setBackgroundResource(android.R.color.transparent);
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
}