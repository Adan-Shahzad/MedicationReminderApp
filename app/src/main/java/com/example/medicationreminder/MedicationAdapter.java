package com.example.medicationreminder;

import android.view. LayoutInflater;
import android. view.View;
import android. view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget. TextView;

import androidx.annotation. NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MedicationAdapter extends RecyclerView. Adapter<MedicationAdapter. MedicationViewHolder> {

    private List<Medication> medicationList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Medication medication);
        void onDeleteClick(Medication medication);
        void onTakenClick(Medication medication, boolean isTaken);
    }

    public MedicationAdapter(List<Medication> medicationList, OnItemClickListener listener) {
        this.medicationList = medicationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater. from(parent.getContext())
                .inflate(R.layout. item_medication, parent, false);
        return new MedicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        Medication medication = medicationList.get(position);
        holder.tvName.setText(medication.getName());
        holder.tvDosage.setText("Dosage: " + medication.getDosage());
        holder.tvTime.setText("Time: " + medication.getReminderTime());
        holder.checkBoxTaken.setChecked(medication.isTaken());

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(medication));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(medication));
        holder.checkBoxTaken.setOnClickListener(v -> {
            boolean isTaken = holder.checkBoxTaken.isChecked();
            medication.setTaken(isTaken);
            listener.onTakenClick(medication, isTaken);
        });
    }

    @Override
    public int getItemCount() {
        return medicationList. size();
    }

    public void updateList(List<Medication> newList) {
        this.medicationList = newList;
        notifyDataSetChanged();
    }

    static class MedicationViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDosage, tvTime;
        CheckBox checkBoxTaken;
        Button btnEdit, btnDelete;

        public MedicationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R. id.tvMedicationName);
            tvDosage = itemView.findViewById(R.id. tvDosage);
            tvTime = itemView.findViewById(R.id.tvReminderTime);
            checkBoxTaken = itemView.findViewById(R.id.checkBoxTaken);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id. btnDelete);
        }
    }
}