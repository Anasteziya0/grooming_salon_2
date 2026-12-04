package ru.mirea.fx.service;

import ru.mirea.model.GroomingService;
import ru.mirea.fx.dao.ServiceDao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

public class GroomingServiceFxService {
    private final ServiceDao dao;

    public GroomingServiceFxService(ServiceDao dao) {
        this.dao = dao;
    }

    public List<GroomingService> getAll() throws SQLException {
        return dao.findAll();
    }

    public void save(Long id, String title, String durationText, String priceText, String description) throws SQLException {
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDescription = description == null ? "" : description.trim();
        if (cleanTitle.isEmpty()) throw new IllegalArgumentException("Введите название услуги.");
        if (cleanTitle.length() > 255) throw new IllegalArgumentException("Название не должно превышать 255 символов.");
        if (cleanDescription.length() > 1000) throw new IllegalArgumentException("Описание не должно превышать 1000 символов.");
        int duration;
        try { duration = Integer.parseInt(durationText.trim()); }
        catch (Exception e) { throw new IllegalArgumentException("Длительность должна быть целым числом."); }
        if (duration < 5 || duration > 600) throw new IllegalArgumentException("Длительность должна быть от 5 до 600 минут.");
        BigDecimal price;
        try { price = new BigDecimal(priceText.trim().replace(',', '.')); }
        catch (Exception e) { throw new IllegalArgumentException("Введите корректную цену."); }
        if (price.signum() < 0 || price.compareTo(new BigDecimal("20000")) > 0)
            throw new IllegalArgumentException("Цена должна быть от 0 до 20 000.");
        try { price = price.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException e) { throw new IllegalArgumentException("Цена может содержать не более двух знаков после запятой."); }
        GroomingService item = new GroomingService(id, cleanTitle, duration, price, cleanDescription);
        if (id == null) dao.insert(item); else dao.update(item);
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
    }
}
