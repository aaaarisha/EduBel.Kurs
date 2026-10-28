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

public class DashboardCoursesAdapter extends RecyclerView.Adapter<DashboardCoursesAdapter.CourseViewHolder> {

    private final List<CourseResponse> courses;

    public DashboardCoursesAdapter(List<CourseResponse> courses) {
        this.courses = courses;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_local_course_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseResponse course = courses.get(position);

        holder.tvCourseTitle.setText(course.getTitle());
        holder.tvCourseCategory.setText(course.getCategoryName() != null ? "IT · " + course.getCategoryName() : "IT");

        // Парсинг даты для бейджа (если startDate в формате YYYY-MM-DD)
        if (course.getStartDate() != null && course.getStartDate().length() >= 10) {
            String datePart = course.getStartDate().substring(0, 10); // получаем "YYYY-MM-DD"
            // Простейшее форматирование (можешь заменить на нормальный SimpleDateFormat)
            holder.tvCourseDate.setText(datePart);
        }
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvCourseCategory, tvCourseDate;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCourseCategory = itemView.findViewById(R.id.tvCourseCategory);
            tvCourseDate = itemView.findViewById(R.id.tvCourseDate);
        }
    }
}