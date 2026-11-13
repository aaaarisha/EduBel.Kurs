package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ActiveCourseResponse;

import java.util.List;

public class ActiveCoursesAdapter extends RecyclerView.Adapter<ActiveCoursesAdapter.ViewHolder> {

    private final List<ActiveCourseResponse> courses;
    private final OnCourseClickListener listener;

    public interface OnCourseClickListener {
        void onCourseClick(ActiveCourseResponse course);
    }

    public ActiveCoursesAdapter(List<ActiveCourseResponse> courses, OnCourseClickListener listener) {
        this.courses = courses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_course_card_horizontal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ActiveCourseResponse course = courses.get(position);

        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvCourseLevel.setText(course.getComplexity() != null ? course.getComplexity() : "Базовый");

        // Установка цвета обложки в зависимости от сложности, как в каталоге
        if ("Базовый".equals(course.getComplexity())) {
            holder.vCourseCover.setBackgroundColor(Color.parseColor("#2563EB")); // Синий
        } else if ("Средний".equals(course.getComplexity())) {
            holder.vCourseCover.setBackgroundColor(Color.parseColor("#38BDF8")); // Голубой
        } else {
            holder.vCourseCover.setBackgroundColor(Color.parseColor("#1E293B")); // Темный
        }

        // Клик по кнопке "Продолжить обучение"
        holder.btnContinue.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCourseClick(course);
            }
        });
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View vCourseCover;
        TextView tvCourseLevel, tvCourseTitle;
        View btnContinue;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            vCourseCover = itemView.findViewById(R.id.vCourseCover);
            tvCourseLevel = itemView.findViewById(R.id.tvCourseLevel);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            btnContinue = itemView.findViewById(R.id.btnContinue);
        }
    }
}