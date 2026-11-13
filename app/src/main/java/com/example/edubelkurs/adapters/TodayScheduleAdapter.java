package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.StudentScheduleResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class TodayScheduleAdapter extends RecyclerView.Adapter<TodayScheduleAdapter.ViewHolder> {

    private final List<StudentScheduleResponse> schedules;

    public TodayScheduleAdapter(List<StudentScheduleResponse> schedules) {
        this.schedules = schedules;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Используем твою готовую карточку расписания
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentScheduleResponse schedule = schedules.get(position);

        // Достаем только часы и минуты из формата "2026-10-01T14:00:00"
        String startTime = formatTime(schedule.getStartTime());
        String endTime = formatTime(schedule.getEndTime());
        holder.tvTime.setText(startTime + " - " + endTime);

        holder.tvCourseTitle.setText(schedule.getCourseTitle());

        String teacher = schedule.getTeacherName() != null ? schedule.getTeacherName() : "Преподаватель не назначен";
        String room = schedule.getRoomNumber() != null ? schedule.getRoomNumber() : "Онлайн";
        holder.tvDetails.setText(teacher + " • " + room);

        // На главной странице студенту админские кнопки не нужны вообще — скрываем их
        holder.btnEdit.setVisibility(View.GONE);
        holder.btnDelete.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    // Вспомогательный метод для обрезки даты (оставляем только HH:mm)
    private String formatTime(String dateTime) {
        if (dateTime != null && dateTime.contains("T")) {
            String timePart = dateTime.split("T")[1];
            if (timePart.length() >= 5) {
                return timePart.substring(0, 5);
            }
        }
        return dateTime != null ? dateTime : "";
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvCourseTitle, tvDetails;
        MaterialCardView btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}