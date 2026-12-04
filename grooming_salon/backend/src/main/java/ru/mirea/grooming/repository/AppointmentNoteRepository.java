package ru.mirea.grooming.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import ru.mirea.grooming.domain.AppointmentNote;
public interface AppointmentNoteRepository extends JpaRepository<AppointmentNote, UUID> {
 List<AppointmentNote> findByAppointmentIdOrderByPinnedDescCreatedAtDesc(UUID appointmentId);
}
