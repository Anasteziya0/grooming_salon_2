package ru.mirea.model;

import java.time.LocalDateTime;

/** Статус записи, хранящийся в серверной базе данных. */
public enum AppointmentStatus {
    NEW("Новая"),
    CONFIRMED("Подтверждена"),
    IN_PROGRESS("В процессе"),
    COMPLETED("Выполнена"),
    CANCELLED("Отменена"),
    NO_SHOW("Клиент не пришёл");

    private final String label;
    AppointmentStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static AppointmentStatus of(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (now.isBefore(start)) return NEW;
        if (now.isBefore(end)) return IN_PROGRESS;
        return COMPLETED;
    }
    @Override public String toString() { return label; }
}
