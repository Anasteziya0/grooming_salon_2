package ru.mirea.grooming.audit;
import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Propagation; import org.springframework.transaction.annotation.Transactional; import ru.mirea.grooming.domain.AuditEvent; import ru.mirea.grooming.repository.AuditEventRepository; import java.util.UUID;
@Service public class AuditService {
 private final AuditEventRepository repo; public AuditService(AuditEventRepository r){repo=r;}
 @Transactional(propagation=Propagation.REQUIRES_NEW) public void record(String type,String entity,UUID id,String description,String correlation){if(correlation==null){var attrs=org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();if(attrs instanceof org.springframework.web.context.request.ServletRequestAttributes s)correlation=(String)s.getRequest().getAttribute(ru.mirea.grooming.filter.CorrelationIdFilter.HEADER);}
 Authentication a=SecurityContextHolder.getContext().getAuthentication();String username=a==null?"system":a.getName();UUID uid=null;try{if(username!=null)uid=UUID.fromString(username);}catch(Exception ignored){}repo.save(new AuditEvent(uid,username,type,entity,id,description,correlation));}
}
