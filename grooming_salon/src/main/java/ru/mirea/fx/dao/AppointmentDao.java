package ru.mirea.fx.dao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ru.mirea.model.Appointment;
import ru.mirea.model.AppointmentStatus;
import java.io.IOException;
import java.sql.SQLException;
import java.time.*;
import java.util.*;

/** Адаптер старого JavaFX DAO к REST API. JDBC из JavaFX больше не используется. */
public class AppointmentDao {
    public record AppointmentRow(long id, String clientName, String clientPhone, String petName, String petSpecies, String petBreed, long serviceId,
                                 String serviceTitle, int durationMinutes, LocalDateTime startTime, AppointmentStatus status) {
        public LocalDateTime endTime() { return startTime.plusMinutes(durationMinutes); }
    }
    public List<AppointmentRow> findAll() throws SQLException {
        try {
            List<AppointmentRow> result = new ArrayList<>();
            int pageNumber = 0;
            while (true) {
                JsonNode page = ApiClient.get("/appointments?archived=false&page=" + pageNumber + "&size=100&sort=startsAt&direction=asc");
                for (JsonNode n : page.path("content")) result.add(map(n));
                int totalPages = page.path("totalPages").asInt(1);
                if (pageNumber + 1 >= totalPages) break;
                pageNumber++;
            }
            return result;
        } catch (IOException e) { throw new SQLException("Не удалось получить записи из Backend: " + e.getMessage(), e); }
    }
    public Optional<AppointmentRow> findConflict(LocalDateTime start, LocalDateTime end, long excludeId) throws SQLException {
        return findAll().stream().filter(a -> a.id() != excludeId && a.startTime().isBefore(end) && a.endTime().isAfter(start)).findFirst();
    }
    public Optional<AppointmentRow> findById(long id) throws SQLException { return findAll().stream().filter(a -> a.id() == id).findFirst(); }
    public int countByService(long serviceId) throws SQLException { return (int)findAll().stream().filter(a -> a.serviceId() == serviceId).count(); }
    public void insert(Appointment a) throws SQLException { save(a, false); }
    public void update(Appointment a) throws SQLException { save(a, true); }
    private void save(Appointment a, boolean update) throws SQLException {
        try {
            JsonNode customers = ApiClient.get("/customers"); JsonNode customer = null;
            for (JsonNode c : customers) if (c.path("fullName").asText().equalsIgnoreCase(a.clientName().trim()) && c.path("phone").asText().equals(a.clientPhone())) { customer = c; break; }
            if (customer == null) {
                ObjectNode c = ApiClient.json().createObjectNode().put("fullName", a.clientName().trim()).put("phone", a.clientPhone());
                customer = ApiClient.post("/customers", c);
            }
            String customerUuid = customer.path("id").asText();
            JsonNode pets = ApiClient.get("/pets?customerId=" + customerUuid); JsonNode pet = null;
            for (JsonNode p : pets) if (p.path("name").asText().equalsIgnoreCase(a.petName().trim())) { pet = p; break; }
            if (pet == null) {
                ObjectNode p = ApiClient.json().createObjectNode(); p.put("name", a.petName().trim()).put("species", a.petSpecies()).put("breed", a.petBreed());
                p.putObject("customer").put("id", customerUuid);
                pet = ApiClient.post("/pets", p);
            } else if (!pet.path("species").asText().equals(a.petSpecies()) || !pet.path("breed").asText("").equals(a.petBreed() == null ? "" : a.petBreed())) {
                ObjectNode p = ApiClient.json().createObjectNode(); p.put("name", a.petName().trim()).put("species", a.petSpecies()).put("breed", a.petBreed());
                p.putObject("customer").put("id", customerUuid);
                pet = ApiClient.put("/pets/" + pet.path("id").asText(), p);
            }
            ObjectNode request = ApiClient.json().createObjectNode().put("customerId", customerUuid).put("petId", pet.path("id").asText())
                    .put("serviceId", ApiIdStore.remote("service", a.serviceId())).put("startsAt", a.startTime().atZone(ZoneId.systemDefault()).toOffsetDateTime().toString())
                    .put("durationMinutes", duration(a.serviceId())).put("status", a.status() == null ? "NEW" : a.status().name());
            String appointmentPath = "/appointments/" + (update ? ApiIdStore.remote("appointment", a.id()) : "");
            if (update) request.put("version", ApiClient.get(appointmentPath).path("version").asLong());
            JsonNode saved = update ? ApiClient.put(appointmentPath, request) : ApiClient.post("/appointments", request);
            ApiIdStore.local("appointment", saved.path("id").asText());
        } catch (Exception e) { throw new SQLException("Не удалось сохранить запись через Backend: " + e.getMessage(), e); }
    }
    private int duration(long serviceId) throws IOException {
        JsonNode services = ApiClient.get("/services");
        for (JsonNode s : services) if (ApiIdStore.local("service", s.path("id").asText()) == serviceId) return s.path("durationMinutes").asInt();
        throw new IOException("Выбранная услуга не найдена в Backend.");
    }
    public void delete(long id) throws SQLException {
        try { ApiClient.delete("/appointments/" + ApiIdStore.remote("appointment", id)); }
        catch (IOException e) { throw new SQLException("Не удалось архивировать запись: " + e.getMessage(), e); }
    }
    private static AppointmentRow map(JsonNode n) {
        JsonNode customer=n.path("customer"), pet=n.path("pet"), service=n.path("service");
        OffsetDateTime starts=OffsetDateTime.parse(n.path("startsAt").asText());
        return new AppointmentRow(ApiIdStore.local("appointment",n.path("id").asText()),customer.path("fullName").asText(),customer.path("phone").asText(),pet.path("name").asText(),pet.path("species").asText(),pet.path("breed").asText(""),
                ApiIdStore.local("service",service.path("id").asText()),service.path("name").asText(),n.path("durationMinutes").asInt(),starts.toLocalDateTime(), AppointmentStatus.valueOf(n.path("status").asText("NEW")));
    }
}
