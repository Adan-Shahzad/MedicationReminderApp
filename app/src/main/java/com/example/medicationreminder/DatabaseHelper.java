package com.example.medicationreminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "MedicationDB";
    private static final int DATABASE_VERSION = 2; // Increased to 2 to match existing database
    private static final String TABLE_MEDICATIONS = "medications";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DOSAGE = "dosage";
    private static final String COLUMN_REMINDER_TIME = "reminder_time";
    private static final String COLUMN_IS_TAKEN = "is_taken";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_MEDICATIONS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_DOSAGE + " TEXT,"
                + COLUMN_REMINDER_TIME + " TEXT,"
                + COLUMN_IS_TAKEN + " INTEGER" + ")";
        db.execSQL(CREATE_TABLE);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle upgrades without losing data
        if (oldVersion < 2) {
            // If upgrading from version 1 to 2, add any new columns or modifications here
            // For now, we'll just ensure the table exists with the current schema
        }
        // Don't drop the table to preserve existing data
    }
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle downgrades - recreate the database
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICATIONS);
        onCreate(db);
    }
    // Add medication
    public long addMedication(Medication medication) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, medication.getName());
        values.put(COLUMN_DOSAGE, medication.getDosage());
        values.put(COLUMN_REMINDER_TIME, medication.getReminderTime());
        values.put(COLUMN_IS_TAKEN, medication.isTaken() ? 1 : 0);
        long id = db.insert(TABLE_MEDICATIONS, null, values);
        db.close();
        return id;
    }
    // Get all medications
    public List<Medication> getAllMedications() {
        List<Medication> medicationList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MEDICATIONS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Medication medication = new Medication();
                medication.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                medication.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                medication.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOSAGE)));
                medication.setReminderTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMINDER_TIME)));
                medication.setTaken(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_TAKEN)) == 1);

                medicationList.add(medication);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return medicationList;
    }
    // Get single medication
    public Medication getMedication(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICATIONS,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_DOSAGE, COLUMN_REMINDER_TIME, COLUMN_IS_TAKEN},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);

        Medication medication = null;
        if (cursor != null && cursor.moveToFirst()) {
            medication = new Medication();
            medication.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            medication.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
            medication.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOSAGE)));
            medication.setReminderTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMINDER_TIME)));
            medication.setTaken(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_TAKEN)) == 1);
            cursor.close();
        }
        db.close();
        return medication;
    }
    // Update medication
    public int updateMedication(Medication medication) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, medication.getName());
        values.put(COLUMN_DOSAGE, medication.getDosage());
        values.put(COLUMN_REMINDER_TIME, medication.getReminderTime());
        values.put(COLUMN_IS_TAKEN, medication.isTaken() ? 1 : 0);
        int result = db.update(TABLE_MEDICATIONS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(medication.getId())});
        db.close();
        return result;
    }
    // Delete medication
    public void deleteMedication(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MEDICATIONS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
    }
    // Delete all medications
    public void deleteAllMedications() {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete(TABLE_MEDICATIONS, null, null);
        Log.d(TAG, "Deleted " + deletedRows + " medications from database");
        db.close();
    }
    // Get medication count (useful for verification)
    public int getMedicationCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MEDICATIONS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}