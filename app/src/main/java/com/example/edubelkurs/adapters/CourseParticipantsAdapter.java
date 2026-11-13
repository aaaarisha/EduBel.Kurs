package com.example.edubelkurs.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.CourseParticipantResponse;
import java.util.List;

public class CourseParticipantsAdapter extends RecyclerView.Adapter<CourseParticipantsAdapter.ViewHolder> {

    private List<CourseParticipantResponse> participants;
    private OnParticipantActionListener listener;

    public interface OnParticipantActionListener {
        void onDeleteClick(CourseParticipantResponse participant);
    }

    public CourseParticipantsAdapter(List<CourseParticipantResponse> participants, OnParticipantActionListener listener) {
        this.participants = participants;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_cours_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseParticipantResponse p = participants.get(position);

        String initials = "";
        if (!p.getFirstName().isEmpty()) initials += p.getFirstName().substring(0, 1);
        if (!p.getLastName().isEmpty()) initials += p.getLastName().substring(0, 1);

        holder.tvInitials.setText(initials.toUpperCase());
        holder.tvUserName.setText(p.getFirstName() + " " + p.getLastName());
        holder.tvUserScore.setText(String.format("Ср. балл: %.1f", p.getAverageScore()));

        // Клик по корзине
        holder.btnDeleteUser.setOnClickListener(v -> listener.onDeleteClick(p));
    }

    @Override
    public int getItemCount() { return participants != null ? participants.size() : 0; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvUserName, tvUserScore;
        View btnDeleteUser;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserScore = itemView.findViewById(R.id.tvUserScore);
            btnDeleteUser = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}