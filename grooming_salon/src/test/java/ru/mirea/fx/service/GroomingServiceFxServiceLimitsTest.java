package ru.mirea.fx.service;

import static org.junit.Assert.fail;

import org.junit.Test;

public class GroomingServiceFxServiceLimitsTest {
    // Проверки данных выполняются до обращения к базе, поэтому DAO для этих тестов не нужен.
    private final GroomingServiceFxService service = new GroomingServiceFxService(null);

    @Test
    public void rejectsPriceAbove20000() {
        assertInvalid("20000.01", "30");
    }

    @Test
    public void rejectsDurationAbove500Minutes() {
        assertInvalid("1000", "501");
    }

    @Test
    public void rejectsZeroDurationAndNegativePrice() {
        assertInvalid("1000", "0");
        assertInvalid("-1", "30");
    }

    private void assertInvalid(String price, String duration) {
        try {
            service.save(null, "Стрижка", duration, price, "");
            fail("Ожидалась ошибка проверки данных");
        } catch (IllegalArgumentException expected) {
            // ожидаемая ошибка валидации
        } catch (Exception e) {
            fail("Ожидалась IllegalArgumentException, получено: " + e);
        }
    }
}
