package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.UserModel;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class OrganizationMembersAdapter extends RecyclerView.Adapter<OrganizationMembersAdapter.MemberViewHolder> {

    private final List<UserModel> membersList;
    private final OnMemberDeleteListener deleteListener;

    public interface OnMemberDeleteListener {
        void onDeleteClick(UserModel member);
    }

    public OrganizationMembersAdapter(List<UserModel> membersList, OnMemberDeleteListener deleteListener) {
        this.membersList = membersList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_card, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        UserModel user = membersList.get(position);

        // ФИО
        String firstName = user.getFirstName() != null ? user.getFirstName() : "";
        String lastName = user.getLastName() != null ? user.getLastName() : "";
        String fullName = (lastName + " " + firstName).trim();
        holder.tvUserName.setText(fullName.isEmpty() ? "Имя не указано" : fullName);

        // Инициалы
        String initials = "";
        if (!firstName.isEmpty()) initials += firstName.substring(0, 1).toUpperCase();
        if (!lastName.isEmpty()) initials += lastName.substring(0, 1).toUpperCase();
        holder.tvInitials.setText(initials);

        // Email
        holder.tvUserEmail.setText(user.getEmail());

        // Роль и цвет бейджа
        String uiMode = user.getUiMode();
        if ("teacher".equals(uiMode)) {
            holder.tvUserRole.setText("ПРЕПОДАВАТЕЛЬ");
            holder.cardRoleBadge.setCardBackgroundColor(Color.parseColor("#F3E8FF")); // Фиолетовый
            holder.tvUserRole.setTextColor(Color.parseColor("#9333EA"));
        } else {
            holder.tvUserRole.setText("СТУДЕНТ");
            holder.cardRoleBadge.setCardBackgroundColor(Color.parseColor("#EFF6FF")); // Синий
            holder.tvUserRole.setTextColor(Color.parseColor("#2563EB"));
        }

        // Настраиваем видимость кнопок
        holder.btnEdit.setVisibility(View.GONE); // Скрываем карандаш (он нужен в реестре суперадмина)
        holder.btnDelete.setVisibility(View.VISIBLE); // Показываем корзину

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteClick(user);
        });
    }

    @Override
    public int getItemCount() {
        return membersList.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvUserName, tvUserEmail, tvUserRole;
        MaterialCardView cardRoleBadge, btnEdit;
        ImageButton btnDelete;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            cardRoleBadge = itemView.findViewById(R.id.cardRoleBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}