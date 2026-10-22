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
import com.example.edubelkurs.models.OrganizationModel;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class OrganizationsAdapter extends RecyclerView.Adapter<OrganizationsAdapter.OrgViewHolder> {

    private List<OrganizationModel> orgList = new ArrayList<>();
    private OnOrgClickListener listener;

    public interface OnOrgClickListener {
        void onEditClick(OrganizationModel org);
        void onMembersClick(OrganizationModel org);
    }

    public OrganizationsAdapter(OnOrgClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<OrganizationModel> newOrgs) {
        this.orgList = newOrgs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Убедись, что название XML файла карточки указано верно
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_organization_card, parent, false);
        return new OrgViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrgViewHolder holder, int position) {
        OrganizationModel org = orgList.get(position);

        holder.tvOrgName.setText(org.getName());
        holder.tvOrgAddress.setText(org.getAddress() != null ? org.getAddress() : "Адрес не указан");
        holder.tvParticipantsCount.setText(org.getParticipantsCount() + " участников");

        // Если есть локальный админ — пишем его, если нет — "Не назначен"
        if (org.getLocalAdminEmail() != null && !org.getLocalAdminEmail().isEmpty()) {
            holder.tvOrgAdmin.setText("Админ: " + org.getLocalAdminEmail());
        } else {
            holder.tvOrgAdmin.setText("Админ: Не назначен");
        }

        // Кружочек с инициалами
        holder.tvAvatarText.setText(getInitials(org.getName()));

        // --- ЛОГИКА ТИПА И СТАТУСА ---
        // Кружочек с инициалами
        holder.tvAvatarText.setText(getInitials(org.getName()));

        // --- 1. ВОЗВРАЩАЕМ 100% ЯРКОСТЬ ВСЕМ (никакой серости) ---
        holder.innerContainer.setAlpha(1.0f);

        // --- 2. ГЕНЕРИРУЕМ ЦВЕТ АВАТАРКИ ДЛЯ ВСЕХ ---
        int colorIndex = Math.abs(org.getName().hashCode()) % 3;
        String bgColor, textColor;
        if (colorIndex == 0) {
            bgColor = "#EFF6FF"; textColor = "#2563EB"; // Синий
        } else if (colorIndex == 1) {
            bgColor = "#F3E8FF"; textColor = "#9333EA"; // Фиолетовый
        } else {
            bgColor = "#FFF7ED"; textColor = "#EA580C"; // Оранжевый
        }

        // Красим аватарку (теперь они всегда цветные)
        holder.cvAvatarBg.setCardBackgroundColor(Color.parseColor(bgColor));
        holder.tvAvatarText.setTextColor(Color.parseColor(textColor));

        // --- 3. НАСТРАИВАЕМ БЕЙДЖ ---
        if ("inactive".equalsIgnoreCase(org.getStatus())) {
            // Если неактивна — только красный бейдж, аватарка остается цветной
            holder.tvBadgeText.setText("НЕАКТИВНА");
            holder.tvBadgeText.setTextColor(Color.parseColor("#EF4444")); // Красный текст
            holder.cvBadgeBg.setCardBackgroundColor(Color.parseColor("#FEE2E2")); // Красноватый фон
        } else {
            // Если активна — показываем тип и красим бейдж под цвет аватарки
            holder.tvBadgeText.setText("private".equalsIgnoreCase(org.getType()) ? "частная организация" : "государственная");
            holder.cvBadgeBg.setCardBackgroundColor(Color.parseColor(bgColor));
            holder.tvBadgeText.setTextColor(Color.parseColor(textColor));
        }

        // Клик по кнопке редактирования
        holder.btnEditOrg.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(org);
        });

        holder.tvParticipantsCount.setOnClickListener(v -> {
            if (listener != null) listener.onMembersClick(org);
        });

        // Клик по кнопке редактирования
        holder.btnEditOrg.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(org);
        });
    }

    @Override
    public int getItemCount() {
        return orgList.size();
    }

    // Генерация инициалов из названия
    // Умная генерация инициалов (без кавычек и спецсимволов)
    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "О";
        // Удаляем всё, кроме букв, цифр и пробелов
        String cleanName = name.replaceAll("[^a-zA-Zа-яА-Я0-9\\s]", "").trim();
        String[] words = cleanName.split("\\s+");

        if (words.length == 0 || words[0].isEmpty()) return "О";
        if (words.length == 1) return String.valueOf(words[0].charAt(0)).toUpperCase();

        return (String.valueOf(words[0].charAt(0)) + String.valueOf(words[1].charAt(0))).toUpperCase();
    }

    public static class OrgViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrgName, tvOrgAddress, tvOrgAdmin, tvBadgeText, tvParticipantsCount, tvAvatarText;
        MaterialCardView cvBadgeBg, cvAvatarBg;

        // Изменили ImageView на View (чтобы не было ошибки каста)
        View btnEditOrg;
        // Добавили контейнер
        View innerContainer;

        public OrgViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrgName = itemView.findViewById(R.id.tvOrgName);
            tvOrgAddress = itemView.findViewById(R.id.tvOrgAddress);
            tvOrgAdmin = itemView.findViewById(R.id.tvOrgAdmin);
            tvBadgeText = itemView.findViewById(R.id.tvBadgeText);
            tvParticipantsCount = itemView.findViewById(R.id.tvParticipantsCount);
            tvAvatarText = itemView.findViewById(R.id.tvAvatarText);
            cvBadgeBg = itemView.findViewById(R.id.cvBadgeBg);
            cvAvatarBg = itemView.findViewById(R.id.cvAvatarBg);
            btnEditOrg = itemView.findViewById(R.id.btnEditOrg);
            innerContainer = itemView.findViewById(R.id.innerContainer); // Находим контейнер
        }
    }
}