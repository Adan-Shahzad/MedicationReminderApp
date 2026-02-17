package com.example.medicationreminder;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private Context context;
    private List<Medication> medicationList;
    private DatabaseHelper databaseHelper;

    public HistoryAdapter(Context context, List<Medication> medicationList, DatabaseHelper databaseHelper) {
        this.context = context;
        this.medicationList = medicationList;
        this.databaseHelper = databaseHelper;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Medication medication = medicationList.get(position);

        holder.tvMedicationName.setText(medication.getName());
        holder.tvDosage.setText("Dosage: " + medication.getDosage());
        holder.tvReminderTime.setText("Time: " + medication.getReminderTime());
    }

    @Override
    public int getItemCount() {
        return medicationList.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedicationName, tvDosage, tvReminderTime;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicationName = itemView.findViewById(R.id.tvMedicationName);
            tvDosage = itemView.findViewById(R.id.tvDosage);
            tvReminderTime = itemView.findViewById(R.id.tvReminderTime);
        }
    }
}