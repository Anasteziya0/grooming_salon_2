package ru.mirea.service;
import ru.mirea.model.GroomingService;
import ru.mirea.repository.GroomingServiceJdbcRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
public class GroomingServiceService {
    private final GroomingServiceJdbcRepository repository;
    public GroomingServiceService(GroomingServiceJdbcRepository repository) {
        this.repository = repository;
    }
    public List<GroomingService> getAllServices() {
        return repository.findAll();
    }
    public void addService(GroomingService service) {
        validateService(service);
        repository.save(service);
    }
    public void addService(String title, int durationMinutes, BigDecimal price, String description) {
        validateServiceFields(title, durationMinutes, price, description);
        GroomingService service = new GroomingService(null, title.trim(), durationMinutes, price,
                description == null ? "" : description.trim());
        repository.save(service);
    }
    public Optional<GroomingService> getServiceById(Long id) {
        return repository.findById(id);
    }
    public boolean updateService(Long id, String title, int durationMinutes, BigDecimal price, String description) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
        validateServiceFields(title, durationMinutes, price, description);
        GroomingService updated = new GroomingService(id, title.trim(), durationMinutes, price,
                description == null ? "" : description.trim());
        return repository.update(updated);
    }
    public boolean deleteService(Long id) {
        return repository.deleteById(id);
    }
    private void validateService(GroomingService service) {
        if (service == null) {
            throw new IllegalArgumentException("Услуга не может быть null");
        }
        validateServiceFields(service.title(), service.durationMinutes(), service.price(), service.description());
    }

    private static void validateServiceFields(String title, int durationMinutes, BigDecimal price, String description) {
        String normalizedTitle = title == null ? "" : title.trim();
        String normalizedDescription = description == null ? "" : description.trim();

        if (normalizedTitle.isEmpty()) {
            throw new IllegalArgumentException("Название услуги не может быть пустым");
        }
        if (normalizedTitle.codePointCount(0, normalizedTitle.length()) > GroomingService.MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Название услуги не должно превышать "
                    + GroomingService.MAX_TITLE_LENGTH + " символов");
        }
        if (normalizedDescription.codePointCount(0, normalizedDescription.length())
                > GroomingService.MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Описание не должно превышать "
                    + GroomingService.MAX_DESCRIPTION_LENGTH + " символов");
        }
        if (price == null) {
            throw new IllegalArgumentException("Цена не может быть пустой");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        if (price.compareTo(GroomingService.MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Цена не должна превышать "
                    + GroomingService.MAX_PRICE + " руб.");
        }
        if (price.scale() > 2) {
            throw new IllegalArgumentException("Цена должна содержать не более двух знаков после запятой");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Длительность должна быть больше 0");
        }
    }
}