package com.example.edubelkurs.adapters;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.example.edubelkurs.CertificatePassedFragment;
import com.example.edubelkurs.R;
import com.example.edubelkurs.models.CertificateResponse;
import java.util.List;

public class CertificatesAdapter extends RecyclerView.Adapter<CertificatesAdapter.ViewHolder> {
    private final List<CertificateResponse> certificates;
    private final String studentName;

    public CertificatesAdapter(List<CertificateResponse> certificates, String studentName) {
        this.certificates = certificates;
        this.studentName = studentName;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_certificate_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CertificateResponse cert = certificates.get(position);

        String year = cert.getIssueDate().split("-")[0];
        holder.tvCertYear.setText("CERTIFICATE · " + year);

        holder.tvCertTitle.setText(cert.getCourseName());

        String shortId = cert.getId().split("-")[0].toUpperCase();
        holder.tvCertId.setText("ID " + shortId + "-BY");

        holder.itemView.setOnClickListener(v -> {
            String[] dateParts = cert.getIssueDate().split("-");
            String formattedDate = dateParts[2] + "." + dateParts[1] + "." + dateParts[0];

            CertificatePassedFragment certFragment = CertificatePassedFragment.newInstance(
                    cert.getCourseName(),
                    studentName,
                    cert.getFinalScore(),
                    0,
                    formattedDate,
                    "ID " + shortId + "-BY"
            );

            ((AppCompatActivity) v.getContext()).getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, certFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public int getItemCount() {
        return certificates.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCertYear, tvCertTitle, tvCertId;

        public ViewHolder(View itemView) {
            super(itemView);
            tvCertYear = itemView.findViewById(R.id.tvCertYear);
            tvCertTitle = itemView.findViewById(R.id.tvCertTitle);
            tvCertId = itemView.findViewById(R.id.tvCertId);
        }
    }
}