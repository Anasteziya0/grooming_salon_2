package ru.mirea.model;
import java.time.LocalDateTime;
public record Appointment(Long id, String clientName, String clientPhone, String petName, String petSpecies,
                          String petBreed, Long serviceId, LocalDateTime startTime, AppointmentStatus status) {
    public Appointment(Long id, String clientName, String clientPhone, String petName, String petSpecies, String petBreed, Long serviceId, LocalDateTime startTime) {
        this(id, clientName, clientPhone, petName, petSpecies, petBreed, serviceId, startTime, AppointmentStatus.NEW);
    }
    /** Совместимость с прежними вызовами и консольным клиентом. */
    public Appointment(Long id, String clientName, String petName, String petBreed, Long serviceId, LocalDateTime startTime) {
        this(id, clientName, "00000", petName, "Не указан", petBreed, serviceId, startTime, AppointmentStatus.NEW);
    }
}
