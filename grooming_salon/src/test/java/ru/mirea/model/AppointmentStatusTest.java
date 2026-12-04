package ru.mirea.model;

import static org.junit.Assert.assertEquals;

import java.time.LocalDateTime;
import org.junit.Test;

public class AppointmentStatusTest {
    private final LocalDateTime start = LocalDateTime.of(2026, 10, 30, 14, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 10, 30, 14, 40);

    @Test
    public void beforeStartIsNew() {
        assertEquals(AppointmentStatus.NEW, AppointmentStatus.of(start, end, start.minusMinutes(1)));
    }

    @Test
    public void betweenStartAndEndIsInProgress() {
        assertEquals(AppointmentStatus.IN_PROGRESS, AppointmentStatus.of(start, end, start));
        assertEquals(AppointmentStatus.IN_PROGRESS, AppointmentStatus.of(start, end, end.minusMinutes(1)));
    }

    @Test
    public void afterEndIsCompleted() {
        assertEquals(AppointmentStatus.COMPLETED, AppointmentStatus.of(start, end, end));
        assertEquals(AppointmentStatus.COMPLETED, AppointmentStatus.of(start, end, end.plusDays(1)));
    }
}
