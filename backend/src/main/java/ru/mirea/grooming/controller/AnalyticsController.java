package ru.mirea.grooming.controller;
import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/analytics") public class AnalyticsController {
 private final JdbcTemplate jdbc; public AnalyticsController(JdbcTemplate jdbc){this.jdbc=jdbc;}
 @GetMapping("/summary") public Map<String,Object> summary(){
  Long total=jdbc.queryForObject("select count(*) from appointment",Long.class);
  Long active=jdbc.queryForObject("select count(*) from appointment where archived=false",Long.class);
  Long archived=jdbc.queryForObject("select count(*) from appointment where archived=true",Long.class);
  Long completed=jdbc.queryForObject("select count(*) from appointment where archived=false and status='COMPLETED'",Long.class);
  Long cancelled=jdbc.queryForObject("select count(*) from appointment where archived=false and status='CANCELLED'",Long.class);
  BigDecimal averagePrice=jdbc.queryForObject("select coalesce(avg(gs.price),0) from appointment a join grooming_service gs on gs.id=a.service_id where a.archived=false",BigDecimal.class);
  BigDecimal revenue=jdbc.queryForObject("select coalesce(sum(gs.price),0) from appointment a join grooming_service gs on gs.id=a.service_id where a.archived=false and a.status='COMPLETED'",BigDecimal.class);
  BigDecimal averageDuration=jdbc.queryForObject("select coalesce(avg(duration_minutes),0) from appointment where archived=false",BigDecimal.class);
  Map<String,Long> byStatus=new LinkedHashMap<>();jdbc.query("select status,count(*) from appointment where archived=false group by status order by status",rs->{byStatus.put(rs.getString(1),rs.getLong(2));});
  Map<String,Long> byService=new LinkedHashMap<>();jdbc.query("select gs.name,count(*) from appointment a join grooming_service gs on gs.id=a.service_id where a.archived=false group by gs.name order by count(*) desc",rs->{byService.put(rs.getString(1),rs.getLong(2));});
  Map<String,Long> byPriority=new LinkedHashMap<>();jdbc.query("select case when status in ('COMPLETED','CANCELLED') then 'LOW' when starts_at < NOW() then 'HIGH' when starts_at < NOW() + INTERVAL '24 hours' then 'MEDIUM' else 'NORMAL' end as priority,count(*) from appointment where archived=false group by priority order by priority",rs->{byPriority.put(rs.getString(1),rs.getLong(2));});
  Map<String,Long> byMonth=new LinkedHashMap<>();jdbc.query("select to_char(starts_at,'YYYY-MM') as month,count(*) from appointment where archived=false group by month order by month desc limit 12",rs->{byMonth.put(rs.getString(1),rs.getLong(2));});
  return Map.ofEntries(Map.entry("totalAppointments",total),Map.entry("activeAppointments",active),Map.entry("archivedAppointments",archived),Map.entry("completedAppointments",completed),Map.entry("cancelledAppointments",cancelled),Map.entry("averageServicePrice",averagePrice),Map.entry("completedRevenue",revenue),Map.entry("averageDurationMinutes",averageDuration),Map.entry("byStatus",byStatus),Map.entry("byService",byService),Map.entry("byPriority",byPriority),Map.entry("byMonth",byMonth));
 }
}
