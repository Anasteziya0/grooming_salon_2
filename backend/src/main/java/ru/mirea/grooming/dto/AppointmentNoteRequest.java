package ru.mirea.grooming.dto;
import jakarta.validation.constraints.*;
public record AppointmentNoteRequest(@NotBlank @Size(max=2000) String text, @NotBlank @Size(max=120) String author, Boolean pinned) {}
