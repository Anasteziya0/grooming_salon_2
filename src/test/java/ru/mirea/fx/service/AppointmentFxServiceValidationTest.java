package ru.mirea.fx.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.LocalTime;
import org.junit.Test;
import ru.mirea.model.GroomingService;

public class AppointmentFxServiceValidationTest {
    // Проверки данных выполняются до обращения к базе, поэтому DAO для этих тестов не нужен.
    private final AppointmentFxService service = new AppointmentFxService(null);
    private final GroomingService grooming =
            new GroomingService(1L, "Стрижка", 40, new BigDecimal("1000.00"), "");
    private final LocalDate date = LocalDate.of(2026, 11, 2);

    @Test
    public void parsesTimeInHoursAndMinutes() {
        assertEquals(LocalTime.of(14, 30), AppointmentFxService.parseTime("14:30"));
        assertEquals(LocalTime.of(9, 5), AppointmentFxService.parseTime(" 9:05 "));
    }

    @Test
    public void rejectsIncorrectTime() {
        for (String value : new String[]{null, "", "abc", "25:00", "12:75", "12"}) {
            assertInvalid(() -> AppointmentFxService.parseTime(value));
        }
    }

    @Test
    public void rejectsEmptyClientAndPet() {
        assertInvalid(() -> service.save(null, " ", "Бони", "", grooming, date, "10:00"));
        assertInvalid(() -> service.save(null, "Иванова", "", "", grooming, date, "10:00"));
    }

    @Test
    public void rejectsMissingServiceOrDate() {
        assertInvalid(() -> service.save(null, "Иванова", "Бони", "", null, date, "10:00"));
        assertInvalid(() -> service.save(null, "Иванова", "Бони", "", grooming, null, "10:00"));
    }

    @Test
    public void rejectsTimeThatHasAlreadyPassed() {
        // «Сейчас» 30.10.2026 13:39, запись на 11:39 того же дня недопустима.
        Clock now = Clock.fixed(LocalDateTime.of(2026, 10, 30, 13, 39).atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        AppointmentFxService fixed = new AppointmentFxService(null, now);
        LocalDate today = LocalDate.of(2026, 10, 30);
        assertInvalid(() -> fixed.save(null, "Иванова", "Бони", "", grooming, today, "11:39"));
        assertInvalid(() -> fixed.save(null, "Иванова", "Бони", "", grooming, today, "13:38"));
        assertInvalid(() -> fixed.save(null, "Иванова", "Бони", "", grooming, today.minusDays(1), "18:00"));
    }

    @Test
    public void rejectsTooLongText() {
        String tooLong = "x".repeat(256);
        assertInvalid(() -> service.save(null, tooLong, "Бони", "", grooming, date, "10:00"));
        assertInvalid(() -> service.save(null, "Иванова", tooLong, "", grooming, date, "10:00"));
        assertInvalid(() -> service.save(null, "Иванова", "Бони", tooLong, grooming, date, "10:00"));
    }

    private interface ThrowingAction {
        void run() throws Exception;
    }

    private static void assertInvalid(ThrowingAction action) {
        try {
            action.run();
            fail("Ожидалась ошибка проверки данных");
        } catch (IllegalArgumentException expected) {
            // ожидаемая ошибка валидации
        } catch (Exception e) {
            fail("Ожидалась IllegalArgumentException, получено: " + e);
        }
    }
}
