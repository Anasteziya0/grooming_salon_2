package ru.mirea.grooming.repository;
import ru.mirea.grooming.domain.GroomingServiceEntity; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface GroomingServiceRepository extends JpaRepository<GroomingServiceEntity,UUID>{ List<GroomingServiceEntity> findByActiveTrueOrderByNameAsc(); }
