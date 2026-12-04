package ru.mirea.fx.service;

import ru.mirea.fx.dao.AppointmentDao;
import ru.mirea.fx.dao.AppointmentDao.AppointmentRow;
import ru.mirea.model.Appointment;
import ru.mirea.model.AppointmentStatus;
import ru.mirea.model.GroomingService;

import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class AppointmentFxService {
    private static final DateTimeFormatter TIME_INPUT = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter DATE_TIME_VIEW = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter TIME_VIEW = DateTimeFormatter.ofPattern("HH:mm");
    private static final int MAX_TEXT_LENGTH = 255;

    private final AppointmentDao dao;
    private final Clock clock;

    public AppointmentFxService(AppointmentDao dao) {
        this(dao, Clock.systemDefaultZone());
    }

    AppointmentFxService(AppointmentDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    public List<AppointmentRow> getAll() throws SQLException {
        return dao.findAll();
    }

    public int countForService(long serviceId) throws SQLException {
        return dao.countByService(serviceId);
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
    }

    public void save(Long id, String clientName, String petName, String petBreed, GroomingService service,
                     LocalDate date, String timeText) throws SQLException {
        save(id, clientName, "00000", petName, "Не указан", petBreed, service, date, timeText);
    }

    public void save(Long id, String clientName, String clientPhone, String petName, String petSpecies,
                     String petBreed, GroomingService service, LocalDate date, String timeText) throws SQLException {
        save(id, clientName, clientPhone, petName, petSpecies, petBreed, service, date, timeText, AppointmentStatus.NEW);
    }

    public void save(Long id, String clientName, String clientPhone, String petName, String petSpecies,
                     String petBreed, GroomingService service, LocalDate date, String timeText, AppointmentStatus status) throws SQLException {
        String client = clean(clientName);
        String phone = clean(clientPhone);
        String species = clean(petSpecies);
        if (phone.isEmpty()) phone = "00000";
        if (species.isEmpty()) species = "Не указан";
        String pet = clean(petName);
        String breed = clean(petBreed);
        if (client.isEmpty()) throw new IllegalArgumentException("Введите имя клиента.");
        if (client.length() > 120) throw new IllegalArgumentException("Имя клиента не должно превышать 120 символов.");
        if (!phone.matches("[+0-9()\\- ]{5,32}")) throw new IllegalArgumentException("Телефон должен содержать от 5 до 32 символов: цифры, пробелы, +, скобки или дефис.");
        if (species.isEmpty() || species.length() > 60) throw new IllegalArgumentException("Укажите вид животного (до 60 символов).");
        if (pet.isEmpty()) throw new IllegalArgumentException("Введите кличку питомца.");
        if (pet.length() > MAX_TEXT_LENGTH) throw new IllegalArgumentException("Кличка питомца не должна превышать 255 символов.");
        if (breed.length() > 100) throw new IllegalArgumentException("Порода не должна превышать 100 символов.");
        if (service == null) throw new IllegalArgumentException("Выберите услугу.");
        if (date == null) throw new IllegalArgumentException("Выберите дату записи.");
        LocalTime time = parseTime(timeText);

        LocalDateTime start = LocalDateTime.of(date, time);
        checkNotInPast(id, start);
        LocalDateTime end = start.plusMinutes(service.durationMinutes());
        Optional<AppointmentRow> conflict = (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.NO_SHOW || status == AppointmentStatus.COMPLETED)
                ? Optional.empty() : dao.findConflict(start, end, id == null ? 0 : id);
        if (conflict.isPresent()) {
            AppointmentRow other = conflict.get();
            throw new IllegalArgumentException("В это время уже записан другой клиент: " + other.clientName()
                    + ", " + other.startTime().format(DATE_TIME_VIEW) + "–" + other.endTime().format(TIME_VIEW)
                    + " («" + other.serviceTitle() + "»). Выберите другое время.");
        }

        Appointment item = new Appointment(id, client, phone, pet, species, breed.isEmpty() ? null : breed, service.id(), start, status == null ? AppointmentStatus.NEW : status);
        if (id == null) dao.insert(item); else dao.update(item);
    }

    /**
     * Нельзя назначить время, которое уже прошло. Исключение: при редактировании существующей записи
     * без переноса времени (например, можно поправить кличку в уже выполненной записи).
     */
    private void checkNotInPast(Long id, LocalDateTime start) throws SQLException {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
        if (!start.isBefore(now)) return;
        if (id != null) {
            Optional<AppointmentRow> existing = dao.findById(id);
            if (existing.isPresent() && existing.get().startTime().equals(start)) return;
        }
        throw new IllegalArgumentException("Нельзя записать клиента на время, которое уже прошло.");
    }

    static LocalTime parseTime(String text) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Укажите время записи в формате ЧЧ:ММ, например 14:30.");
        try {
            return LocalTime.parse(value, TIME_INPUT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Время указано неверно. Используйте формат ЧЧ:ММ, например 14:30.");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
