package ru.mirea.model;
public record GroomingService(
        Long id,
        String title,
        int durationMinutes,
        java.math.BigDecimal price,
        String description) {

    public static final int MAX_TITLE_LENGTH = 255;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final java.math.BigDecimal MAX_PRICE = new java.math.BigDecimal("99999999.99");
}
