package com.example.medicationreminder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int medicationId = intent.getIntExtra("medication_id", -1);
        String medicationName = intent.getStringExtra("medication_name");
        String dosage = intent.getStringExtra("dosage");
        if (medicationId != -1) {
            NotificationHelper.showNotification(context, medicationId, medicationName, dosage);
        }
    }
}