package com.example.medicationreminder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScheduleActivity extends AppCompatActivity {

    private static final String TAG = "ScheduleActivity";
    private BottomNavigationView bottomNavigation;
    private Toolbar toolbar;
    private DatabaseHelper databaseHelper;

    // Stats TextViews
    private TextView takenCountText;
    private TextView pendingCountText;
    private TextView missedCountText;

    // Time period TextViews
    private TextView morningCountText;
    private TextView afternoonCountText;
    private TextView eveningCountText;
    private TextView nightCountText;

    // Date TextView
    private TextView currentDateText;

    // Empty state card
    private CardView emptyStateCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_schedule);
            Log.d(TAG, "Layout set successfully");

            // Initialize database
            databaseHelper = new DatabaseHelper(this);
            Log.d(TAG, "Database initialized");

            // Setup toolbar
            toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Schedule");
                }
                Log.d(TAG, "Toolbar setup complete");
            }

            // Initialize views
            initializeViews();

            // Set current date
            setCurrentDate();

            // Load and display data
            loadScheduleData();

            // Setup bottom navigation
            setupBottomNavigation();

            Log.d(TAG, "onCreate completed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            e.printStackTrace();
        }
    }

    private void initializeViews() {
        try {
            // Stats cards - Find TextViews inside the cards
            takenCountText = findViewById(R.id.takenCountText);
            pendingCountText = findViewById(R.id.pendingCountText);
            missedCountText = findViewById(R.id.missedCountText);

            // Time period cards
            morningCountText = findViewById(R.id.morningCountText);
            afternoonCountText = findViewById(R.id.afternoonCountText);
            eveningCountText = findViewById(R.id.eveningCountText);
            nightCountText = findViewById(R.id.nightCountText);

            // Date and empty state
            currentDateText = findViewById(R.id.currentDateText);
            emptyStateCard = findViewById(R.id.emptyStateCard);

            Log.d(TAG, "All views initialized");

            // Check which views are null
            if (takenCountText == null) Log.e(TAG, "takenCountText is null");
            if (pendingCountText == null) Log.e(TAG, "pendingCountText is null");
            if (missedCountText == null) Log.e(TAG, "missedCountText is null");
            if (morningCountText == null) Log.e(TAG, "morningCountText is null");
            if (afternoonCountText == null) Log.e(TAG, "afternoonCountText is null");
            if (eveningCountText == null) Log.e(TAG, "eveningCountText is null");
            if (nightCountText == null) Log.e(TAG, "nightCountText is null");
            if (currentDateText == null) Log.e(TAG, "currentDateText is null");
            if (emptyStateCard == null) Log.e(TAG, "emptyStateCard is null");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
        }
    }

    private void setCurrentDate() {
        try {
            if (currentDateText != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault());
                String currentDate = dateFormat.format(new Date());
                currentDateText.setText(currentDate);
                Log.d(TAG, "Date set: " + currentDate);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting date", e);
        }
    }

    private void loadScheduleData() {
        try {
            List<Medication> allMedications = databaseHelper.getAllMedications();
            Log.d(TAG, "Loaded " + allMedications.size() + " medications");

            if (allMedications.isEmpty()) {
                // Show empty state
                if (emptyStateCard != null) {
                    emptyStateCard.setVisibility(View.VISIBLE);
                }
                // Reset all counts to 0
                updateStatsUI(0, 0, 0);
                updateTimePeriodUI(0, 0, 0, 0);
                Log.d(TAG, "No medications found, showing empty state");
                return;
            } else {
                if (emptyStateCard != null) {
                    emptyStateCard.setVisibility(View.GONE);
                }
            }

            // Calculate stats
            int takenCount = 0;
            int pendingCount = 0;
            int missedCount = 0;

            int morningCount = 0;
            int afternoonCount = 0;
            int eveningCount = 0;
            int nightCount = 0;

            Calendar now = Calendar.getInstance();
            int currentHour = now.get(Calendar.HOUR_OF_DAY);
            int currentMinute = now.get(Calendar.MINUTE);
            int currentTimeInMinutes = currentHour * 60 + currentMinute;

            for (Medication med : allMedications) {
                try {
                    // Get medication time using getReminderTime() method
                    String timeStr = med.getReminderTime();
                    if (timeStr == null || timeStr.isEmpty()) {
                        Log.e(TAG, "Medication " + med.getName() + " has no time set");
                        continue;
                    }

                    Log.d(TAG, "Processing medication: " + med.getName() + " at " + timeStr + " (Taken: " + med.isTaken() + ")");

                    // Parse time - handle format "HH:mm" (24-hour format from database)
                    String[] timeParts = timeStr.trim().split(":");
                    if (timeParts.length != 2) {
                        Log.e(TAG, "Invalid time format for " + med.getName() + ": " + timeStr);
                        continue;
                    }

                    int medHour = Integer.parseInt(timeParts[0].trim());
                    int medMinute = Integer.parseInt(timeParts[1].trim());
                    int medTimeInMinutes = medHour * 60 + medMinute;

                    Log.d(TAG, med.getName() + " - Hour: " + medHour + ", Minute: " + medMinute +
                            ", Total Minutes: " + medTimeInMinutes + ", Current Minutes: " + currentTimeInMinutes);

                    // Count by status
                    if (med.isTaken()) {
                        takenCount++;
                        Log.d(TAG, med.getName() + " -> TAKEN");
                    } else if (medTimeInMinutes < currentTimeInMinutes) {
                        missedCount++;
                        Log.d(TAG, med.getName() + " -> MISSED (scheduled at " + timeStr + ", current time passed)");
                    } else {
                        pendingCount++;
                        Log.d(TAG, med.getName() + " -> PENDING");
                    }

                    // Count by time period
                    if (medHour >= 6 && medHour < 12) {
                        morningCount++;
                        Log.d(TAG, med.getName() + " -> MORNING");
                    } else if (medHour >= 12 && medHour < 17) {
                        afternoonCount++;
                        Log.d(TAG, med.getName() + " -> AFTERNOON");
                    } else if (medHour >= 17 && medHour < 21) {
                        eveningCount++;
                        Log.d(TAG, med.getName() + " -> EVENING");
                    } else {
                        nightCount++;
                        Log.d(TAG, med.getName() + " -> NIGHT");
                    }

                } catch (NumberFormatException e) {
                    Log.e(TAG, "Error parsing time for medication: " + med.getName() + ", time: " + med.getReminderTime(), e);
                } catch (Exception e) {
                    Log.e(TAG, "Error processing medication: " + med.getName(), e);
                }
            }

            Log.d(TAG, "=== FINAL STATS ===");
            Log.d(TAG, "Stats - Taken: " + takenCount + ", Pending: " + pendingCount + ", Missed: " + missedCount);
            Log.d(TAG, "Time periods - Morning: " + morningCount + ", Afternoon: " + afternoonCount +
                    ", Evening: " + eveningCount + ", Night: " + nightCount);

            // Update UI
            updateStatsUI(takenCount, pendingCount, missedCount);
            updateTimePeriodUI(morningCount, afternoonCount, eveningCount, nightCount);

        } catch (Exception e) {
            Log.e(TAG, "Error loading schedule data", e);
            e.printStackTrace();
        }
    }

    private void updateStatsUI(int taken, int pending, int missed) {
        try {
            if (takenCountText != null) {
                takenCountText.setText(String.valueOf(taken));
                Log.d(TAG, "Updated takenCountText to: " + taken);
            }
            if (pendingCountText != null) {
                pendingCountText.setText(String.valueOf(pending));
                Log.d(TAG, "Updated pendingCountText to: " + pending);
            }
            if (missedCountText != null) {
                missedCountText.setText(String.valueOf(missed));
                Log.d(TAG, "Updated missedCountText to: " + missed);
            }
            Log.d(TAG, "Stats UI updated successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error updating stats UI", e);
        }
    }

    private void updateTimePeriodUI(int morning, int afternoon, int evening, int night) {
        try {
            if (morningCountText != null) {
                morningCountText.setText(morning + " med" + (morning != 1 ? "s" : ""));
                Log.d(TAG, "Updated morningCountText to: " + morning);
            }
            if (afternoonCountText != null) {
                afternoonCountText.setText(afternoon + " med" + (afternoon != 1 ? "s" : ""));
                Log.d(TAG, "Updated afternoonCountText to: " + afternoon);
            }
            if (eveningCountText != null) {
                eveningCountText.setText(evening + " med" + (evening != 1 ? "s" : ""));
                Log.d(TAG, "Updated eveningCountText to: " + evening);
            }
            if (nightCountText != null) {
                nightCountText.setText(night + " med" + (night != 1 ? "s" : ""));
                Log.d(TAG, "Updated nightCountText to: " + night);
            }
            Log.d(TAG, "Time period UI updated successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error updating time period UI", e);
        }
    }

    private void setupBottomNavigation() {
        try {
            bottomNavigation = findViewById(R.id.bottomNavigation);
            if (bottomNavigation == null) {
                Log.e(TAG, "BottomNavigation is null!");
                return;
            }

            bottomNavigation.setSelectedItemId(R.id.nav_schedule);

            bottomNavigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int itemId = item.getItemId();

                    if (itemId == R.id.nav_home) {
                        startActivity(new Intent(ScheduleActivity.this, MainActivity.class));
                        finish();
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_history) {
                        startActivity(new Intent(ScheduleActivity.this, HistoryActivity.class));
                        finish();
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_schedule) {
                        return true;
                    } else if (itemId == R.id.nav_profile) {
                        startActivity(new Intent(ScheduleActivity.this, SettingsActivity.class));
                        finish();
                        overridePendingTransition(0, 0);
                        return true;
                    }
                    return false;
                }
            });

            Log.d(TAG, "Bottom navigation setup complete");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up bottom navigation", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            Log.d(TAG, "onResume called - Reloading schedule data");
            // Reload data when returning to this activity
            loadScheduleData();

            // Ensure Schedule is selected
            if (bottomNavigation != null) {
                bottomNavigation.setSelectedItemId(R.id.nav_schedule);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}