package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ScheduleResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final List<ScheduleResponse> schedules;
    private final OnScheduleActionListener listener;

    public interface OnScheduleActionListener {
        void onEditClick(ScheduleResponse schedule);
        void onDeleteClick(ScheduleResponse schedule);
    }

    public ScheduleAdapter(List<ScheduleResponse> schedules, OnScheduleActionListener listener) {
        this.schedules = schedules;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule_card, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        ScheduleResponse schedule = schedules.get(position);

        // Парсим время из формата 2026-10-02T18:00:00 -> 18:00
        String startTime = formatTime(schedule.getStartTime());
        String endTime = formatTime(schedule.getEndTime());
        holder.tvTime.setText(startTime + " - " + endTime);

        // Название курса и урока
        holder.tvCourseTitle.setText(schedule.getLessonTitle());

        // Детали (Преподаватель и Место)
        String teacherName = schedule.getTeacherName() != null ? schedule.getTeacherName() : "Преподаватель не назначен";
        String room = schedule.getRoomNumber() != null ? schedule.getRoomNumber() : "Онлайн";
        holder.tvDetails.setText(teacherName + " • " + room);

        // Обработка кликов
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(schedule);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(schedule);
        });
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    // Вспомогательный метод для обрезки T и секунд из ISO-даты
    private String formatTime(String dateTime) {
        if (dateTime != null && dateTime.contains("T")) {
            String timePart = dateTime.split("T")[1]; // Берем часть после T
            if (timePart.length() >= 5) {
                return timePart.substring(0, 5); // Берем только ЧЧ:ММ
            }
        }
        return dateTime;
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvCourseTitle, tvDetails;
        MaterialCardView btnEdit, btnDelete;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}