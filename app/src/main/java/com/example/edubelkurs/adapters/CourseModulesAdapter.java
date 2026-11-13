package com.example.edubelkurs.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ModuleResponse;
import com.example.edubelkurs.models.SectionResponse;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CourseModulesAdapter extends RecyclerView.Adapter<CourseModulesAdapter.ModuleViewHolder> {

    private final List<ModuleResponse> modules = new ArrayList<>();
    private final OnLessonClickListener lessonClickListener;

    public interface OnLessonClickListener {
        void onLessonClick(SectionResponse section, int moduleIndex, int sectionIndex);
    }

    public void setModules(List<ModuleResponse> newModules) {
        this.modules.clear();
        if (newModules != null) {
            this.modules.addAll(newModules);
        }
        notifyDataSetChanged();
    }

    public CourseModulesAdapter(OnLessonClickListener listener) {
        this.lessonClickListener = listener;
    }

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course_module_card, parent, false);
        return new ModuleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        ModuleResponse module = modules.get(position);

        holder.llLessonsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(holder.itemView.getContext());

        holder.tvModuleNumber.setText(String.valueOf(position + 1));
        holder.tvModuleTitle.setText(module.getTitle());

        // Первый модуль синий, остальные серые
        if (position == 0) {
            holder.cvModuleNumberBg.setCardBackgroundColor(Color.parseColor("#2563EB"));
            holder.tvModuleNumber.setTextColor(Color.WHITE);
        } else {
            holder.cvModuleNumberBg.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvModuleNumber.setTextColor(Color.parseColor("#94A3B8"));
        }

        if (module.getSections() != null) {
            int sectionIndex = 1;
            for (SectionResponse section : module.getSections()) {

                int iconRes;
                String colorHex;

                // ЛОГИКА СТАТУСОВ ПРОГРЕССА
                if (section.isCompleted()) {
                    // ПРОЙДЕНО: Зеленая галочка
                    iconRes = R.drawable.ic_check_example; // Замени на свою галочку
                    colorHex = "#10B981";
                } else if (!section.isUnlocked()) {
                    // ЗАБЛОКИРОВАНО: Серый замок
                    iconRes = R.drawable.ic_lock_example; // Замени на свой замок
                    colorHex = "#94A3B8";
                } else {
                    // АКТИВНО (Можно проходить сейчас): Синие иконки по типу контента
                    colorHex = "#2563EB";
                    if ("video".equals(section.getType())) {
                        iconRes = android.R.drawable.ic_media_play;
                    } else if ("test".equals(section.getType())) {
                        iconRes = R.drawable.ic_lock_example; // Или иконка теста
                    } else {
                        iconRes = R.drawable.ic_check_example; // Или иконка текста
                    }
                }

                // Передаем статус разблокировки, чтобы запретить клики по закрытым урокам
                addLesson(inflater, holder.llLessonsContainer, section, position + 1, sectionIndex, iconRes, colorHex, section.isUnlocked());
                sectionIndex++;
            }
        }
    }

    private void addLesson(LayoutInflater inflater, LinearLayout container, SectionResponse section, int moduleIndex, int sectionIndex, int iconRes, String iconColorStr, boolean isUnlocked) {
        View lessonView = inflater.inflate(R.layout.item_course_lesson, container, false);

        ImageView ivIcon = lessonView.findViewById(R.id.ivLessonStatusIcon);
        TextView tvName = lessonView.findViewById(R.id.tvLessonName);
        TextView tvDuration = lessonView.findViewById(R.id.tvLessonDuration);

        ivIcon.setImageResource(iconRes);
        ivIcon.setColorFilter(Color.parseColor(iconColorStr));
        tvName.setText(section.getTitle());
        tvDuration.setText("—"); // Пока без длительности



        if (!section.isUnlocked()) {
            tvName.setTextColor(Color.parseColor("#94A3B8"));
            lessonView.setAlpha(0.7f);
            lessonView.setOnClickListener(null);
        } else {
            tvName.setTextColor(Color.parseColor("#0F172A"));
            lessonView.setAlpha(1.0f);
            lessonView.setOnClickListener(v -> {
                if (lessonClickListener != null) {
                    // Передаем индексы наружу!
                    lessonClickListener.onLessonClick(section, moduleIndex, sectionIndex);
                }
            });
        }
        container.addView(lessonView);
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cvModuleNumberBg;
        TextView tvModuleNumber, tvModuleTitle;
        LinearLayout llLessonsContainer;

        public ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            cvModuleNumberBg = itemView.findViewById(R.id.cvModuleNumberBg);
            tvModuleNumber = itemView.findViewById(R.id.tvModuleNumber);
            tvModuleTitle = itemView.findViewById(R.id.tvModuleTitle);
            llLessonsContainer = itemView.findViewById(R.id.llLessonsContainer);
        }
    }


}