package ru.mirea.grooming.dto;
import jakarta.validation.constraints.*; import java.util.*; import ru.mirea.grooming.domain.AppointmentStatus;
public record BulkAppointmentRequest(@NotEmpty @Size(max=200) List<UUID> ids, Action action, AppointmentStatus status, @Size(max=40) String tag) { public enum Action { ARCHIVE, RESTORE, CHANGE_STATUS, ADD_TAG, REMOVE_TAG } }
