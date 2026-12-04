package ru.mirea.fx.dao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ru.mirea.model.GroomingService;
import java.io.IOException;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** DAO-совместимый адаптер, работающий только через Spring Boot REST API. */
public class ServiceDao {
    public List<GroomingService> findAll() throws SQLException {
        try {
            JsonNode data = ApiClient.get("/services"); List<GroomingService> result = new ArrayList<>();
            for (JsonNode n : data) result.add(map(n));
            return result;
        } catch (IOException e) { throw new SQLException("Не удалось получить услуги из Backend: " + e.getMessage(), e); }
    }
    public void insert(GroomingService s) throws SQLException { save(s, false); }
    public void update(GroomingService s) throws SQLException { save(s, true); }
    private void save(GroomingService s, boolean update) throws SQLException {
        try {
            ObjectNode body = ApiClient.json().createObjectNode().put("name", s.title()).put("durationMinutes", s.durationMinutes()).put("price", s.price()).put("description", s.description()).put("active", true);
            JsonNode result = update ? ApiClient.put("/services/" + ApiIdStore.remote("service", s.id()), body) : ApiClient.post("/services", body);
            ApiIdStore.local("service", result.path("id").asText());
        } catch (Exception e) { throw new SQLException("Не удалось сохранить услугу в Backend: " + e.getMessage(), e); }
    }
    public void delete(long id) throws SQLException {
        try { ApiClient.delete("/services/" + ApiIdStore.remote("service", id)); }
        catch (IOException e) { throw new SQLException("Не удалось отключить услугу: " + e.getMessage(), e); }
    }
    private static GroomingService map(JsonNode n) {
        return new GroomingService(ApiIdStore.local("service", n.path("id").asText()), n.path("name").asText(),
                n.path("durationMinutes").asInt(), new BigDecimal(n.path("price").asText("0")), n.path("description").asText(""));
    }
}
