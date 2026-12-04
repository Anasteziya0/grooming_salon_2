package ru.mirea.fx.dao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.time.Duration;

/** Общий HTTP-клиент JavaFX -> Spring Boot REST API. */
public final class ApiClient {
    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final String BASE = System.getenv().getOrDefault("GROOMING_API_URL", "http://localhost:8080/api");
    private static volatile String accessToken;
    private static volatile String refreshToken;
    private static volatile String currentRole;
    private ApiClient() {}
    public static ObjectMapper json() { return JSON; }
    public static boolean authenticated() { return accessToken != null; }
    public static String role() { return currentRole == null ? "VIEWER" : currentRole; }
    public static boolean canEdit() { return "EDITOR".equals(role()) || "ADMIN".equals(role()); }
    public static boolean isAdmin() { return "ADMIN".equals(role()); }
    public static JsonNode login(String email, String password) throws IOException, InterruptedException {
        ObjectNode body = JSON.createObjectNode().put("email", email).put("password", password);
        JsonNode result = send("POST", "/auth/login", body, false);
        accessToken = result.path("accessToken").asText(); refreshToken = result.path("refreshToken").asText(); currentRole = result.path("user").path("role").asText("VIEWER");
        if (accessToken.isBlank()) throw new IOException("Сервер не вернул токен доступа.");
        return result.path("user");
    }
    public static void changePassword(String currentPassword, String newPassword) throws IOException {
        try {
            JsonNode result = send("POST", "/auth/change-password", JSON.createObjectNode().put("currentPassword", currentPassword).put("newPassword", newPassword), true);
            accessToken = result.path("accessToken").asText();
            refreshToken = result.path("refreshToken").asText();
            currentRole = result.path("user").path("role").asText(role());
            if (accessToken.isBlank() || refreshToken.isBlank()) throw new IOException("Сервер не вернул новую авторизационную сессию.");
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Запрос прерван", e); }
    }
    public static void logout() {
        try { if (refreshToken != null) send("POST", "/auth/logout", JSON.createObjectNode().put("refreshToken", refreshToken), false); }
        catch (Exception ignored) {} finally { accessToken = null; refreshToken = null; currentRole = null; }
    }
    public static JsonNode get(String path) throws IOException { return request("GET", path, null); }
    public static JsonNode post(String path, JsonNode body) throws IOException { return request("POST", path, body); }
    public static JsonNode put(String path, JsonNode body) throws IOException { return request("PUT", path, body); }
    public static void delete(String path) throws IOException { request("DELETE", path, null); }

    public static void downloadCsv(String path, Path target) throws IOException {
        try {
            HttpResponse<byte[]> response = binaryRequest(path, null, null);
            if (response.statusCode() == 401 && refreshToken != null) {
                refreshSession();
                response = binaryRequest(path, null, null);
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new IOException("Не удалось скачать CSV (HTTP " + response.statusCode() + ")");
            Files.write(target, response.body());
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Загрузка CSV прервана", e); }
    }

    public static JsonNode uploadCsv(String path, Path file, Map<String, String> parameters) throws IOException {
        try {
            byte[] content = Files.readAllBytes(file);
            String boundary = "----GroomingSalon" + java.util.UUID.randomUUID().toString().replace("-", "");
            HttpResponse<String> response = uploadRequest(path, content, file.getFileName().toString(), parameters, boundary);
            if (response.statusCode() == 401 && refreshToken != null) {
                refreshSession();
                response = uploadRequest(path, content, file.getFileName().toString(), parameters, boundary);
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String message = response.body();
                try { message = JSON.readTree(message).path("message").asText(message); } catch (Exception ignored) {}
                throw new IOException("REST API (HTTP " + response.statusCode() + "): " + message);
            }
            return JSON.readTree(response.body());
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Отправка CSV прервана", e); }
    }

    private static HttpResponse<byte[]> binaryRequest(String path, byte[] body, String contentType) throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(60)).header("Accept", "text/csv");
        if (accessToken != null) b.header("Authorization", "Bearer " + accessToken);
        if (contentType != null) b.header("Content-Type", contentType);
        return HTTP.send(b.GET().build(), HttpResponse.BodyHandlers.ofByteArray());
    }

    private static HttpResponse<String> uploadRequest(String path, byte[] file, String filename, Map<String,String> parameters, String boundary) throws IOException, InterruptedException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (var entry : parameters.entrySet()) {
            out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n\r\n" + entry.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
        }
        out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"" + filename.replace("\"", "") + "\"\r\nContent-Type: text/csv\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(file);
        out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(60)).header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary);
        if (accessToken != null) b.header("Authorization", "Bearer " + accessToken);
        return HTTP.send(b.POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray())).build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static void refreshSession() throws IOException, InterruptedException {
        JsonNode refreshed = send("POST", "/auth/refresh", JSON.createObjectNode().put("refreshToken", refreshToken), false);
        accessToken = refreshed.path("accessToken").asText();
        refreshToken = refreshed.path("refreshToken").asText();
        currentRole = refreshed.path("user").path("role").asText(role());
        if (accessToken.isBlank() || refreshToken.isBlank()) throw new IOException("Не удалось обновить сессию.");
    }

    private static JsonNode request(String method, String path, JsonNode body) throws IOException {
        try { return send(method, path, body, true); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Запрос к серверу прерван", e); }
    }
    private static JsonNode send(String method, String path, JsonNode body, boolean auth) throws IOException, InterruptedException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(20)).header("Accept", "application/json");
        if (auth && accessToken != null) b.header("Authorization", "Bearer " + accessToken);
        if (body != null) b.header("Content-Type", "application/json; charset=utf-8");
        HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body), StandardCharsets.UTF_8);
        HttpResponse<String> response = HTTP.send(b.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() == 401 && auth && refreshToken != null) {
            refreshSession();
            return send(method, path, body, true);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String message = response.body();
            try { JsonNode error = JSON.readTree(message); message = error.path("message").asText(message); } catch (Exception ignored) {}
            throw new IOException("REST API (HTTP " + response.statusCode() + "): " + message);
        }
        if (response.body() == null || response.body().isBlank()) return JSON.createObjectNode();
        return JSON.readTree(response.body());
    }
}
