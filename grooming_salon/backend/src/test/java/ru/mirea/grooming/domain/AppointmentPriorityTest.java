package ru.mirea.grooming.domain;
import org.junit.jupiter.api.Test; import java.time.OffsetDateTime; import static org.junit.jupiter.api.Assertions.*;
class AppointmentPriorityTest {
 @Test void completedAppointmentHasLowPriority(){Appointment a=new Appointment();a.setStatus(AppointmentStatus.COMPLETED);a.setStartsAt(OffsetDateTime.now().minusDays(2));assertEquals(AppointmentPriority.LOW,a.getPriority());}
 @Test void overdueAppointmentHasHighPriority(){Appointment a=new Appointment();a.setStatus(AppointmentStatus.CONFIRMED);a.setStartsAt(OffsetDateTime.now().minusMinutes(1));assertEquals(AppointmentPriority.HIGH,a.getPriority());}
 @Test void appointmentTomorrowHasNormalPriority(){Appointment a=new Appointment();a.setStatus(AppointmentStatus.NEW);a.setStartsAt(OffsetDateTime.now().plusDays(2));assertEquals(AppointmentPriority.NORMAL,a.getPriority());}
}
