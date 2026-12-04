package ru.mirea.grooming.service;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import ru.mirea.grooming.domain.*; import ru.mirea.grooming.dto.AppointmentNoteRequest; import ru.mirea.grooming.repository.*;
import java.util.*;
@Service public class AppointmentNoteService {
 private final AppointmentNoteRepository notes; private final AppointmentRepository appointments;
 public AppointmentNoteService(AppointmentNoteRepository n, AppointmentRepository a){notes=n;appointments=a;}
 @Transactional(readOnly=true) public List<AppointmentNote> list(UUID appointmentId){if(!appointments.existsById(appointmentId)) throw new NoSuchElementException("Запись не найдена"); return notes.findByAppointmentIdOrderByPinnedDescCreatedAtDesc(appointmentId);}
 @Transactional public AppointmentNote create(UUID appointmentId, AppointmentNoteRequest r){Appointment a=appointments.findById(appointmentId).orElseThrow(()->new NoSuchElementException("Запись не найдена")); AppointmentNote n=new AppointmentNote(); n.setAppointment(a); apply(n,r); return notes.save(n);}
 @Transactional public AppointmentNote update(UUID appointmentId,UUID noteId, AppointmentNoteRequest r){AppointmentNote n=notes.findById(noteId).filter(x->x.getAppointment().getId().equals(appointmentId)).orElseThrow(()->new NoSuchElementException("Заметка не найдена для указанной записи")); apply(n,r); return notes.save(n);}
 @Transactional public void delete(UUID appointmentId,UUID noteId){AppointmentNote n=notes.findById(noteId).filter(x->x.getAppointment().getId().equals(appointmentId)).orElseThrow(()->new NoSuchElementException("Заметка не найдена для указанной записи")); notes.delete(n);}
 private void apply(AppointmentNote n, AppointmentNoteRequest r){n.setText(r.text().trim()); n.setAuthor(r.author().trim()); n.setPinned(Boolean.TRUE.equals(r.pinned()));}
}
