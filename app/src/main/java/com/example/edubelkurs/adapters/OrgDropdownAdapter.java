package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ActiveOrganizationResponse; // Используем эту модель или ту, что отдает список орг юзера
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class OrgDropdownAdapter extends RecyclerView.Adapter<OrgDropdownAdapter.OrgViewHolder> {

    private final List<ActiveOrganizationResponse> orgList;
    private final String currentOrgId;
    private final OnOrgClickListener listener;

    public interface OnOrgClickListener {
        void onOrgClick(ActiveOrganizationResponse org);
    }

    public OrgDropdownAdapter(List<ActiveOrganizationResponse> orgList, String currentOrgId, OnOrgClickListener listener) {
        this.orgList = orgList;
        this.currentOrgId = currentOrgId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_org_dropdown_row, parent, false);
        return new OrgViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrgViewHolder holder, int position) {
        ActiveOrganizationResponse org = orgList.get(position);

        holder.tvOrgName.setText(org.getName());

        // Делаем инициалы (первые 1-2 буквы организации)
        String initials = org.getName().length() >= 2 ? org.getName().substring(0, 2).toUpperCase() : org.getName().toUpperCase();
        holder.tvOrgInitials.setText(initials);

        // Проверяем, выбрана ли сейчас эта орга
        if (org.getId().equals(currentOrgId)) {
            holder.itemView.setBackgroundColor(Color.parseColor("#EFF6FF")); // Синий фон
            holder.cvOrgIconBg.setCardBackgroundColor(Color.parseColor("#FFFFFF"));
            holder.tvOrgInitials.setTextColor(Color.parseColor("#2563EB"));
            holder.ivCheck.setVisibility(View.VISIBLE);
        } else {
            // Возвращаем эффект нажатия (ripple) для неактивных
            TypedValue outValue = new TypedValue();
            holder.itemView.getContext().getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
            holder.itemView.setBackgroundResource(outValue.resourceId);

            holder.cvOrgIconBg.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvOrgInitials.setTextColor(Color.parseColor("#0F172A"));
            holder.ivCheck.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrgClick(org);
        });
    }

    @Override
    public int getItemCount() {
        return orgList.size();
    }

    static class OrgViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrgName, tvOrgInitials, tvOrgRole;
        MaterialCardView cvOrgIconBg;
        ImageView ivCheck;

        public OrgViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrgName = itemView.findViewById(R.id.tvOrgName);
            tvOrgInitials = itemView.findViewById(R.id.tvOrgInitials);
            tvOrgRole = itemView.findViewById(R.id.tvOrgRole);
            cvOrgIconBg = itemView.findViewById(R.id.cvOrgIconBg);
            ivCheck = itemView.findViewById(R.id.ivCheck);
        }
    }
}