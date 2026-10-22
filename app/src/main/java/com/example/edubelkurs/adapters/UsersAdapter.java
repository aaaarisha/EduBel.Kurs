package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.UserModel;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private List<UserModel> usersList;
    private boolean isDeleteMode;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onActionClick(UserModel user);
    }

    public UsersAdapter(List<UserModel> usersList, boolean isDeleteMode, OnUserClickListener listener) {
        this.usersList = usersList;
        this.isDeleteMode = isDeleteMode;
        this.listener = listener;
    }

    public void setItems(List<UserModel> newUsersList) {
        this.usersList = newUsersList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_card, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserModel user = usersList.get(position);

        holder.tvUserName.setText(user.getFullName());
        holder.tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "Нет email");

        // 1. Генерация инициалов
        holder.tvInitials.setText(getInitials(user.getFirstName(), user.getLastName()));

        // 2. Раскраска бейджей и аватара в зависимости от роли
        // Получаем роли с сервера
        String globalRole = user.getRole() != null ? user.getRole().toLowerCase() : "";
        String uiMode = user.getUiMode() != null ? user.getUiMode().toLowerCase() : "";

        // МАГИЯ: Определяем, какую роль показывать на экране
        String displayRole = globalRole;
        if (globalRole.equals("user") || globalRole.isEmpty()) {
            displayRole = uiMode; // Если он обычный user, смотрим на его uiMode
        }

        // --- МАГИЯ КНОПОК (ПОКАЗЫВАЕМ НУЖНУЮ) ---
        if (isDeleteMode) {
            // Режим организации: показываем корзину, прячем карандаш
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.VISIBLE);

            // Клик вешаем на корзину
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onActionClick(user);
            });
        } else {
            // Режим общего списка юзеров: показываем карандаш, прячем корзину
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.GONE);

            // Клик вешаем на карандаш
            holder.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onActionClick(user);
            });
        }

        // Настраиваем текст и цвет в зависимости от финальной роли
        if (displayRole.equals("admin_level_2") || displayRole.equals("global_admin")) {
            holder.tvUserRole.setText("GLOBAL ADMIN");
            applyColors(holder, "#F3E8FF", "#9333EA"); // Фиолетовый

        } else if (displayRole.equals("local_admin") || displayRole.equals("admin_level_1")) {
            holder.tvUserRole.setText("LOCAL ADMIN");
            applyColors(holder, "#EFF6FF", "#3B82F6"); // Синий

        } else if (displayRole.equals("teacher")) {
            holder.tvUserRole.setText("ПРЕПОДАВАТЕЛЬ");
            applyColors(holder, "#FFF7ED", "#EA580C"); // Оранжевый

        } else {
            // Для student, user или если вообще пусто
            holder.tvUserRole.setText("СТУДЕНТ");
            applyColors(holder, "#F1F5F9", "#64748B"); // Серый
        }

        // 3. Клик по кнопке редактирования
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onActionClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return usersList == null ? 0 : usersList.size();
    }

    private void applyColors(UserViewHolder holder, String bgColor, String textColor) {
        holder.cardAvatar.setCardBackgroundColor(Color.parseColor(bgColor));
        holder.tvInitials.setTextColor(Color.parseColor(textColor));
        holder.cardRoleBadge.setCardBackgroundColor(Color.parseColor(bgColor));
        holder.tvUserRole.setTextColor(Color.parseColor(textColor));
    }

    private String getInitials(String firstName, String lastName) {
        String first = (firstName != null && !firstName.isEmpty()) ? String.valueOf(firstName.charAt(0)) : "";
        String last = (lastName != null && !lastName.isEmpty()) ? String.valueOf(lastName.charAt(0)) : "";
        return (last + first).toUpperCase();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvUserName, tvUserEmail, tvUserRole;
        MaterialCardView cardAvatar, cardRoleBadge;
        View btnEdit; // Твоя кнопка редактирования (карандаш)
        View btnDelete; // <-- ДОБАВИЛИ ТВОЮ КОРЗИНУ

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            cardAvatar = itemView.findViewById(R.id.cardAvatar);
            cardRoleBadge = itemView.findViewById(R.id.cardRoleBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete); // <-- НАХОДИМ ЕЁ ПО ID
        }
    }
}