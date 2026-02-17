package com.example.medicationreminder;
import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
public class MainActivity extends AppCompatActivity implements MedicationAdapter.OnItemClickListener {

    private static final String TAG = "MainActivity";
    private static final int NOTIFICATION_PERMISSION_CODE = 100;
    private RecyclerView recyclerView;
    private MedicationAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<Medication> medicationList;
    private BottomNavigationView bottomNavigation;
    private SharedPreferences sharedPreferences;
    private CardView emptyStateCard;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // CHECK LOGIN SESSION FIRST
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        if (!sharedPreferences.getBoolean("isLoggedIn", false)) {
            navigateToLogin();
            return;
        }
        Log.d(TAG, "onCreate started");
        // Request notification permission for Android 13+
        requestNotificationPermission();
        NotificationHelper.createNotificationChannel(this);
        databaseHelper = new DatabaseHelper(this);
        // Initialize empty state card
        emptyStateCard = findViewById(R.id.emptyStateCard);
        recyclerView = findViewById(R.id.recyclerViewMedications);
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView is null!");
            Toast.makeText(this, "Error: RecyclerView not found", Toast.LENGTH_LONG).show();
            return;
        }
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadMedications();
        FloatingActionButton fabAdd = findViewById(R.id.fabAddMedication);
        if (fabAdd == null) {
            Log.e(TAG, "FAB is null!");
            Toast.makeText(this, "Error: Add button not found", Toast.LENGTH_LONG).show();
            return;
        }
        // LONG PRESS FAB to test notification immediately
        fabAdd.setOnLongClickListener(v -> {
            Log.d(TAG, "Testing notification NOW!");
            NotificationHelper.showNotification(this, 999, "Test Medicine", "100mg");
            Toast.makeText(this, "Test notification sent! Check notification tray", Toast.LENGTH_LONG).show();
            return true;
        });
        // CLICK FAB to add medication
        fabAdd.setOnClickListener(v -> {
            Log.d(TAG, "FAB clicked!");
            Toast.makeText(MainActivity.this, "Opening Add Medication", Toast.LENGTH_SHORT).show();
            try {
                Intent intent = new Intent(MainActivity.this, AddEditMedicationActivity.class);
                startActivity(intent);
                Log.d(TAG, "Intent started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error starting AddEditMedicationActivity", e);
                Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
        // Setup Bottom Navigation
        setupBottomNavigation();
        Log.d(TAG, "onCreate completed");
    }
    private void setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        if (bottomNavigation == null) {
            Log.e(TAG, "BottomNavigation is null!");
            return;
        }
        // Set Home as default selected
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_schedule) {
                startActivity(new Intent(this, ScheduleActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted");
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Log.w(TAG, "Notification permission denied");
                Toast.makeText(this, "Notification permission is required for reminders",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
        loadMedications();
        // Ensure Home is selected when returning to MainActivity
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }
    private void loadMedications() {
        try {
            medicationList = databaseHelper.getAllMedications();
            Log.d(TAG, "Loaded " + medicationList.size() + " medications");

            // Show/hide empty state based on medication count
            if (medicationList.isEmpty()) {
                if (emptyStateCard != null) {
                    emptyStateCard.setVisibility(View.VISIBLE);
                }
                if (recyclerView != null) {
                    recyclerView.setVisibility(View.GONE);
                }
                Log.d(TAG, "No medications found, showing empty state");
            } else {
                if (emptyStateCard != null) {
                    emptyStateCard.setVisibility(View.GONE);
                }
                if (recyclerView != null) {
                    recyclerView.setVisibility(View.VISIBLE);
                }
            }
            adapter = new MedicationAdapter(medicationList, this);
            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            Log.e(TAG, "Error loading medications", e);
            Toast.makeText(this, "Error loading medications: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onEditClick(Medication medication) {
        Log.d(TAG, "Edit clicked for: " + medication.getName());
        Intent intent = new Intent(MainActivity.this, AddEditMedicationActivity.class);
        intent.putExtra("medication_id", medication.getId());
        startActivity(intent);
    }
    @Override
    public void onDeleteClick(Medication medication) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Medication")
                .setMessage("Are you sure you want to delete " + medication.getName() + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    cancelAlarm(medication);
                    databaseHelper.deleteMedication(medication.getId());
                    loadMedications();
                    Toast.makeText(this, "Medication deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
    @Override
    public void onTakenClick(Medication medication, boolean isTaken) {
        // Update the medication's taken status
        medication.setTaken(isTaken);

        // Save to database
        databaseHelper.updateMedication(medication);

        // Show confirmation message
        Toast.makeText(this, isTaken ? "Marked as taken" : "Marked as not taken",
                Toast.LENGTH_SHORT).show();

        // Refresh the list to show updated status
        loadMedications();
    }
    private void cancelAlarm(Medication medication) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, medication.getId(),
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
    // Method to cancel all alarms for all medications
    private void cancelAllAlarms() {
        try {
            List<Medication> allMedications = databaseHelper.getAllMedications();
            for (Medication medication : allMedications) {
                cancelAlarm(medication);
            }
            Log.d(TAG, "All alarms cancelled successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error cancelling alarms", e);
        }
    }
    // ==================== LOGIN/LOGOUT METHODS ====================
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.logoutButton) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    try {
                        // Cancel all pending alarms
                        cancelAllAlarms();
                        // Clear user session data but KEEP login credentials
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        // Save credentials before clearing
                        String username = sharedPreferences.getString("username", "");
                        String email = sharedPreferences.getString("email", "");
                        String password = sharedPreferences.getString("password", "");
                        String lastLoggedInUser = sharedPreferences.getString("lastLoggedInUser", "");
                        // Clear everything
                        editor.clear();
                        // Restore credentials only
                        editor.putString("username", username);
                        editor.putString("email", email);
                        editor.putString("password", password);
                        editor.putString("lastLoggedInUser", lastLoggedInUser);
                        editor.putBoolean("isLoggedIn", false);
                        editor.commit(); // Use commit for immediate write
                        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                        navigateToLogin();
                    } catch (Exception e) {
                        Log.e(TAG, "Error during logout", e);
                        Toast.makeText(this, "Error during logout: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}