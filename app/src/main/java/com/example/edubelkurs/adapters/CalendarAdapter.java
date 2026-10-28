package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.google.android.material.card.MaterialCardView;
import java.util.Calendar;
import java.util.List;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayViewHolder> {

    private final List<Calendar> days;
    private int selectedPosition = 0; // По умолчанию выбран первый день (сегодня)
    private final OnDayClickListener listener;

    public interface OnDayClickListener {
        void onDayClick(Calendar date);
    }

    public CalendarAdapter(List<Calendar> days, OnDayClickListener listener) {
        this.days = days;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Calendar day = days.get(position);

        String[] weekDays = {"Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб"};
        holder.tvDayOfWeek.setText(weekDays[day.get(Calendar.DAY_OF_WEEK) - 1]);
        holder.tvDayOfMonth.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Подсветка выбранного дня
        if (selectedPosition == position) {
            holder.cardDay.setCardBackgroundColor(Color.parseColor("#2563EB"));
            holder.cardDay.setStrokeWidth(0);
            holder.tvDayOfWeek.setTextColor(Color.parseColor("#CCFFFFFF"));
            holder.tvDayOfMonth.setTextColor(Color.WHITE);
        } else {
            holder.cardDay.setCardBackgroundColor(Color.WHITE);
            holder.cardDay.setStrokeWidth(1);
            holder.tvDayOfWeek.setTextColor(Color.parseColor("#64748B"));
            holder.tvDayOfMonth.setTextColor(Color.parseColor("#0F172A"));
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition(); // Получаем актуальную позицию

            // Проверяем, что позиция валидна (элемент еще существует в списке)
            if (currentPosition != RecyclerView.NO_POSITION) {
                int previousSelected = selectedPosition;
                selectedPosition = currentPosition;

                notifyItemChanged(previousSelected);
                notifyItemChanged(selectedPosition);

                listener.onDayClick(days.get(currentPosition)); // Передаем день по актуальной позиции
            }
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardDay;
        TextView tvDayOfWeek, tvDayOfMonth;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            cardDay = itemView.findViewById(R.id.cardDay);
            tvDayOfWeek = itemView.findViewById(R.id.tvDayOfWeek);
            tvDayOfMonth = itemView.findViewById(R.id.tvDayOfMonth);
        }
    }

    // Добавь этот метод для поиска индекса даты
    public int getPositionForDate(Calendar targetDate) {
        for (int i = 0; i < days.size(); i++) {
            Calendar day = days.get(i);
            if (day.get(Calendar.YEAR) == targetDate.get(Calendar.YEAR) &&
                    day.get(Calendar.DAY_OF_YEAR) == targetDate.get(Calendar.DAY_OF_YEAR)) {
                return i;
            }
        }
        return -1;
    }

    // Добавь этот метод для внешнего обновления выделенной даты
    public void setSelectedPosition(int position) {
        int previousSelected = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(previousSelected);
        notifyItemChanged(selectedPosition);
    }

}