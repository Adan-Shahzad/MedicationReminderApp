package com.example.medicationreminder;
public class Medication {
    private int id;
    private String name;
    private String dosage;
    private String reminderTime; // Format: HH:mm
    private boolean isTaken;
    public Medication() {
    }
    public Medication(int id, String name, String dosage, String reminderTime, boolean isTaken) {
        this.id = id;
        this.name = name;
        this.dosage = dosage;
        this.reminderTime = reminderTime;
        this. isTaken = isTaken;
    }
    public Medication(String name, String dosage, String reminderTime, boolean isTaken) {
        this.name = name;
        this. dosage = dosage;
        this.reminderTime = reminderTime;
        this.isTaken = isTaken;
    }
    // Getters and Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDosage() {
        return dosage;
    }
    public void setDosage(String dosage) {
        this.dosage = dosage;
    }
    public String getReminderTime() {
        return reminderTime;
    }
    public void setReminderTime(String reminderTime) {
        this.reminderTime = reminderTime;
    }
    public boolean isTaken() {
        return isTaken;
    }
    public void setTaken(boolean taken) {
        isTaken = taken;
    }

    public String getTime() {
        return null;
    }
}