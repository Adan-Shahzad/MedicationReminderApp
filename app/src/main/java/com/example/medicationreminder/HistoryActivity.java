package com.example.medicationreminder;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Calendar;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private Toolbar toolbar;
    private DatabaseHelper databaseHelper;
    private RecyclerView historyRecyclerView;
    private HistoryAdapter historyAdapter;
    private CardView emptyStateCard;
    private TextView tvTotalRecords, tvThisMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize database helper
        databaseHelper = new DatabaseHelper(this);

        // Initialize toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("History");
            // Don't show back button since we have bottom navigation
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setDisplayShowHomeEnabled(false);
        }

        // Initialize views
        tvTotalRecords = findViewById(R.id.tvTotalRecords);
        tvThisMonth = findViewById(R.id.tvThisMonth);
        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        emptyStateCard = findViewById(R.id.emptyStateCard);

        // Setup RecyclerView
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load data
        loadHistoryData();

        // Initialize bottom navigation
        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_history);

        bottomNavigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    // Don't call finish(), just go back to MainActivity
                    android.content.Intent intent = new android.content.Intent(HistoryActivity.this, MainActivity.class);
                    intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_history) {
                    return true;
                } else if (itemId == R.id.nav_schedule) {
                    startActivity(new android.content.Intent(HistoryActivity.this, ScheduleActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new android.content.Intent(HistoryActivity.this, SettingsActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            }
        });
    }

    private void loadHistoryData() {
        List<Medication> allMedications = databaseHelper.getAllMedications();

        // Calculate total records
        int totalRecords = allMedications.size();

        // Calculate this month's records
        int thisMonthCount = getThisMonthCount(allMedications);

        // Update stats
        if (tvTotalRecords != null) {
            tvTotalRecords.setText(String.valueOf(totalRecords));
        }
        if (tvThisMonth != null) {
            tvThisMonth.setText(String.valueOf(thisMonthCount));
        }

        // Show/hide empty state
        if (totalRecords == 0) {
            if (emptyStateCard != null) {
                emptyStateCard.setVisibility(View.VISIBLE);
            }
            historyRecyclerView.setVisibility(View.GONE);
        } else {
            if (emptyStateCard != null) {
                emptyStateCard.setVisibility(View.GONE);
            }
            historyRecyclerView.setVisibility(View.VISIBLE);

            // Setup adapter
            historyAdapter = new HistoryAdapter(this, allMedications, databaseHelper);
            historyRecyclerView.setAdapter(historyAdapter);
        }
    }

    private int getThisMonthCount(List<Medication> medications) {
        Calendar calendar = Calendar.getInstance();
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentYear = calendar.get(Calendar.YEAR);

        // Since we don't have creation date in the database,
        // we'll count all medications for now
        // You can enhance this by adding a timestamp column to the database
        return medications.size();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this activity
        loadHistoryData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}