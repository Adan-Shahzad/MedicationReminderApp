package com.example.medicationreminder;
import android. Manifest;
import android.content. Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android. util.Log;
import android. view.MenuItem;
import android.widget.ImageView;
import android.widget. LinearLayout;
import android.widget. TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx. annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util. Locale;
import android.content.res.Configuration;

public class SettingsActivity extends AppCompatActivity {
    private static final String TAG = "SettingsActivity";
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private BottomNavigationView bottomNavigation;
    private Toolbar toolbar;
    private MaterialButton logoutButton;
    private SharedPreferences sharedPreferences;
    private TextView userNameText, userEmailText;
    private ImageView profileAvatar;
    private LinearLayout profileSection;
    // Settings options
    private LinearLayout languageOption, themeOption, backupOption, exportOption, clearDataOption;
    private LinearLayout versionOption, privacyOption, termsOption;
    private SwitchCompat notificationSwitch, soundSwitch, vibrationSwitch;
    private String currentLanguage = "English";
    private String currentTheme = "Light Mode";

    // TextViews to update language and theme display
    private TextView languageSubtitle, themeSubtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme before calling super. onCreate()
        applySavedTheme();

        super.onCreate(savedInstanceState);

        // Apply saved language
        applySavedLanguage();

        setContentView(R.layout.activity_settings);
        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        // Check if user is logged in
        if (! sharedPreferences.getBoolean("isLoggedIn", false)) {
            navigateToLogin();
            return;
        }
        initializeViews();
        loadUserProfile();
        loadSettings();
        setupClickListeners();
        setupSwitches();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Settings");
        }
        // Profile Views
        userNameText = findViewById(R.id.userNameText);
        userEmailText = findViewById(R.id.userEmailText);
        profileAvatar = findViewById(R.id.profileAvatar);
        profileSection = findViewById(R.id.profileSection);
        // General Settings
        languageOption = findViewById(R.id.languageOption);
        themeOption = findViewById(R.id.themeOption);

        // Get subtitle TextViews for updating display
        languageSubtitle = ((LinearLayout) languageOption.getChildAt(1)).findViewById(1); // Second TextView in the LinearLayout
        themeSubtitle = ((LinearLayout) themeOption.getChildAt(1)).findViewById(1);

        // Notification Switches
        notificationSwitch = findViewById(R.id.notificationSwitch);
        soundSwitch = findViewById(R.id.soundSwitch);
        vibrationSwitch = findViewById(R.id.vibrationSwitch);
        // Data & Privacy
        backupOption = findViewById(R.id.backupOption);
        exportOption = findViewById(R.id. exportOption);
        clearDataOption = findViewById(R.id.clearDataOption);
        // About
        versionOption = findViewById(R.id.versionOption);
        privacyOption = findViewById(R.id.privacyOption);
        termsOption = findViewById(R.id.termsOption);
        // Logout Button
        logoutButton = findViewById(R.id.logoutButton);
        // Bottom Navigation
        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void setupClickListeners() {
        // Profile Section
        profileSection.setOnClickListener(v -> showImagePickerDialog());
        // Language Selection
        languageOption.setOnClickListener(v -> showLanguageDialog());
        // Theme Selection
        themeOption.setOnClickListener(v -> showThemeDialog());
        // Backup Data
        backupOption.setOnClickListener(v -> performBackup());
        // Export Data
        exportOption.setOnClickListener(v -> exportData());
        // Clear Data
        clearDataOption. setOnClickListener(v -> showClearDataDialog());
        // App Version
        versionOption.setOnClickListener(v -> showVersionInfo());
        // Privacy Policy
        privacyOption.setOnClickListener(v -> showPrivacyPolicy());
        // Terms of Service
        termsOption.setOnClickListener(v -> showTermsOfService());
        // Logout Button
        logoutButton.setOnClickListener(v -> showLogoutDialog());
        // Bottom Navigation
        bottomNavigation.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R. id.nav_home) {
                    startActivity(new Intent(SettingsActivity.this, MainActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id. nav_history) {
                    startActivity(new Intent(SettingsActivity. this, HistoryActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_schedule) {
                    startActivity(new Intent(SettingsActivity. this, ScheduleActivity.class));
                    finish();
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    return true;
                }
                return false;
            }
        });
    }

    private void setupSwitches() {
        // Notification Switch
        notificationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("notifications_enabled", isChecked);
            editor.apply();
            Toast.makeText(this, isChecked ? "Notifications enabled" : "Notifications disabled", Toast. LENGTH_SHORT).show();
        });
        // Sound Switch
        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor. putBoolean("sound_enabled", isChecked);
            editor. apply();
            Toast.makeText(this, isChecked ? "Sound enabled" : "Sound disabled", Toast.LENGTH_SHORT).show();
        });
        // Vibration Switch
        vibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("vibration_enabled", isChecked);
            editor.apply();
            Toast.makeText(this, isChecked ? "Vibration enabled" : "Vibration disabled", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSettings() {
        // Load notification preferences
        notificationSwitch.setChecked(sharedPreferences.getBoolean("notifications_enabled", true));
        soundSwitch.setChecked(sharedPreferences. getBoolean("sound_enabled", true));
        vibrationSwitch.setChecked(sharedPreferences.getBoolean("vibration_enabled", false));

        // Load language and theme preferences
        currentLanguage = sharedPreferences. getString("language", "English");
        currentTheme = sharedPreferences.getString("theme", "Light Mode");

        // Update UI to show current language and theme
        updateLanguageDisplay();
        updateThemeDisplay();
    }

    private void loadUserProfile() {
        // Get username from SharedPreferences
        String username = sharedPreferences.getString("username", "User");
        String email = sharedPreferences.getString("email", username. toLowerCase() + "@example.com");

        // Display username and email
        userNameText. setText(username);
        userEmailText.setText(email);

        // Load saved profile image if exists
        String encodedImage = sharedPreferences.getString("profileImage", null);
        if (encodedImage != null) {
            try {
                byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                profileAvatar.setImageBitmap(bitmap);
                profileAvatar.setScaleType(ImageView.ScaleType. CENTER_CROP);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ===== THEME CHANGE BACKEND LOGIC =====

    private void applySavedTheme() {
        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String savedTheme = sharedPreferences. getString("theme", "Light Mode");

        switch (savedTheme) {
            case "Dark Mode":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "Auto (System Default)":
                AppCompatDelegate. setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
            case "Light Mode":
            default:
                AppCompatDelegate. setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
        }
    }

    private void showThemeDialog() {
        String[] themes = {"Light Mode", "Dark Mode", "Auto (System Default)"};
        int checkedItem = -1;

        // Find current selection
        for (int i = 0; i < themes.length; i++) {
            if (themes[i].equals(currentTheme)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Theme")
                .setSingleChoiceItems(themes, checkedItem, (dialog, which) -> {
                    currentTheme = themes[which];

                    // Save theme preference
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor. putString("theme", currentTheme);
                    editor.apply();

                    // Apply theme immediately
                    applyTheme(currentTheme);

                    Toast.makeText(this, "Theme set to " + currentTheme, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    // Update the display
                    updateThemeDisplay();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyTheme(String theme) {
        switch (theme) {
            case "Dark Mode":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "Auto (System Default)":
                AppCompatDelegate. setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
            case "Light Mode":
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
        }
    }

    private void updateThemeDisplay() {
        // Find the theme subtitle TextView and update it
        LinearLayout themeContent = (LinearLayout) themeOption.getChildAt(1);
        if (themeContent != null && themeContent.getChildCount() > 1) {
            TextView subtitle = (TextView) themeContent.getChildAt(1);
            subtitle.setText(currentTheme);
        }
    }

    // ===== LANGUAGE CHANGE BACKEND LOGIC =====

    private void applySavedLanguage() {
        String savedLanguage = sharedPreferences.getString("language", "English");
        String languageCode = getLanguageCode(savedLanguage);
        setLocale(languageCode);
    }

    private void showLanguageDialog() {
        String[] languages = {"English", "Spanish", "French", "German", "Chinese", "Arabic", "Urdu"};
        int checkedItem = -1;

        // Find current selection
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLanguage)) {
                checkedItem = i;
                break;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Language")
                .setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
                    currentLanguage = languages[which];

                    // Save language preference
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("language", currentLanguage);
                    editor. apply();

                    // Apply language
                    String languageCode = getLanguageCode(currentLanguage);
                    setLocale(languageCode);

                    Toast.makeText(this, "Language set to " + currentLanguage, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    // Recreate activity to apply language changes
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getLanguageCode(String language) {
        switch (language) {
            case "Spanish":
                return "es";
            case "French":
                return "fr";
            case "German":
                return "de";
            case "Chinese":
                return "zh";
            case "Arabic":
                return "ar";
            case "Urdu":
                return "ur";
            case "English":
            default:
                return "en";
        }
    }

    private void setLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.locale = locale;

        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void updateLanguageDisplay() {
        // Find the language subtitle TextView and update it
        LinearLayout languageContent = (LinearLayout) languageOption.getChildAt(1);
        if (languageContent != null && languageContent.getChildCount() > 1) {
            TextView subtitle = (TextView) languageContent.getChildAt(1);
            subtitle.setText(currentLanguage);
        }
    }

    // ===== END OF THEME AND LANGUAGE LOGIC =====

    // Backup Data
    private void performBackup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Backup Data")
                .setMessage("This will backup your medication data to cloud storage.  Continue?")
                .setPositiveButton("Backup", (dialog, which) -> {
                    // Simulate backup process
                    Toast.makeText(this, "Backing up data...", Toast.LENGTH_SHORT).show();

                    // Save backup timestamp
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putLong("last_backup", System.currentTimeMillis());
                    editor.apply();

                    Toast.makeText(this, "Backup completed successfully!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Export Data
    private void exportData() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
                return;
            }
        }

        performExport();
    }

    private void performExport() {
        try {
            // Create CSV file
            File exportDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "MedicationReminder");
            if (!exportDir. exists()) {
                exportDir. mkdirs();
            }

            File file = new File(exportDir, "medications_export_" + System.currentTimeMillis() + ".csv");
            FileWriter writer = new FileWriter(file);

            // Write CSV header
            writer.append("Medication Name,Dosage,Frequency,Time,Start Date\n");

            // Write sample data (replace with actual database data)
            String username = sharedPreferences.getString("username", "User");
            writer.append("Sample Data,").append(username).append(",Daily,8:00 AM,Today\n");

            writer.flush();
            writer.close();

            Toast.makeText(this, "Data exported to:  " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Clear Data
    private void showClearDataDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Clear All Data")
                .setMessage("This will permanently delete all your medication data. This action cannot be undone.  Are you sure? ")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Delete All", (dialog, which) -> {
                    // Clear all data except login info
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("profileImage");
                    editor.remove("last_backup");
                    editor.apply();

                    // Here you would also clear database data

                    Toast.makeText(this, "All data cleared successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Version Info
    private void showVersionInfo() {
        String versionInfo = "Medication Reminder\n\n" +
                "Version:  1.0.0\n" +
                "Build:  100\n" +
                "Release Date: December 2024\n\n" +
                "Developed with ❤️";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("App Information")
                .setMessage(versionInfo)
                .setPositiveButton("OK", null)
                .show();
    }

    // Privacy Policy
    private void showPrivacyPolicy() {
        String privacyText = "Privacy Policy\n\n" +
                "We value your privacy and are committed to protecting your personal information.\n\n" +
                "• Your medication data is stored locally on your device\n" +
                "• We do not share your information with third parties\n" +
                "• You have full control over your data\n" +
                "• You can export or delete your data at any time\n\n" +
                "For more information, visit our website. ";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Privacy Policy")
                .setMessage(privacyText)
                .setPositiveButton("OK", null)
                .show();
    }

    // Terms of Service
    private void showTermsOfService() {
        String termsText = "Terms of Service\n\n" +
                "By using this app, you agree to:\n\n" +
                "• Use the app for personal medication management only\n" +
                "• Consult healthcare professionals for medical advice\n" +
                "• Not rely solely on app reminders for critical medications\n" +
                "• Keep your account information secure\n\n" +
                "This app is for informational purposes and does not replace professional medical advice.";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Terms of Service")
                .setMessage(termsText)
                .setPositiveButton("OK", null)
                .show();
    }

    // Profile Image Management
    private void showImagePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Profile Picture")
                .setMessage("Choose an option")
                .setPositiveButton("Upload Image", (dialog, which) -> openImagePicker())
                .setNegativeButton("Remove Image", (dialog, which) -> removeProfileImage())
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Profile Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                Bitmap resizedBitmap = resizeBitmap(bitmap, 400, 400);

                profileAvatar.setImageBitmap(resizedBitmap);
                profileAvatar.setScaleType(ImageView.ScaleType.CENTER_CROP);

                saveImageToPreferences(resizedBitmap);
                Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show();

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float ratioBitmap = (float) width / (float) height;
        float ratioMax = (float) maxWidth / (float) maxHeight;

        int finalWidth = maxWidth;
        int finalHeight = maxHeight;

        if (ratioMax > ratioBitmap) {
            finalWidth = (int) ((float) maxHeight * ratioBitmap);
        } else {
            finalHeight = (int) ((float) maxWidth / ratioBitmap);
        }

        return Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true);
    }

    private void saveImageToPreferences(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat. JPEG, 80, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream. toByteArray();
        String encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("profileImage", encodedImage);
        editor.apply();
    }

    private void removeProfileImage() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("profileImage");
        editor.apply();

        profileAvatar.setImageResource(0);
        profileAvatar.setScaleType(ImageView.ScaleType.CENTER);

        Toast.makeText(this, "Profile picture removed", Toast.LENGTH_SHORT).show();
        loadUserProfile();
    }

    // Logout
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    // FIXED LOGOUT METHOD - Clears user data but keeps login credentials
    private void logout() {
        try {
            Log.d(TAG, "Logout initiated");

            // Clear user session data but KEEP login credentials
            SharedPreferences.Editor editor = sharedPreferences.edit();

            // Save credentials before clearing
            String username = sharedPreferences.getString("username", "");
            String email = sharedPreferences.getString("email", "");
            String password = sharedPreferences.getString("password", "");
            String lastLoggedInUser = sharedPreferences.getString("lastLoggedInUser", "");

            Log.d(TAG, "Saved credentials for: " + username);

            // Clear everything
            editor.clear();

            // Restore credentials only
            editor.putString("username", username);
            editor.putString("email", email);
            editor.putString("password", password);
            editor.putString("lastLoggedInUser", lastLoggedInUser);
            editor.putBoolean("isLoggedIn", false);

            boolean success = editor.commit(); // Use commit for immediate write
            Log.d(TAG, "Logout preferences saved:  " + success);

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        } catch (Exception e) {
            Log.e(TAG, "Error during logout", e);
            Toast.makeText(this, "Error during logout:  " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    private void navigateToLogin() {
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                performExport();
            } else {
                Toast.makeText(this, "Permission denied. Cannot export data.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}