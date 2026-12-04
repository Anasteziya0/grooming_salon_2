package ru.mirea.grooming.repository;
import org.springframework.data.jpa.repository.JpaRepository; import ru.mirea.grooming.domain.RefreshSession; import java.util.*;
public interface RefreshSessionRepository extends JpaRepository<RefreshSession,UUID>{ Optional<RefreshSession> findByTokenHash(String hash); void deleteByUser_Id(UUID userId); }
