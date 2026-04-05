package dev.RomaniukVladyslav.lab6;

public class ExerciseRecord {
    public String id;
    public String exerciseName; // Назва вправи (Присідання, Випади тощо)
    public long timestamp;      // Час запису

    // Метадані пристрою (вимога лабораторної)
    public String deviceId;     // Унікальний ID пристрою
    public String deviceModel;  // Модель телефону
    public String osVersion;    // Версія Android

    public boolean isDuplicate; // Позначка дубліката (вимога лабораторної)
    public String userEmail;    // Хто зробив запис

    // Порожній конструктор обов'язково потрібен для Firebase!
    public ExerciseRecord() {}

    public ExerciseRecord(String id, String exerciseName, long timestamp, String deviceId, String deviceModel, String osVersion, boolean isDuplicate, String userEmail) {
        this.id = id;
        this.exerciseName = exerciseName;
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.deviceModel = deviceModel;
        this.osVersion = osVersion;
        this.isDuplicate = isDuplicate;
        this.userEmail = userEmail;
    }
}