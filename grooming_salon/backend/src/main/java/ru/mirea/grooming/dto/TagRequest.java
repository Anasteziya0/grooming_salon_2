package ru.mirea.grooming.dto;
import jakarta.validation.constraints.*;
public record TagRequest(@NotBlank @Size(max=40) @Pattern(regexp="[\\p{L}\\p{N}_ -]+") String tag) {}
