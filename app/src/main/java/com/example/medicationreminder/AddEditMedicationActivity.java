package com.example.medicationreminder;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;
public class AddEditMedicationActivity extends AppCompatActivity {
    private static final String TAG = "AddEditMedication";
    private TextInputEditText etName, etDosage;
    private TextView tvSelectedTime;
    private Button btnSelectTime, btnSave, btnCancel;
    private DatabaseHelper databaseHelper;
    private String selectedTime = "";
    private int medicationId = -1;
    private boolean isEditMode = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate started");
        try {
            setContentView(R.layout.activity_add_edit_medication);
            Log.d(TAG, "Layout inflated successfully");
            // Initialize Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                if (getSupportActionBar() != null) {
                    // Remove back button to eliminate space
                    getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                    getSupportActionBar().setDisplayShowHomeEnabled(false);
                }
                Log.d(TAG, "Toolbar initialized");
            }
            // Initialize database helper
            databaseHelper = new DatabaseHelper(this);
            Log.d(TAG, "Database helper initialized");
            // Initialize views
            initializeViews();
            // Check if editing existing medication
            checkEditMode();
            // Set click listeners
            setupClickListeners();
            Log.d(TAG, "onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: ", e);
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void initializeViews() {
        etName = findViewById(R.id.etMedicationName);
        etDosage = findViewById(R.id.etDosage);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnSave = findViewById(R.id.btnSaveMedication);
        btnCancel = findViewById(R.id.btnCancel);
        // Log view initialization
        Log.d(TAG, "etName: " + (etName != null ? "OK" : "NULL"));
        Log.d(TAG, "etDosage: " + (etDosage != null ? "OK" : "NULL"));
        Log.d(TAG, "tvSelectedTime: " + (tvSelectedTime != null ? "OK" : "NULL"));
        Log.d(TAG, "btnSelectTime: " + (btnSelectTime != null ? "OK" : "NULL"));
        Log.d(TAG, "btnSave: " + (btnSave != null ? "OK" : "NULL"));
        Log.d(TAG, "btnCancel: " + (btnCancel != null ? "OK" : "NULL"));
    }
    private void checkEditMode() {
        if (getIntent().hasExtra("medication_id")) {
            isEditMode = true;
            medicationId = getIntent().getIntExtra("medication_id", -1);
            Log.d(TAG, "Edit mode: medication ID = " + medicationId);
            loadMedicationData();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Medication");
            }
        } else {
            Log.d(TAG, "Add new medication mode");
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Add Medication");
            }
        }
    }
    private void setupClickListeners() {
        // Select Time Button
        if (btnSelectTime != null) {
            btnSelectTime.setOnClickListener(v -> {
                Log.d(TAG, "=== SELECT TIME BUTTON CLICKED ===");
                showTimePickerDialog();
            });
            Log.d(TAG, "Select Time listener attached");
        } else {
            Log.e(TAG, "btnSelectTime is NULL - cannot set listener!");
        }
        // Save Button
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                Log.d(TAG, "=== SAVE BUTTON CLICKED ===");
                saveMedication();
            });
            Log.d(TAG, "Save listener attached");
        } else {
            Log.e(TAG, "btnSave is NULL - cannot set listener!");
        }
        // Cancel Button
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                Log.d(TAG, "=== CANCEL BUTTON CLICKED ===");
                finish();
            });
            Log.d(TAG, "Cancel listener attached");
        } else {
            Log.e(TAG, "btnCancel is NULL - cannot set listener!");
        }
    }
    private void showTimePickerDialog() {
        try {
            Log.d(TAG, "showTimePickerDialog called");
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    (view, hourOfDay, minuteOfHour) -> {
                        selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                        if (tvSelectedTime != null) {
                            tvSelectedTime.setText(selectedTime);
                        }
                        Log.d(TAG, "Time selected: " + selectedTime);
                        Toast.makeText(this, "Time set to " + selectedTime, Toast.LENGTH_SHORT).show();
                    },
                    hour,
                    minute,
                    true
            );
            timePickerDialog.show();
            Log.d(TAG, "TimePickerDialog.show() called");
        } catch (Exception e) {
            Log.e(TAG, "Error showing time picker: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void loadMedicationData() {
        try {
            Medication medication = databaseHelper.getMedication(medicationId);
            if (medication != null) {
                if (etName != null) etName.setText(medication.getName());
                if (etDosage != null) etDosage.setText(medication.getDosage());
                selectedTime = medication.getReminderTime();
                if (tvSelectedTime != null) tvSelectedTime.setText(selectedTime);
                Log.d(TAG, "Medication data loaded successfully");
            } else {
                Log.e(TAG, "Medication not found with ID: " + medicationId);
                Toast.makeText(this, "Error loading medication data", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading medication data: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    private void saveMedication() {
        try {
            String name = "";
            String dosage = "";
            if (etName != null && etName.getText() != null) {
                name = etName.getText().toString().trim();
            }
            if (etDosage != null && etDosage.getText() != null) {
                dosage = etDosage.getText().toString().trim();
            }
            Log.d(TAG, "Attempting to save: Name=" + name + ", Dosage=" + dosage + ", Time=" + selectedTime);
            // Validation
            if (name.isEmpty()) {
                if (etName != null) {
                    etName.setError("Please enter medication name");
                    etName.requestFocus();
                }
                Toast.makeText(this, "Please enter medication name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dosage.isEmpty()) {
                if (etDosage != null) {
                    etDosage.setError("Please enter dosage");
                    etDosage.requestFocus();
                }
                Toast.makeText(this, "Please enter dosage", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Please select reminder time", Toast.LENGTH_SHORT).show();
                return;
            }
            // Create or update medication
            Medication medication = new Medication(name, dosage, selectedTime, false);
            if (isEditMode) {
                medication.setId(medicationId);
                int result = databaseHelper.updateMedication(medication);
                Log.d(TAG, "Update result: " + result);
                if (result > 0) {
                    // Schedule alarm when updating
                    AlarmScheduler.scheduleAlarm(this, medication);
                    Toast.makeText(this, "Medication updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update medication", Toast.LENGTH_SHORT).show();
                }
            } else {
                long id = databaseHelper.addMedication(medication);
                Log.d(TAG, "Insert result: " + id);
                if (id > 0) {
                    // Set the ID and schedule alarm when adding
                    medication.setId((int) id);
                    AlarmScheduler.scheduleAlarm(this, medication);
                    Toast.makeText(this, "Medication added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add medication", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving medication: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle home/back button press
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}