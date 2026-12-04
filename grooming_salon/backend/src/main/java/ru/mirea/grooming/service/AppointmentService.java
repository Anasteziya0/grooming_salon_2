package ru.mirea.grooming.service;
import org.springframework.data.domain.*; import org.springframework.data.jpa.domain.Specification; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import ru.mirea.grooming.domain.*; import ru.mirea.grooming.dto.AppointmentRequest; import ru.mirea.grooming.repository.*;
import jakarta.persistence.criteria.JoinType; import java.time.OffsetDateTime; import java.util.*;
@Service public class AppointmentService {
 private final AppointmentRepository appointments; private final CustomerRepository customers; private final PetRepository pets; private final GroomingServiceRepository services;
 public AppointmentService(AppointmentRepository a,CustomerRepository c,PetRepository p,GroomingServiceRepository s){appointments=a;customers=c;pets=p;services=s;}
 @Transactional(readOnly=true) public Page<Appointment> list(String q, Boolean archived, AppointmentStatus status, UUID customerId, UUID petId, UUID serviceId, OffsetDateTime from, OffsetDateTime to, AppointmentPriority priority, String tag, Integer minDuration, Integer maxDuration, int page, int size, String sort, String direction){
  if(minDuration!=null&&minDuration<0||maxDuration!=null&&maxDuration<0)throw new IllegalArgumentException("Длительность не может быть отрицательной"); if(minDuration!=null&&maxDuration!=null&&minDuration>maxDuration)throw new IllegalArgumentException("Минимальная длительность больше максимальной"); if(page<0) throw new IllegalArgumentException("Номер страницы не может быть отрицательным"); if(size<1||size>100) throw new IllegalArgumentException("Размер страницы должен быть от 1 до 100");
  Set<String> allowed=Set.of("startsAt","createdAt","updatedAt","status","appointmentCode"); if(!allowed.contains(sort)) throw new IllegalArgumentException("Недопустимое поле сортировки");
  Sort.Direction dir; try{dir=Sort.Direction.fromString(direction);}catch(Exception e){throw new IllegalArgumentException("Направление сортировки должно быть asc или desc");}
  Specification<Appointment> spec=(root,query,cb)->{if(query.getResultType()!=Long.class && query.getResultType()!=long.class){root.fetch("customer",JoinType.LEFT);root.fetch("pet",JoinType.LEFT);root.fetch("service",JoinType.LEFT);query.distinct(true);}var p=cb.conjunction();
   if(archived!=null)p=cb.and(p,cb.equal(root.get("archived"),archived)); if(status!=null)p=cb.and(p,cb.equal(root.get("status"),status)); if(priority!=null){var now=OffsetDateTime.now();var terminal=cb.or(cb.equal(root.get("status"),AppointmentStatus.COMPLETED),cb.equal(root.get("status"),AppointmentStatus.CANCELLED));switch(priority){case LOW -> p=cb.and(p,terminal);case HIGH -> p=cb.and(p,cb.and(cb.lessThan(root.get("startsAt"),now),cb.not(terminal)));case MEDIUM -> p=cb.and(p,cb.and(cb.greaterThanOrEqualTo(root.get("startsAt"),now),cb.lessThan(root.get("startsAt"),now.plusHours(24)),cb.not(terminal)));case NORMAL -> p=cb.and(p,cb.and(cb.greaterThanOrEqualTo(root.get("startsAt"),now.plusHours(24)),cb.not(terminal)));}}
   if(customerId!=null)p=cb.and(p,cb.equal(root.get("customer").get("id"),customerId)); if(petId!=null)p=cb.and(p,cb.equal(root.get("pet").get("id"),petId)); if(serviceId!=null)p=cb.and(p,cb.equal(root.get("service").get("id"),serviceId));
   if(from!=null)p=cb.and(p,cb.greaterThanOrEqualTo(root.get("startsAt"),from)); if(to!=null)p=cb.and(p,cb.lessThanOrEqualTo(root.get("startsAt"),to)); if(minDuration!=null)p=cb.and(p,cb.greaterThanOrEqualTo(root.get("durationMinutes"),minDuration)); if(maxDuration!=null)p=cb.and(p,cb.lessThanOrEqualTo(root.get("durationMinutes"),maxDuration)); if(tag!=null&&!tag.isBlank()){var tags=root.join("tags",JoinType.LEFT);p=cb.and(p,cb.equal(tags,tag.trim().toLowerCase(Locale.ROOT)));}
   if(q!=null&&!q.isBlank()){String pattern="%"+q.trim().toLowerCase(Locale.ROOT)+"%";var customer=root.join("customer",JoinType.LEFT);var pet=root.join("pet",JoinType.LEFT);p=cb.and(p,cb.or(cb.like(cb.lower(root.get("appointmentCode")),pattern),cb.like(cb.lower(customer.get("fullName")),pattern),cb.like(cb.lower(customer.get("phone")),pattern),cb.like(cb.lower(pet.get("name")),pattern)));} return p;};
  return appointments.findAll(spec,PageRequest.of(page,size,Sort.by(dir,sort)));
 }
 @Transactional(readOnly=true) public Appointment get(UUID id){return appointments.findById(id).orElseThrow(()->new NoSuchElementException("Запись не найдена: "+id));}
 @Transactional public Appointment create(AppointmentRequest r){Appointment a=new Appointment(); apply(a,r);return appointments.save(a);}
 @Transactional public Appointment update(UUID id,AppointmentRequest r){Appointment a=get(id);if(r.version()==null)throw new IllegalArgumentException("Для изменения записи обязательно передайте version");if(r.version()!=a.getVersion())throw new IllegalStateException("Запись была изменена другим пользователем. Обновите данные и повторите операцию.");apply(a,r);return appointments.save(a);}
 private void apply(Appointment a,AppointmentRequest r){
  Customer c=customers.findById(r.customerId()).orElseThrow(()->new NoSuchElementException("Клиент не найден"));
  Pet p=pets.findById(r.petId()).orElseThrow(()->new NoSuchElementException("Питомец не найден"));
  if(c.isArchived())throw new IllegalArgumentException("Нельзя записать архивного клиента");
  if(p.isArchived())throw new IllegalArgumentException("Нельзя записать архивного питомца");
  if(!p.getCustomer().getId().equals(c.getId()))throw new IllegalArgumentException("Питомец не принадлежит выбранному клиенту");
  GroomingServiceEntity groomingService=services.findById(r.serviceId()).orElseThrow(()->new NoSuchElementException("Услуга не найдена"));
  if(!groomingService.isActive())throw new IllegalArgumentException("Услуга отключена");
  AppointmentStatus nextStatus=r.status()==null?AppointmentStatus.NEW:r.status();
  OffsetDateTime requestedStart=r.startsAt();
  OffsetDateTime requestedEnd=requestedStart.plusMinutes(r.durationMinutes());
  if(nextStatus!=AppointmentStatus.CANCELLED && nextStatus!=AppointmentStatus.NO_SHOW && nextStatus!=AppointmentStatus.COMPLETED){
   for(Appointment existing:appointments.findAll()){
    if(existing.getId()!=null && existing.getId().equals(a.getId()))continue;
    if(existing.isArchived() || existing.getStatus()==AppointmentStatus.CANCELLED || existing.getStatus()==AppointmentStatus.NO_SHOW || existing.getStatus()==AppointmentStatus.COMPLETED)continue;
    OffsetDateTime existingEnd=existing.getStartsAt().plusMinutes(existing.getDurationMinutes());
    if(requestedStart.isBefore(existingEnd) && requestedEnd.isAfter(existing.getStartsAt()))
     throw new IllegalStateException("Это время уже занято записью "+existing.getAppointmentCode()+". Выберите другой интервал.");
   }
  }
  a.setCustomer(c);a.setPet(p);a.setService(groomingService);a.setStartsAt(requestedStart);a.setDurationMinutes(r.durationMinutes());a.setStatus(nextStatus);a.setComment(r.comment());
 }

