package ru.mirea.grooming.controller;
import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
import ru.mirea.grooming.dto.AppointmentNoteRequest; import ru.mirea.grooming.dto.ApiViews.NoteView; import ru.mirea.grooming.service.AppointmentNoteService; import ru.mirea.grooming.audit.AuditService; import java.util.*;
@RestController @RequestMapping("/api/appointments/{appointmentId}/notes") public class AppointmentNoteController {
 private final AppointmentNoteService service; private final AuditService audit; public AppointmentNoteController(AppointmentNoteService s,AuditService a){service=s;audit=a;}
 @GetMapping public List<NoteView> list(@PathVariable UUID appointmentId){return service.list(appointmentId).stream().map(NoteView::of).toList();}
 @PostMapping @PreAuthorize("hasAnyRole('EDITOR','ADMIN')") public ResponseEntity<NoteView> create(@PathVariable UUID appointmentId,@Valid @RequestBody AppointmentNoteRequest r){var note=service.create(appointmentId,r);audit.record("NOTE_CREATE","AppointmentNote",note.getId(),"Добавлена заметка к записи "+appointmentId,null);return ResponseEntity.status(HttpStatus.CREATED).body(NoteView.of(note));}
 @PutMapping("/{noteId}") @PreAuthorize("hasAnyRole('EDITOR','ADMIN')") public NoteView update(@PathVariable UUID appointmentId,@PathVariable UUID noteId,@Valid @RequestBody AppointmentNoteRequest r){var note=service.update(appointmentId,noteId,r);audit.record("NOTE_UPDATE","AppointmentNote",noteId,"Изменена заметка к записи "+appointmentId,null);return NoteView.of(note);}
 @DeleteMapping("/{noteId}") @PreAuthorize("hasAnyRole('EDITOR','ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable UUID appointmentId,@PathVariable UUID noteId){service.delete(appointmentId,noteId);audit.record("NOTE_DELETE","AppointmentNote",noteId,"Удалена заметка к записи "+appointmentId,null);}
}
