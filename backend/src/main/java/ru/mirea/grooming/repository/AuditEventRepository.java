package ru.mirea.grooming.repository;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.JpaSpecificationExecutor; import ru.mirea.grooming.domain.AuditEvent; import java.util.UUID;
public interface AuditEventRepository extends JpaRepository<AuditEvent,UUID>, JpaSpecificationExecutor<AuditEvent>{}
