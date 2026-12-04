package ru.mirea.grooming.repository;
import ru.mirea.grooming.domain.Pet; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface PetRepository extends JpaRepository<Pet,UUID>{ List<Pet> findByCustomerIdAndArchivedFalse(UUID customerId); }
