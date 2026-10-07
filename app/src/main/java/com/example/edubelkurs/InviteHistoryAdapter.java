package com.example.edubelkurs;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.models.InviteCodeHistoryResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class InviteHistoryAdapter extends RecyclerView.Adapter<InviteHistoryAdapter.ViewHolder> {

    private List<InviteCodeHistoryResponse> historyList;

    public InviteHistoryAdapter(List<InviteCodeHistoryResponse> historyList) {
        this.historyList = historyList;
    }

    public void setItems(List<InviteCodeHistoryResponse> newHistoryList) {
        this.historyList = newHistoryList;
        notifyDataSetChanged(); // Говорим списку, что данные изменились
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_invite_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InviteCodeHistoryResponse item = historyList.get(position);

        // Базовые данные
        holder.tvCode.setText(item.getCode());
        holder.tvSender.setText("Отправитель: " + item.getSenderName());
        holder.tvDate.setText("Создан: " + item.getCreatedAt());

        // Логика раскраски бейджей по твоим комментариям из XML
        if ("available".equals(item.getStatus())) {
            // Зеленый бейдж (Доступен)
            holder.cardBadge.setCardBackgroundColor(Color.parseColor("#DCFCE7"));
            holder.tvBadgeText.setTextColor(Color.parseColor("#16A34A"));
            holder.tvBadgeText.setText("ДОСТУПЕН");

            holder.tvRecipient.setText("Получатель: Ожидает активации...");
            holder.tvRecipient.setTextColor(Color.parseColor("#94A3B8"));
            holder.tvRecipient.setTypeface(null, Typeface.NORMAL);
        } else {
            // Серый бейдж (Использован)
            holder.cardBadge.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvBadgeText.setTextColor(Color.parseColor("#64748B"));
            holder.tvBadgeText.setText("ИСПОЛЬЗОВАН");

            String receiver = item.getReceiverName() != null ? item.getReceiverName() : "Неизвестно";
            holder.tvRecipient.setText("Получатель: " + receiver);
            holder.tvRecipient.setTextColor(Color.parseColor("#0F172A"));
            holder.tvRecipient.setTypeface(null, Typeface.BOLD);
        }
    }

    @Override
    public int getItemCount() {
        return historyList == null ? 0 : historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvBadgeText, tvSender, tvRecipient, tvDate;
        MaterialCardView cardBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Привязано строго к твоим ID из XML
            tvCode = itemView.findViewById(R.id.tvCode);
            cardBadge = itemView.findViewById(R.id.cardBadge);
            tvBadgeText = itemView.findViewById(R.id.tvBadgeText);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvRecipient = itemView.findViewById(R.id.tvRecipient);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}