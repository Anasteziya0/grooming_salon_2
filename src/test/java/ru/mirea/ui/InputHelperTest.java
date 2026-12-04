package ru.mirea.ui;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.util.Scanner;
import org.junit.Test;
import ru.mirea.model.GroomingService;

public class InputHelperTest {

    @Test
    public void readMoneyRejectsNonNumericMalformedAndOutOfRangeValues() {
        Scanner scanner = new Scanner("abc\n1e3\n-1\n10.123\n100000000\n2500,50\n");

        BigDecimal result = InputHelper.readMoney(scanner, "");

        assertEquals(new BigDecimal("2500.50"), result);
    }

    @Test
    public void readMoneyAcceptsDatabaseMaximum() {
        BigDecimal result = InputHelper.readMoney(
                new Scanner("99999999.99\n"), "");

        assertEquals(GroomingService.MAX_PRICE, result);
    }

    @Test
    public void readRequiredStringRejectsTextLongerThanLimit() {
        String result = InputHelper.readRequiredString(
                new Scanner("Очень длинное название\nСтрижка\n"), "", 7);

        assertEquals("Стрижка", result);
    }
}
