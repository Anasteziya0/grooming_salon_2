package ru.mirea.grooming.repository;
import org.springframework.data.jpa.repository.JpaRepository; import ru.mirea.grooming.domain.UserAccount; import java.util.*;
public interface UserAccountRepository extends JpaRepository<UserAccount,UUID>{ Optional<UserAccount> findByEmailIgnoreCase(String email); }
