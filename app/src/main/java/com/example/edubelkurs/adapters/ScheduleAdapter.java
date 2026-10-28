package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ScheduleResponse;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<ScheduleResponse> schedules;
    private OnScheduleClickListener listener;

    public interface OnScheduleClickListener {
        void onDeleteClick(ScheduleResponse schedule);
    }

    public ScheduleAdapter(List<ScheduleResponse> schedules, OnScheduleClickListener listener) {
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

        // Парсим время из ISO (например, 2026-10-02T18:00:00 -> 18:00)
        String startTime = schedule.getStartTime().contains("T") ? schedule.getStartTime().split("T")[1].substring(0, 5) : schedule.getStartTime();
        String endTime = schedule.getEndTime().contains("T") ? schedule.getEndTime().split("T")[1].substring(0, 5) : schedule.getEndTime();
        holder.tvTime.setText(startTime + " - " + endTime);

        holder.tvCourseTitle.setText(schedule.getCourseTitle() + ": " + schedule.getLessonTitle());
        holder.tvDetails.setText(schedule.getTeacherName() + " • " + schedule.getRoomNumber());

        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(schedule);
            });
        }
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvCourseTitle, tvDetails;
        View btnDelete, btnEdit;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}