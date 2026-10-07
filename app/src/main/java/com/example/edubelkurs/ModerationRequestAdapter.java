package com.example.edubelkurs;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class ModerationRequestAdapter extends RecyclerView.Adapter<ModerationRequestAdapter.ViewHolder> {

    // Модель данных под твой новый XML
    public static class RequestModel {
        String id;
        String name;
        String position; // Твоя добавленная должность
        String email;
        String requestedRole;

        public RequestModel(String id, String name, String position, String email, String requestedRole) {
            this.id = id;
            this.name = name;
            this.position = position;
            this.email = email;
            this.requestedRole = requestedRole;
        }
    }

    // Интерфейс для кликов по кнопкам
    public interface OnRequestActionListener {
        void onSendInvite(RequestModel request, int position);
        void onReject(RequestModel request, int position);
    }

    private List<RequestModel> requestList;
    private OnRequestActionListener listener;

    public ModerationRequestAdapter(List<RequestModel> requestList, OnRequestActionListener listener) {
        this.requestList = requestList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_moderation_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RequestModel request = requestList.get(position);

        holder.tvUserName.setText(request.name);
        holder.tvUserPosition.setText("Должность: " + request.position);
        holder.tvUserEmail.setText(request.email);
        holder.tvUserRole.setText("Запрос: " + request.requestedRole);

        // Автоматически вычисляем инициалы
        holder.tvInitials.setText(getInitials(request.name));

        // Обработка кнопок
        holder.btnSendInvite.setOnClickListener(v -> {
            if (listener != null) listener.onSendInvite(request, position);
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) listener.onReject(request, position);
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }
    // Добавь этот метод в свой адаптер заявок (например, RequestsAdapter)
    public void setItems(List<RequestModel> newRequestList) {
        this.requestList = newRequestList;
        notifyDataSetChanged();
    }
    // Удаление карточки с анимацией
    public void removeItem(int position) {
        requestList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, requestList.size());
    }

    // Маленький хелпер для инициалов ("Олег Тиньков" -> "ОТ")
    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        String[] words = name.trim().split("\\s+");
        if (words.length == 1) return String.valueOf(words[0].charAt(0)).toUpperCase();
        return (String.valueOf(words[0].charAt(0)) + words[1].charAt(0)).toUpperCase();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvUserName, tvUserPosition, tvUserEmail, tvUserRole;
        MaterialButton btnSendInvite, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPosition = itemView.findViewById(R.id.tvUserPosition);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            btnSendInvite = itemView.findViewById(R.id.btnSendInvite);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}