 @Transactional public ru.mirea.grooming.dto.BulkOperationResponse bulk(ru.mirea.grooming.dto.BulkAppointmentRequest request){
  if(request.action()==null) throw new IllegalArgumentException("Не указано действие массовой операции");
  if(request.action()==ru.mirea.grooming.dto.BulkAppointmentRequest.Action.CHANGE_STATUS && request.status()==null) throw new IllegalArgumentException("Для смены статуса укажите status");
  if((request.action()==ru.mirea.grooming.dto.BulkAppointmentRequest.Action.ADD_TAG||request.action()==ru.mirea.grooming.dto.BulkAppointmentRequest.Action.REMOVE_TAG) && (request.tag()==null||request.tag().isBlank()||request.tag().length()>40)) throw new IllegalArgumentException("Укажите тег длиной от 1 до 40 символов");
  List<UUID> succeeded=new ArrayList<>(); Map<UUID,String> failed=new LinkedHashMap<>();
  for(UUID id:new LinkedHashSet<>(request.ids())) try {Appointment a=get(id); switch(request.action()){
   case ARCHIVE -> a.setArchived(true); case RESTORE -> a.setArchived(false); case CHANGE_STATUS -> a.setStatus(request.status());
   case ADD_TAG -> a.getTags().add(request.tag().trim().toLowerCase(Locale.ROOT)); case REMOVE_TAG -> a.getTags().remove(request.tag().trim().toLowerCase(Locale.ROOT)); }
   appointments.save(a); succeeded.add(id);
  } catch(NoSuchElementException ex){failed.put(id,ex.getMessage());} catch(RuntimeException ex){failed.put(id,"Не удалось выполнить операцию");}
  return new ru.mirea.grooming.dto.BulkOperationResponse(succeeded,failed);
 }
 @Transactional public void archive(UUID id){Appointment a=get(id);a.setArchived(true);appointments.save(a);}
 @Transactional public void restore(UUID id){Appointment a=get(id);a.setArchived(false);appointments.save(a);}
}
