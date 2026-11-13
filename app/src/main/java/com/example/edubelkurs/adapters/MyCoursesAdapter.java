package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.CourseResponse;
import java.util.List;

public class MyCoursesAdapter extends RecyclerView.Adapter<MyCoursesAdapter.CourseViewHolder> {

    private final List<CourseResponse> courses;
    private final OnCourseClickListener listener;

    public interface OnCourseClickListener {
        void onCourseClick(CourseResponse course);
    }

    public MyCoursesAdapter(List<CourseResponse> courses, OnCourseClickListener listener) {
        this.courses = courses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_course_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseResponse course = courses.get(position);

        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvCategory.setText(course.getCategoryName() != null ? course.getCategoryName() : "Базовый");

        // Вытаскиваем только дату (YYYY-MM-DD)
        if (course.getStartDate() != null && course.getStartDate().length() >= 10) {
            holder.tvDate.setText(course.getStartDate().substring(0, 10));
        } else {
            holder.tvDate.setText("Не задана");
        }

        // По клику на синюю кнопку переходим в редактор
        holder.btnCourseAction.setOnClickListener(v -> listener.onCourseClick(course));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvCategory, tvDate;
        com.google.android.material.button.MaterialButton btnCourseAction;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnCourseAction = itemView.findViewById(R.id.btnCourseAction);
        }
    }
}