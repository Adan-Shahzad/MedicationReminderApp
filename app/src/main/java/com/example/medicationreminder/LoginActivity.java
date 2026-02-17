package com.example.medicationreminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android. content.Context;
import android. content.Intent;
import android. content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util. Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget. TextView;
import android.widget. Toast;
import androidx.appcompat.app. AppCompatActivity;
import java.util.List;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Button btnSubmit;
    private TextView tvTitle, tvToggleMode, tvEmailLabel;
    private View cardEmail, cardConfirmPassword;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        databaseHelper = new DatabaseHelper(this);

        // Check if already logged in
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            navigateToMain();
            return;
        }

        initializeViews();

        // **NEW FUNCTIONALITY**:  Auto-redirect to register mode if no user registered
        checkAndRedirectToRegister();

        setupClickListeners();
    }

    private void initializeViews() {
        etUsername = findViewById(R.id. et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnSubmit = findViewById(R.id. btn_submit);
        tvTitle = findViewById(R.id.tv_title);
        tvToggleMode = findViewById(R.id. tv_toggle_mode);
        tvEmailLabel = findViewById(R. id.tv_email_label);
        cardEmail = findViewById(R.id.card_email);
        cardConfirmPassword = findViewById(R.id.card_confirm_password);
    }

    /**
     * **NEW METHOD**:  Automatically redirect to register mode if no user is registered
     * This provides a better UX by directly showing the registration form
     */
    private void checkAndRedirectToRegister() {
        String registeredUsername = sharedPreferences.getString("username", "");

        if (registeredUsername.isEmpty()) {
            // No user registered - automatically switch to register mode
            Log. d(TAG, "No user registered, auto-redirecting to registration form");
            isLoginMode = false;

            // Update UI to show registration form
            tvTitle.setText("Register");
            btnSubmit.setText("Register");
            tvToggleMode.setText("Already have an account?  Login");
            cardEmail.setVisibility(View. VISIBLE);
            tvEmailLabel.setVisibility(View.VISIBLE);
            cardConfirmPassword.setVisibility(View.VISIBLE);

            // Show a helpful message to the user
            Toast.makeText(this, "Welcome!  Please register to get started.", Toast.LENGTH_LONG).show();

            // Optionally, hide the toggle option since there's no account to login to
            // Uncomment the line below if you want to hide the toggle completely
            // tvToggleMode. setVisibility(View.GONE);
        }
    }

    private void setupClickListeners() {
        btnSubmit.setOnClickListener(v -> {
            if (isLoginMode) {
                login();
            } else {
                register();
            }
        });

        tvToggleMode.setOnClickListener(v -> toggleMode());
    }

    private void toggleMode() {
        // **ENHANCED**:  Prevent switching to login mode if no user is registered
        String registeredUsername = sharedPreferences.getString("username", "");

        if (isLoginMode) {
            // Switching to Register mode - always allowed
            isLoginMode = false;
            tvTitle.setText("Register");
            btnSubmit.setText("Register");
            tvToggleMode.setText("Already have an account? Login");
            cardEmail.setVisibility(View.VISIBLE);
            tvEmailLabel.setVisibility(View.VISIBLE);
            cardConfirmPassword.setVisibility(View.VISIBLE);
        } else {
            // Attempting to switch to Login mode
            if (registeredUsername.isEmpty()) {
                // No user registered - prevent switching to login mode
                Toast.makeText(this, "Please register first to create an account.", Toast.LENGTH_SHORT).show();
                return; // Exit without toggling
            }

            // User exists - allow switching to login mode
            isLoginMode = true;
            tvTitle.setText("Login");
            btnSubmit.setText("Login");
            tvToggleMode.setText("Don't have an account? Register");
            cardEmail.setVisibility(View.GONE);
            tvEmailLabel.setVisibility(View.GONE);
            cardConfirmPassword.setVisibility(View.GONE);
        }

        // Clear all fields
        etUsername.setText("");
        etEmail.setText("");
        etPassword.setText("");
        etConfirmPassword.setText("");
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Username validation
        if (username.isEmpty()) {
            etUsername.setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }

        if (! username.matches("[a-zA-Z0-9_]+")) {
            etUsername.setError("Username can only contain letters, numbers, and underscores");
            etUsername.requestFocus();
            return;
        }

        // Email validation
        if (email. isEmpty()) {
            etEmail. setError("Email required");
            etEmail.requestFocus();
            return;
        }

        if (! Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        // Password validation
        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (! password.matches(".*[A-Z].*")) {
            etPassword.setError("Password must contain at least one uppercase letter");
            etPassword. requestFocus();
            return;
        }

        if (!password.matches(".*[a-z].*")) {
            etPassword.setError("Password must contain at least one lowercase letter");
            etPassword.requestFocus();
            return;
        }

        if (!password.matches(".*[0-9].*")) {
            etPassword.setError("Password must contain at least one number");
            etPassword.requestFocus();
            return;
        }

        // Confirm password validation
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm your password");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Check if username already exists
        String existingUsername = sharedPreferences.getString("username", "");
        if (!existingUsername.isEmpty() && existingUsername.equals(username)) {
            Toast.makeText(this, "Username already registered.  Please login instead.", Toast.LENGTH_SHORT).show();
            // Switch to login mode
            isLoginMode = true;
            tvTitle.setText("Login");
            btnSubmit.setText("Login");
            tvToggleMode.setText("Don't have an account? Register");
            cardEmail. setVisibility(View.GONE);
            tvEmailLabel.setVisibility(View.GONE);
            cardConfirmPassword.setVisibility(View.GONE);
            etEmail.setText("");
            etPassword. setText("");
            etConfirmPassword.setText("");
            return;
        }

        // If there's a different user, clear their data first
        if (!existingUsername. isEmpty() && !existingUsername.equals(username)) {
            Log.d(TAG, "Different user registering.  Clearing previous user data.. .");
            clearPreviousUserData();
        }

        // Save registration data (but don't log them in yet)
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username);
        editor.putString("email", email);
        editor.putString("password", password); // In production, hash this!
        editor.apply();

        Log.d(TAG, "Registration successful for user: " + username);
        Toast.makeText(this, "Registration successful! Please login to continue.", Toast.LENGTH_LONG).show();

        // Switch back to login mode
        isLoginMode = true;
        tvTitle. setText("Login");
        btnSubmit.setText("Login");
        tvToggleMode.setText("Don't have an account? Register");
        cardEmail.setVisibility(View.GONE);
        tvEmailLabel.setVisibility(View.GONE);
        cardConfirmPassword.setVisibility(View.GONE);

        // Keep username, clear all other fields
        etEmail.setText("");
        etPassword. setText("");
        etConfirmPassword.setText("");
        // Set the username field with the registered username
        etUsername. setText(username);
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Username validation
        if (username. isEmpty()) {
            etUsername. setError("Username required");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername. setError("Username must be at least 3 characters");
            etUsername.requestFocus();
            return;
        }

        if (!username.matches("[a-zA-Z0-9_]+")) {
            etUsername.setError("Username can only contain letters, numbers, and underscores");
            etUsername.requestFocus();
            return;
        }

        // Password validation
        if (password.isEmpty()) {
            etPassword.setError("Password required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // CRITICAL CHECK: Check if ANY user is registered in the system
        String registeredUsername = sharedPreferences.getString("username", "");
        String savedPassword = sharedPreferences.getString("password", "");

        Log.d(TAG, "Registered username: '" + registeredUsername + "', Login attempt:  '" + username + "'");

        // BLOCK 1: No user registered at all - Show error message
        if (registeredUsername.isEmpty()) {
            Toast. makeText(this, "No account found!  Please register first.", Toast.LENGTH_LONG).show();
            etUsername.setError("No user registered");
            etUsername.requestFocus();
            return;
        }

        // BLOCK 2: Username doesn't match registered user
        if (!registeredUsername.equals(username)) {
            Toast.makeText(this, "Username '" + username + "' is not registered.  Please register first or use correct username.", Toast.LENGTH_LONG).show();
            etUsername. setError("Username not registered");
            etUsername.requestFocus();
            return;
        }

        // BLOCK 3: Username matches but password is wrong
        if (!savedPassword.equals(password)) {
            Toast.makeText(this, "Incorrect password.  Please try again.", Toast.LENGTH_SHORT).show();
            etPassword. setError("Incorrect password");
            etPassword.requestFocus();
            return;
        }

        // NEW:  Check if this is a different user logging in
        String lastLoggedInUser = sharedPreferences.getString("lastLoggedInUser", "");
        if (!lastLoggedInUser.isEmpty() && !lastLoggedInUser.equals(username)) {
            Log.d(TAG, "Different user logging in. Previous:  '" + lastLoggedInUser + "', New: '" + username + "'");
            clearPreviousUserData(); // This now clears medications, alarms, AND profile image
        }

        // SUCCESS: All validations passed - Allow login
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("lastLoggedInUser", username); // Track who last logged in
        editor.apply();

        Log.d(TAG, "Login successful for user: " + username);
        Toast.makeText(this, "Welcome back, " + username + "!", Toast.LENGTH_SHORT).show();
        navigateToMain();
    }

    private void clearPreviousUserData() {
        try {
            Log.d(TAG, "Starting to clear previous user data...");

            // Get all medications before clearing
            List<Medication> medications = databaseHelper.getAllMedications();
            Log.d(TAG, "Found " + medications.size() + " medications to clear");

            // Cancel all pending alarms
            cancelAllAlarms(medications);

            // Clear database
            databaseHelper.deleteAllMedications();

            // Clear profile image and user preferences (NOT login credentials)
            clearUserSessionData();

            // Verify data is cleared
            List<Medication> remaining = databaseHelper.getAllMedications();
            Log.d(TAG, "After clearing, remaining medications: " + remaining.size());

            Toast. makeText(this, "Previous user data cleared", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Error clearing previous user data", e);
            Toast.makeText(this, "Error clearing data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // NEW METHOD: Clear user session data (profile image, preferences) but NOT login credentials
    private void clearUserSessionData() {
        try {
            // Log before clearing
            String existingImage = sharedPreferences.getString("profileImage", null);
            Log.d(TAG, "Profile image exists before clear: " + (existingImage != null));

            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Clear profile image with all possible keys
            editor.remove("profileImage");
            editor.remove("profile_image_uri");
            editor. remove("profileImageUri");

            // Clear other user-specific preferences
            editor. remove("notifications_enabled");
            editor.remove("sound_enabled");
            editor.remove("vibration_enabled");
            editor.remove("language");
            editor.remove("theme");
            editor.remove("last_backup");

            // Apply changes
            boolean success = editor.commit(); // Use commit() instead of apply() for immediate write

            Log.d(TAG, "User session data cleared. Success: " + success);

            // Verify it's cleared
            String afterClear = sharedPreferences. getString("profileImage", null);
            Log.d(TAG, "Profile image exists after clear: " + (afterClear != null));

        } catch (Exception e) {
            Log.e(TAG, "Error clearing user session data", e);
        }
    }

    private void cancelAllAlarms(List<Medication> medications) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (alarmManager == null) {
                Log.e(TAG, "AlarmManager is null");
                return;
            }

            for (Medication medication : medications) {
                Intent intent = new Intent(this, AlarmReceiver.class);
                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        medication.getId(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent. FLAG_IMMUTABLE
                );
                alarmManager.cancel(pendingIntent);
                Log. d(TAG, "Cancelled alarm for medication ID: " + medication. getId());
            }
            Log.d(TAG, "All " + medications.size() + " alarms cancelled successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error cancelling alarms", e);
        }
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}