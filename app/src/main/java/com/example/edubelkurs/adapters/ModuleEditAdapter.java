package com.example.edubelkurs.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.ModuleResponse;
import com.example.edubelkurs.models.SectionResponse;
import java.util.Collections;
import java.util.List;

public class ModuleEditAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_MODULE = 0;
    private static final int TYPE_SECTION = 1;

    private List<Object> items;
    private boolean isEditMode = false;
    private final OnItemActionListener actionListener;

    public List<Object> getItems() { return items; }

    public interface OnItemActionListener {
        void onStartDrag(RecyclerView.ViewHolder viewHolder);
        void onEditModule(ModuleResponse module);
        void onDeleteModule(ModuleResponse module);
        void onEditSection(SectionResponse section, String parentModuleId);
        void onEditTest(SectionResponse section, String parentModuleId);
        void onDeleteSection(SectionResponse section, String parentModuleId);
    }

    public ModuleEditAdapter(List<Object> items, OnItemActionListener actionListener) {
        this.items = items;
        this.actionListener = actionListener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setEditMode(boolean editMode) {
        this.isEditMode = editMode;
        notifyDataSetChanged();
    }

    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(items, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(items, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);
    }

    public String findParentModuleId(int sectionPosition) {
        for (int i = sectionPosition - 1; i >= 0; i--) {
            if (items.get(i) instanceof ModuleResponse) {
                return ((ModuleResponse) items.get(i)).getId();
            }
        }
        return null;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof ModuleResponse) {
            return TYPE_MODULE;
        }
        return TYPE_SECTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_MODULE) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_teacher_module_edit, parent, false);
            return new ModuleViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course_content_subrow, parent, false);
            return new SectionViewHolder(view);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object item = items.get(position);

        if (holder instanceof ModuleViewHolder) {
            ModuleViewHolder moduleHolder = (ModuleViewHolder) holder;
            ModuleResponse module = (ModuleResponse) item;

            moduleHolder.tvItemTitle.setText(module.getTitle());
            moduleHolder.tvItemSubtitle.setText("Модуль");
            moduleHolder.ivItemTypeIcon.setVisibility(View.GONE);

            setupEditModeState(moduleHolder.ivDragHandle, moduleHolder.ivEditItem, moduleHolder.ivDeleteItem, holder, item);

        } else if (holder instanceof SectionViewHolder) {
            SectionViewHolder sectionHolder = (SectionViewHolder) holder;
            SectionResponse section = (SectionResponse) item;

            sectionHolder.tvItemTitle.setText(section.getTitle());

            if ("video".equals(section.getType())) {
                sectionHolder.tvItemSubtitle.setText("Видео");
                sectionHolder.ivItemTypeIcon.setImageResource(R.drawable.ic_play_example);
            } else if ("test".equals(section.getType())) {
                sectionHolder.tvItemSubtitle.setText("Тест");
                sectionHolder.ivItemTypeIcon.setImageResource(R.drawable.test);
            } else {
                sectionHolder.tvItemSubtitle.setText("Конспект");
                sectionHolder.ivItemTypeIcon.setImageResource(R.drawable.pause);
            }

            setupEditModeState(sectionHolder.ivDragHandle, sectionHolder.ivEditItem, sectionHolder.ivDeleteItem, holder, item);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupEditModeState(ImageView dragHandle, ImageView editBtn, ImageView deleteBtn, RecyclerView.ViewHolder holder, Object item) {
        if (isEditMode) {
            dragHandle.setVisibility(View.VISIBLE);
            editBtn.setVisibility(View.VISIBLE);
            deleteBtn.setVisibility(View.VISIBLE);

            dragHandle.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    actionListener.onStartDrag(holder);
                }
                return false;
            });

            editBtn.setOnClickListener(v -> {
                if (item instanceof ModuleResponse) {
                    actionListener.onEditModule((ModuleResponse) item);
                } else if (item instanceof SectionResponse) {
                    SectionResponse section = (SectionResponse) item;
                    // Проверяем тип: если это тест - открываем редактор теста
                    if ("test".equals(section.getType())) {
                        actionListener.onEditTest(section, findParentModuleId(holder.getAdapterPosition()));
                    } else {
                        // Иначе открываем редактор конспекта/видео
                        actionListener.onEditSection(section, findParentModuleId(holder.getAdapterPosition()));
                    }
                }
            });

            deleteBtn.setOnClickListener(v -> {
                if (item instanceof ModuleResponse) actionListener.onDeleteModule((ModuleResponse) item);
                else actionListener.onDeleteSection((SectionResponse) item, findParentModuleId(holder.getAdapterPosition()));
            });

        } else {
            dragHandle.setVisibility(View.GONE);
            editBtn.setVisibility(View.GONE);
            deleteBtn.setVisibility(View.GONE);
            dragHandle.setOnTouchListener(null);
            editBtn.setOnClickListener(null);
            deleteBtn.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        ImageView ivDragHandle, ivItemTypeIcon, ivEditItem, ivDeleteItem;
        TextView tvItemTitle, tvItemSubtitle;

        public ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            ivDragHandle = itemView.findViewById(R.id.ivDragHandle);
            ivItemTypeIcon = itemView.findViewById(R.id.ivItemTypeIcon);
            ivEditItem = itemView.findViewById(R.id.ivEditItem);
            ivDeleteItem = itemView.findViewById(R.id.ivDeleteItem);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
        }
    }

    static class SectionViewHolder extends RecyclerView.ViewHolder {
        ImageView ivDragHandle, ivItemTypeIcon, ivEditItem, ivDeleteItem;
        TextView tvItemTitle, tvItemSubtitle;

        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivDragHandle = itemView.findViewById(R.id.ivDragHandle);
            ivItemTypeIcon = itemView.findViewById(R.id.ivItemTypeIcon);
            ivEditItem = itemView.findViewById(R.id.ivEditItem);
            ivDeleteItem = itemView.findViewById(R.id.ivDeleteItem);
            tvItemTitle = itemView.findViewById(R.id.tvItemTitle);
            tvItemSubtitle = itemView.findViewById(R.id.tvItemSubtitle);
        }
    }
}