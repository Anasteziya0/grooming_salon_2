package ru.mirea.grooming.dto;
import jakarta.validation.constraints.*; import java.time.OffsetDateTime; import java.util.UUID; import ru.mirea.grooming.domain.AppointmentStatus;
public record AppointmentRequest(@NotNull UUID customerId,@NotNull UUID petId,@NotNull UUID serviceId,@NotNull OffsetDateTime startsAt,@NotNull @Min(5) @Max(720) Integer durationMinutes,AppointmentStatus status,@Size(max=2000) String comment, Long version){}
