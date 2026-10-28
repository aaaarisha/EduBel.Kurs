package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.PendingRequestModel;
import java.util.List;

public class RequestsCardAdapter extends RecyclerView.Adapter<RequestsCardAdapter.ViewHolder> {

    private List<PendingRequestModel> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onApproveClick(PendingRequestModel request);
        void onRejectClick(PendingRequestModel request);
    }

    public RequestsCardAdapter(List<PendingRequestModel> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    public List<PendingRequestModel> getRequests() {
        return requests;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Загружаем новый дизайн карточки
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_feed_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PendingRequestModel req = requests.get(position);

        // 1. Имя пользователя
        holder.tvUserName.setText(req.getFullName());

        // 2. Назначение (синий текст под именем)
        String roleText = req.getRequestedRole().equals("local_admin") ? "Локальный админ" : "Преподаватель";
        holder.tvUserPosition.setText("Назначение: " + roleText);

        // 3. Организация (в сером блоке)
        holder.tvOrganization.setText("В организацию: " + req.getOrganizationName());

        // 4. Должность и Email (в сером блоке)
        holder.tvPositionEmail.setText("Должность: " + req.getPosition() + " • Email: " + req.getEmail());

        // 5. Инициалы для кружочка
        String[] parts = req.getFullName().split(" ");
        String initials = "";
        if (parts.length > 0 && !parts[0].isEmpty()) initials += parts[0].substring(0, 1);
        if (parts.length > 1 && !parts[1].isEmpty()) initials += parts[1].substring(0, 1);
        holder.tvInitials.setText(initials.toUpperCase());

        // 6. Клики по кнопкам
        holder.btnApprove.setOnClickListener(v -> listener.onApproveClick(req));
        holder.btnReject.setOnClickListener(v -> listener.onRejectClick(req));
    }

    @Override
    public int getItemCount() {
        return requests != null ? requests.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        // Обновленные ID под новый XML
        TextView tvUserName, tvUserPosition, tvOrganization, tvPositionEmail, tvInitials;
        Button btnApprove, btnReject;

        ViewHolder(View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPosition = itemView.findViewById(R.id.tvUserPosition);
            tvOrganization = itemView.findViewById(R.id.tvOrganization);
            tvPositionEmail = itemView.findViewById(R.id.tvPositionEmail);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}