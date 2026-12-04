package ru.mirea.grooming.service;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import ru.mirea.grooming.domain.Appointment; import ru.mirea.grooming.repository.AppointmentRepository; import java.util.*;
@Service public class AppointmentTagService { private final AppointmentRepository repo; public AppointmentTagService(AppointmentRepository r){repo=r;}
 @Transactional(readOnly=true) public Set<String> list(UUID id){return get(id).getTags();}
 @Transactional public Set<String> add(UUID id,String raw){Appointment a=get(id);String tag=raw.trim().toLowerCase(Locale.ROOT);if(tag.isBlank()||tag.length()>40)throw new IllegalArgumentException("Тег должен содержать от 1 до 40 символов");a.getTags().add(tag);repo.save(a);return a.getTags();}
 @Transactional public Set<String> remove(UUID id,String raw){Appointment a=get(id);a.getTags().remove(raw.trim().toLowerCase(Locale.ROOT));repo.save(a);return a.getTags();}
 private Appointment get(UUID id){return repo.findById(id).orElseThrow(()->new NoSuchElementException("Запись не найдена"));}
}
