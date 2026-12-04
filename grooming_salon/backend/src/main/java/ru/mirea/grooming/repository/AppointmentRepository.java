package ru.mirea.grooming.repository;
import ru.mirea.grooming.domain.*; import org.springframework.data.jpa.repository.*; import java.util.UUID;
public interface AppointmentRepository extends JpaRepository<Appointment,UUID>, JpaSpecificationExecutor<Appointment> { java.util.Optional<Appointment> findByAppointmentCode(String code); }
