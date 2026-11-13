package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.TestResultResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class StudentGradesAdapter extends RecyclerView.Adapter<StudentGradesAdapter.ViewHolder> {

    private final List<TestResultResponse> grades;

    public StudentGradesAdapter(List<TestResultResponse> grades) {
        this.grades = grades;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_grade_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TestResultResponse grade = grades.get(position);

        holder.tvTestName.setText(grade.getTestName());
        holder.tvCourseName.setText(grade.getCourseName());
        holder.tvTeacherName.setText(grade.getTeacherName() != null ? grade.getTeacherName() : "Преподаватель не назначен");
        holder.tvGradeScore.setText(grade.getScore() + " / 100");

        // Если тест не сдан (или оценка низкая), делаем бейдж желтым/красным, а текст соответствующим
        if (grade.getScore() >= 85) {
            holder.cvGradeBadge.setCardBackgroundColor(Color.parseColor("#DCFCE7")); // Светло-зеленый
            holder.tvGradeScore.setTextColor(Color.parseColor("#16A34A"));
        } else if (grade.getScore() >= 50) {
            holder.cvGradeBadge.setCardBackgroundColor(Color.parseColor("#FEF08A")); // Желтый
            holder.tvGradeScore.setTextColor(Color.parseColor("#CA8A04"));
        } else {
            holder.cvGradeBadge.setCardBackgroundColor(Color.parseColor("#FEE2E2")); // Светло-красный
            holder.tvGradeScore.setTextColor(Color.parseColor("#DC2626"));
        }
    }

    @Override
    public int getItemCount() {
        return grades.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTestName, tvCourseName, tvTeacherName, tvGradeScore;
        MaterialCardView cvGradeBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTestName = itemView.findViewById(R.id.tvTestName);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvTeacherName = itemView.findViewById(R.id.tvTeacherName);
            tvGradeScore = itemView.findViewById(R.id.tvGradeScore);
            cvGradeBadge = itemView.findViewById(R.id.cvGradeBadge);
        }
    }



}