package ru.mirea.grooming.controller;
import jakarta.validation.Valid; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import ru.mirea.grooming.dto.TagRequest; import ru.mirea.grooming.service.AppointmentTagService; import ru.mirea.grooming.audit.AuditService; import java.util.*;
@RestController @RequestMapping("/api/appointments/{appointmentId}/tags") public class AppointmentTagController { private final AppointmentTagService service; private final AuditService audit; public AppointmentTagController(AppointmentTagService s,AuditService a){service=s;audit=a;}
 @GetMapping public Set<String> list(@PathVariable UUID appointmentId){return service.list(appointmentId);}
 @PostMapping @PreAuthorize("hasAnyRole('EDITOR','ADMIN')") public Set<String> add(@PathVariable UUID appointmentId,@Valid @RequestBody TagRequest r){Set<String> tags=service.add(appointmentId,r.tag());audit.record("TAG_ADD","Appointment",appointmentId,"Добавлен тег: "+r.tag(),null);return tags;}
 @DeleteMapping @PreAuthorize("hasAnyRole('EDITOR','ADMIN')") public Set<String> remove(@PathVariable UUID appointmentId,@RequestParam String tag){Set<String> tags=service.remove(appointmentId,tag);audit.record("TAG_REMOVE","Appointment",appointmentId,"Удалён тег: "+tag,null);return tags;}
}
