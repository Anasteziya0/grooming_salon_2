package ru.mirea.analytics;
import ru.mirea.model.GroomingService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
public class GroomingAnalytics {
    public List<GroomingService> findServicesCheaperThan(List<GroomingService> services, BigDecimal maxPrice) {
        if (maxPrice == null) {
            throw new IllegalArgumentException("Максимальная цена не может быть пустой.");
        }
        return services.stream()
                .filter(s -> s.price() != null && s.price().compareTo(maxPrice) <= 0)
                .sorted(Comparator.comparing(GroomingService::price))
                .toList();
    }
    public BigDecimal calculateAveragePrice(List<GroomingService> services) {
        if (services == null || services.isEmpty()) {
            return BigDecimal.ZERO;
        }
        double avg = services.stream()
                .filter(s -> s.price() != null)
                .mapToDouble(s -> s.price().doubleValue())
                .average()
                .orElse(0.0);
        return BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);
    }
    public BigDecimal calculateMedianPrice(List<GroomingService> services) {
        if (services == null || services.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<BigDecimal> prices = services.stream()
                .map(GroomingService::price)
                .filter(price -> price != null)
                .sorted()
                .toList();
        if (prices.isEmpty()) {
            return BigDecimal.ZERO;
        }
        int middle = prices.size() / 2;
        if (prices.size() % 2 == 0) {
            BigDecimal left = prices.get(middle - 1);
            BigDecimal right = prices.get(middle);
            return left.add(right).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
        return prices.get(middle).setScale(2, RoundingMode.HALF_UP);
    }
    public Map<String, List<GroomingService>> groupByDuration(List<GroomingService> services) {
        return services.stream()
                .collect(Collectors.groupingBy(
                        s -> s.durationMinutes() < 60 ? "Короткие (< 60 мин)" : "Долгие (>= 60 мин)"));
    }

    public List<GroomingService> searchByKeyword(List<GroomingService> services, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String normalizedKeyword = keyword.trim().toLowerCase();

        return services.stream()
                .filter(s -> s.title() != null && s.title().toLowerCase().contains(normalizedKeyword)
                        || s.description() != null && s.description().toLowerCase().contains(normalizedKeyword))
                .toList();
    }
    public GroomingService getLongestService(List<GroomingService> services) {

        if (services == null || services.isEmpty()) {
            return null;
        }

        return services.stream()
                .max(Comparator.comparingInt(GroomingService::durationMinutes))
                .orElse(null);
    }
    public void printServicesByDurationCategory(List<GroomingService> services) {
        System.out.println("--- Группировка по длительности ---");
        groupByDuration(services).forEach((category, list) -> {
            System.out.println(category + ":");
            list.forEach(s -> System.out.println("  - " + s.title() + " (" + s.durationMinutes() + " мин)"));
        });
    }
}