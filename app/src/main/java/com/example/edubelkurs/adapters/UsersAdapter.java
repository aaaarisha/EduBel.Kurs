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
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onEditClick(UserModel user);
    }

    public UsersAdapter(List<UserModel> usersList, OnUserClickListener listener) {
        this.usersList = usersList;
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
        String role = user.getRole() != null ? user.getRole().toLowerCase() : "";
        holder.tvUserRole.setText(role.toUpperCase());

        // Получаем роль с сервера (например, "admin_level_2")

        // Настраиваем текст и цвет в зависимости от серверного названия
        if (role.equals("admin_level_2")) {
            holder.tvUserRole.setText("GLOBAL ADMIN");
            applyColors(holder, "#F3E8FF", "#9333EA"); // Фиолетовый

        } else if (role.equals("admin_level_1")) {
            holder.tvUserRole.setText("LOCAL ADMIN");
            applyColors(holder, "#EFF6FF", "#3B82F6"); // Синий

        } else if (role.equals("teacher")) {
            holder.tvUserRole.setText("ПРЕПОДАВАТЕЛЬ"); // или TEACHER
            applyColors(holder, "#FFF7ED", "#EA580C"); // Оранжевый

        } else if (role.equals("student") || role.equals("user")) {
            holder.tvUserRole.setText("СТУДЕНТ");
            applyColors(holder, "#F1F5F9", "#64748B"); // Серый

        } else {
            // Если роль вообще пустая или неизвестная
            holder.tvUserRole.setText("БЕЗ РОЛИ");
            applyColors(holder, "#FEE2E2", "#EF4444"); // Красный
        }

        // 3. Клик по кнопке редактирования
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(user);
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
        MaterialCardView cardAvatar, cardRoleBadge, btnEdit;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            cardAvatar = itemView.findViewById(R.id.cardAvatar);
            cardRoleBadge = itemView.findViewById(R.id.cardRoleBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}