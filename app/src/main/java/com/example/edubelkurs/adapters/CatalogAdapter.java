package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.CourseCatalogResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CatalogAdapter extends RecyclerView.Adapter<CatalogAdapter.CatalogViewHolder> {

    private final List<CourseCatalogResponse> courses;
    private final OnCourseClickListener listener;

    // ТОТ САМЫЙ НОВЫЙ ИНТЕРФЕЙС
    public interface OnCourseClickListener {
        void onEnrollClick(String courseId, int position);
        void onOpenCourseClick(CourseCatalogResponse course);
        void onFavoriteClick(String courseId, int position); // <-- НОВЫЙ МЕТОД
    }

    public CatalogAdapter(List<CourseCatalogResponse> courses, OnCourseClickListener listener) {
        this.courses = courses;
        this.listener = listener;
    }

    public void setCourses(List<CourseCatalogResponse> newCourses) {
        this.courses.clear();
        this.courses.addAll(newCourses);
    }

    @NonNull
    @Override
    public CatalogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course_card_favorite, parent, false);
        return new CatalogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CatalogViewHolder holder, int position) {
        CourseCatalogResponse course = courses.get(position);

        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvCourseLevelBadge.setText(course.getComplexity() != null ? course.getComplexity() : "Базовый");
        holder.tvCourseTeacher.setText(course.getTeacherName());
        holder.tvCourseOrganization.setText(course.getOrganizationName());
        holder.tvCourseStudents.setText(String.valueOf(course.getStudentsCount()));

        holder.tvCourseDate.setText(course.getStartDate() != null ? course.getStartDate() : "Скоро");
        holder.tvCourseTime.setText("18:00");

        // --- ЛОГИКА КНОПОК И КЛИКОВ ---
        if (course.isEnrolled()) {
            // Уже записан -> Серая кнопка "Продолжить обучение"
            holder.btnCourseAction.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvCourseActionLabel.setText("Продолжить обучение");
            holder.tvCourseActionLabel.setTextColor(Color.parseColor("#94A3B8"));

            holder.btnCourseAction.setOnClickListener(v -> {
                if (listener != null) listener.onOpenCourseClick(course);
            });
        } else {
            // Не записан -> Синяя кнопка "Записаться"
            holder.btnCourseAction.setCardBackgroundColor(Color.parseColor("#2563EB"));
            holder.tvCourseActionLabel.setText("Записаться");
            holder.tvCourseActionLabel.setTextColor(Color.WHITE);

            holder.btnCourseAction.setOnClickListener(v -> {
                if (listener != null) listener.onEnrollClick(course.getId(), position);
            });
        }

        if (course.isFavorite()) {
            holder.ivFavoriteIcon.setImageResource(R.drawable.ic_bookmark_example); // Замени на свою закрашенную иконку
            holder.ivFavoriteIcon.setColorFilter(Color.parseColor("#2563EB"));
        } else {
            holder.ivFavoriteIcon.setImageResource(R.drawable.ic_bookmark_example); // Замени на свою пустую иконку
            holder.ivFavoriteIcon.setColorFilter(Color.parseColor("#0F172A"));
        }

        // Обработка клика
        holder.btnFavorite.setOnClickListener(v -> {
            // 1. Мгновенно меняем визуал (чтобы юзер не ждал ответа сервера)
            course.setFavorite(!course.isFavorite());
            notifyItemChanged(position);

            // 2. Отправляем сигнал во фрагмент для вызова API
            if (listener != null) {
                listener.onFavoriteClick(course.getId(), position);
            }
        });

    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CatalogViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvCourseLevelBadge, tvCourseActionLabel;
        TextView tvCourseDate, tvCourseTime, tvCourseTeacher, tvCourseStudents, tvCourseOrganization;
        MaterialCardView btnCourseAction;

        // НОВЫЕ ПЕРЕМЕННЫЕ ДЛЯ ИЗБРАННОГО
        MaterialCardView btnFavorite;
        android.widget.ImageView ivFavoriteIcon;

        public CatalogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCourseLevelBadge = itemView.findViewById(R.id.tvCourseLevelBadge);
            tvCourseActionLabel = itemView.findViewById(R.id.tvCourseActionLabel);
            btnCourseAction = itemView.findViewById(R.id.btnCourseAction);
            tvCourseDate = itemView.findViewById(R.id.tvCourseDate);
            tvCourseTime = itemView.findViewById(R.id.tvCourseTime);
            tvCourseTeacher = itemView.findViewById(R.id.tvCourseTeacher);
            tvCourseStudents = itemView.findViewById(R.id.tvCourseStudents);
            tvCourseOrganization = itemView.findViewById(R.id.tvCourseOrganization);

            // ПРИВЯЗЫВАЕМ ИХ К РАЗМЕТКЕ
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            ivFavoriteIcon = itemView.findViewById(R.id.ivFavoriteIcon);
        }
    }

    public void updateCourseEnrollment(String courseId) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getId().equals(courseId)) {
                courses.get(i).setEnrolled(true);
                notifyItemChanged(i);
                break;
            }
        }
    }

}