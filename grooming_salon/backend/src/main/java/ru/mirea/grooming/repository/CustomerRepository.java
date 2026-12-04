package ru.mirea.grooming.repository;
import ru.mirea.grooming.domain.Customer; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CustomerRepository extends JpaRepository<Customer,UUID>{ List<Customer> findByArchivedFalseOrderByFullNameAsc(); }
