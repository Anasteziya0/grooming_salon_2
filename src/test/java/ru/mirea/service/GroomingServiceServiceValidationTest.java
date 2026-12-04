package ru.mirea.service;

import static org.junit.Assert.fail;

import java.math.BigDecimal;
import org.junit.Test;
import ru.mirea.model.GroomingService;
import ru.mirea.repository.GroomingServiceJdbcRepository;

public class GroomingServiceServiceValidationTest {
    private final GroomingServiceService service =
            new GroomingServiceService(new GroomingServiceJdbcRepository());

    @Test
    public void rejectsTitleLongerThanDatabaseLimit() {
        assertInvalid(() -> service.addService(
                "x".repeat(GroomingService.MAX_TITLE_LENGTH + 1), 30,
                BigDecimal.TEN, ""));
    }

    @Test
    public void rejectsPriceAboveDatabaseLimit() {
        assertInvalid(() -> service.addService(
                "Стрижка", 30, new BigDecimal("100000000"), ""));
    }

    @Test
    public void rejectsPriceWithMoreThanTwoFractionalDigits() {
        assertInvalid(() -> service.addService(
                "Стрижка", 30, new BigDecimal("10.123"), ""));
    }

    @Test
    public void rejectsDescriptionLongerThanDatabaseLimit() {
        assertInvalid(() -> service.addService(
                "Стрижка", 30, BigDecimal.TEN,
                "x".repeat(GroomingService.MAX_DESCRIPTION_LENGTH + 1)));
    }

    private static void assertInvalid(Runnable action) {
        try {
            action.run();
            fail("Ожидалось IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
        }
    }
}
