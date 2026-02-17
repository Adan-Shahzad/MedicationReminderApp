package com.example.medicationreminder;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import java.util.Calendar;
public class AlarmScheduler {
    private static final String TAG = "AlarmScheduler";
    public static void scheduleAlarm(Context context, Medication medication) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            Log.e(TAG, "AlarmManager is null");
            Toast.makeText(context, "Unable to schedule reminder", Toast.LENGTH_SHORT).show();
            return;
        }
        // Check for exact alarm permission on Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "Cannot schedule exact alarms - permission needed");
                Toast.makeText(context, "Please enable exact alarm permission in settings",
                        Toast.LENGTH_LONG).show();
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    context.startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error opening alarm settings", e);
                }
                return;
            }
        }
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("medication_id", medication.getId());
        intent.putExtra("medication_name", medication.getName());
        intent.putExtra("dosage", medication.getDosage());
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medication.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        // Parse time from medication (format: "HH:mm")
        String reminderTime = medication.getReminderTime();
        Log.d(TAG, "Scheduling alarm for: " + medication.getName() + " at " + reminderTime);
        try {
            String[] timeParts = reminderTime.split(":");
            if (timeParts.length == 2) {
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                // If time has passed today, schedule for tomorrow
                if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_MONTH, 1);
                    Log.d(TAG, "Time has passed, scheduling for tomorrow");
                }
                long triggerTime = calendar.getTimeInMillis();
                Log.d(TAG, "Alarm will trigger at: " + calendar.getTime());
                // Use setAlarmClock for highest priority (bypasses Doze mode)
                AlarmManager.AlarmClockInfo alarmClockInfo = new AlarmManager.AlarmClockInfo(
                        triggerTime,
                        pendingIntent
                );
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent);
                Log.d(TAG, "Alarm scheduled successfully");
                Toast.makeText(context, "Reminder set for " + reminderTime,
                        Toast.LENGTH_SHORT).show();
            } else {
                Log.e(TAG, "Invalid time format: " + reminderTime);
                Toast.makeText(context, "Invalid time format", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error scheduling alarm", e);
            Toast.makeText(context, "Error scheduling reminder: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }
    public static void cancelAlarm(Context context, int medicationId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            Intent intent = new Intent(context, AlarmReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    medicationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
            Log.d(TAG, "Alarm cancelled for medication ID: " + medicationId);
        }
    }
}