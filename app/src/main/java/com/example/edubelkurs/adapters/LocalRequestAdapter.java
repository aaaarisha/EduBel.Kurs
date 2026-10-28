package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import java.util.List;
import java.util.Map;

public class LocalRequestAdapter extends RecyclerView.Adapter<LocalRequestAdapter.RequestViewHolder> {

    public interface OnRequestActionListener {
        void onApproveClick(java.util.Map<String, String> req);
        void onRejectClick(java.util.Map<String, String> req);
    }

    private final OnRequestActionListener listener;

    // Временно используем List<Map<String, String>> или твою модель PendingRequestModel
    private List<Map<String, String>> requests;

    public LocalRequestAdapter(java.util.List<java.util.Map<String, String>> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_local_request_card, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Map<String, String> request = requests.get(position);

        String name = request.get("userName");
        holder.tvName.setText(name);

        // Генерация инициалов (Алексей Козлов -> АК)
        if (name != null && name.contains(" ")) {
            String[] parts = name.split(" ");
            holder.tvAvatarInitials.setText((parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase());
        }

        String role = "teacher".equals(request.get("requestedRole")) ? "Преподаватель" : "Администратор";
        holder.tvRole.setText("Назначение: " + role);
        holder.tvContactInfo.setText("Должность: " + role + " • Email: скрыт");

        // Находим кнопки и вешаем на них слушатель для передачи клика во фрагмент
        android.view.View btnApprove = holder.itemView.findViewById(R.id.btnApprove);
        android.view.View btnReject = holder.itemView.findViewById(R.id.btnReject);

        if (btnApprove != null) {
            btnApprove.setOnClickListener(v -> {
                if (listener != null) listener.onApproveClick(request);
            });
        }

        if (btnReject != null) {
            btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onRejectClick(request);
            });
        }
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public List<Map<String, String>> getRequests() {
        return requests;
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatarInitials, tvName, tvRole, tvOrgTarget, tvContactInfo;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatarInitials = itemView.findViewById(R.id.tvAvatarInitials);
            tvName = itemView.findViewById(R.id.tvName);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvOrgTarget = itemView.findViewById(R.id.tvOrgTarget);
            tvContactInfo = itemView.findViewById(R.id.tvContactInfo);
        }
    }
}