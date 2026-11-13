package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.CourseResponse;
import java.util.List;

public class LocalCoursesAdapter extends RecyclerView.Adapter<LocalCoursesAdapter.CourseViewHolder> {
    private List<CourseResponse> courses;
    private String orgName;
    private OnCourseEditListener editListener;

    public interface OnCourseEditListener {
        void onEditClick(CourseResponse course);
    }

    public LocalCoursesAdapter(List<CourseResponse> courses, String orgName, OnCourseEditListener editListener) {
        this.courses = courses;
        this.orgName = orgName;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_local_edit_course_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseResponse course = courses.get(position);

        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvDate.setText(course.getStartDate() != null ? course.getStartDate() : "Дата не указана");
        holder.tvTeacherName.setText(course.getTeacherName() != null ? course.getTeacherName() : "Не назначен");
        holder.tvCategory.setText(course.getCategoryName() != null ? "IT · " + course.getCategoryName() : "IT · Базовый");
        holder.tvUsersCount.setText(String.valueOf(course.getStudentsCount()));
        holder.tvOrgName.setText(orgName != null ? orgName : "Организация");

        holder.tvTime.setVisibility(View.GONE);
        holder.icTime.setVisibility(View.GONE);

        // Обработка клика "Редактировать"
        if (holder.btnCourseAction != null) {
            holder.btnCourseAction.setOnClickListener(v -> {
                if (editListener != null) editListener.onEditClick(course);
            });
        }
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvCategory, tvDate, tvTeacherName, tvUsersCount, tvOrgName, tvTime;
        ImageView icTime;
        View btnCourseAction;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTeacherName = itemView.findViewById(R.id.tvTeacherName);
            tvUsersCount = itemView.findViewById(R.id.tvUsersCount);
            tvOrgName = itemView.findViewById(R.id.tvOrgName);
            tvTime = itemView.findViewById(R.id.tvTime);
            icTime = itemView.findViewById(R.id.icTime);
            btnCourseAction = itemView.findViewById(R.id.btnCourseAction); // Кнопка редактирования
        }
    }
}