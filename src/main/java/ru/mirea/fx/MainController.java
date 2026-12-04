package ru.mirea.fx;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import ru.mirea.fx.dao.ApiClient;
import com.fasterxml.jackson.databind.JsonNode;
import ru.mirea.fx.dao.AppointmentDao;
import ru.mirea.fx.dao.ServiceDao;
import ru.mirea.fx.service.AppointmentFxService;
import ru.mirea.fx.service.GroomingServiceFxService;
import ru.mirea.model.GroomingService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainController {
    @FXML private TextField searchField;
    @FXML private TextField maxPriceField;
    @FXML private ComboBox<String> durationFilter;
    @FXML private TableView<GroomingService> servicesTable;
    @FXML private TableColumn<GroomingService, String> titleColumn;
    @FXML private TableColumn<GroomingService, Integer> durationColumn;
    @FXML private TableColumn<GroomingService, BigDecimal> priceColumn;
    @FXML private TableColumn<GroomingService, String> descriptionColumn;
    @FXML private Label servicesCountLabel;
    @FXML private Button addServiceButton;
    @FXML private Button editServiceButton;
    @FXML private Button deleteServiceButton;
    @FXML private AppointmentsController appointmentsViewController;

    private final GroomingServiceFxService service = new GroomingServiceFxService(new ServiceDao());
    private final AppointmentFxService appointmentService = new AppointmentFxService(new AppointmentDao());
    private final ObservableList<GroomingService> services = FXCollections.observableArrayList();
    private final FilteredList<GroomingService> filteredServices = new FilteredList<>(services, item -> true);

    @FXML
    private void initialize() {
        titleColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().title()));
        durationColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().durationMinutes()));
        priceColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().price()));
        descriptionColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().description()));
        priceColumn.setComparator(Comparator.naturalOrder());
        durationColumn.setComparator(Comparator.naturalOrder());
        SortedList<GroomingService> sorted = new SortedList<>(filteredServices);
        sorted.comparatorProperty().bind(servicesTable.comparatorProperty());
        servicesTable.setItems(sorted);

        boolean admin = ApiClient.isAdmin();
        addServiceButton.setDisable(!admin);
        editServiceButton.setDisable(!admin);
        deleteServiceButton.setDisable(!admin);
        durationFilter.setItems(FXCollections.observableArrayList("Любая длительность", "До 60 минут", "Более 60 минут"));
        durationFilter.getSelectionModel().selectFirst();
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        maxPriceField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        durationFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        refresh();
    }

    @FXML
    private void refresh() {
        try {
            services.setAll(service.getAll());
            applyFilters();
            servicesCountLabel.setText("Услуг: " + filteredServices.size() + " из " + services.size());
        } catch (Exception e) {
            showError("Не удалось загрузить услуги. Проверьте, что Spring Boot Backend запущен по адресу http://localhost:8080.", e);
        }
    }

    @FXML
    private void resetFilters() {
        searchField.clear();
        maxPriceField.clear();
        durationFilter.getSelectionModel().selectFirst();
        applyFilters();
    }

    private void applyFilters() {
        String query = searchField == null || searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        BigDecimal maxPrice = null;
        String maxText = maxPriceField == null ? "" : maxPriceField.getText().trim().replace(',', '.');
        if (!maxText.isEmpty()) {
            try { maxPrice = new BigDecimal(maxText); }
            catch (NumberFormatException ignored) { maxPrice = null; }
        }
        BigDecimal priceLimit = maxPrice;
        String duration = durationFilter == null ? "Любая длительность" : durationFilter.getValue();
        filteredServices.setPredicate(item -> {
            boolean matchesSearch = query.isEmpty() || item.title().toLowerCase(Locale.ROOT).contains(query)
                    || (item.description() != null && item.description().toLowerCase(Locale.ROOT).contains(query));
            boolean matchesPrice = priceLimit == null || item.price().compareTo(priceLimit) <= 0;
            boolean matchesDuration = "До 60 минут".equals(duration) ? item.durationMinutes() <= 60
                    : "Более 60 минут".equals(duration) ? item.durationMinutes() > 60 : true;
            return matchesSearch && matchesPrice && matchesDuration;
        });
        if (servicesCountLabel != null) servicesCountLabel.setText("Услуг: " + filteredServices.size() + " из " + services.size());
    }

    @FXML
    private void addService() {
        showServiceDialog(null);
    }

    @FXML
    private void editService() {
        GroomingService selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert(Alert.AlertType.INFORMATION, "Выберите услугу", "Для редактирования выберите строку таблицы.");
            return;
        }
        showServiceDialog(selected);
    }

    private void showServiceDialog(GroomingService selected) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle(selected == null ? "Добавление услуги" : "Редактирование услуги");
        dialog.setHeaderText("Введите сведения об услуге");
        ButtonType saveType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, Alerts.CANCEL);

        TextField title = new TextField(selected == null ? "" : selected.title());
        TextField duration = new TextField(selected == null ? "30" : String.valueOf(selected.durationMinutes()));
        TextField price = new TextField(selected == null ? "" : selected.price().toPlainString());
        TextArea description = new TextArea(selected == null ? "" : selected.description());
        description.setPrefRowCount(3);
        description.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.addRow(0, new Label("Название*"), title);
        grid.addRow(1, new Label("Длительность, мин*"), duration);
        grid.addRow(2, new Label("Цена, ₽*"), price);
        grid.addRow(3, new Label("Описание"), description);
        GridPane.setHgrow(title, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(duration, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(price, javafx.scene.layout.Priority.ALWAYS);
        GridPane.setHgrow(description, javafx.scene.layout.Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(520);
        dialog.setResultConverter(button -> button == saveType ? new String[]{title.getText(), duration.getText(), price.getText(), description.getText()} : null);
        dialog.showAndWait().ifPresent(values -> {
            try {
                service.save(selected == null ? null : selected.id(), values[0], values[1], values[2], values[3]);
                refresh();
                appointmentsViewController.reload();
                alert(Alert.AlertType.INFORMATION, "Готово", selected == null ? "Услуга добавлена." : "Изменения сохранены.");
            } catch (Exception e) {
                showError("Не удалось сохранить услугу: " + e.getMessage(), e);
            }
        });
    }

    @FXML
    private void deleteService() {
        GroomingService selected = servicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert(Alert.AlertType.INFORMATION, "Выберите услугу", "Для удаления выберите строку таблицы.");
            return;
        }
        int bookedClients;
        try {
            bookedClients = appointmentService.countForService(selected.id());
        } catch (Exception e) {
            showError("Не удалось проверить записи клиентов на эту услугу.", e);
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Подтверждение удаления");
        confirmation.setHeaderText("Удалить услугу «" + selected.title() + "»?");
        confirmation.getButtonTypes().setAll(ButtonType.OK, Alerts.CANCEL);
        if (bookedClients > 0) {
            confirmation.setContentText("Внимание! На эту услугу записано клиентов: " + bookedClients
                    + ". Если удалить услугу, их записи тоже будут удалены.");
        }
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            service.delete(selected.id());
            refresh();
            appointmentsViewController.reload();
        } catch (Exception e) {
            showError("Не удалось удалить услугу: " + e.getMessage(), e);
        }
    }

    @FXML
    private void showStatistics() {
        List<GroomingService> all = List.copyOf(filteredServices);
        if (all.isEmpty()) {
            alert(Alert.AlertType.INFORMATION, "Статистика", "По текущим фильтрам нет услуг для расчёта.");
            return;
        }
        BigDecimal total = all.stream().map(GroomingService::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal averagePrice = total.divide(BigDecimal.valueOf(all.size()), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal minPrice = all.stream().map(GroomingService::price).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal maxPrice = all.stream().map(GroomingService::price).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        double averageDuration = all.stream().mapToInt(GroomingService::durationMinutes).average().orElse(0);
        long shortServices = all.stream().filter(s -> s.durationMinutes() <= 60).count();
        String text = "1. Количество услуг: " + all.size() + "\n"
                + "2. Средняя цена: " + averagePrice + " ₽\n"
                + "3. Минимальная цена: " + minPrice + " ₽\n"
                + "4. Максимальная цена: " + maxPrice + " ₽\n"
                + "5. Средняя длительность: " + String.format(Locale.forLanguageTag("ru-RU"), "%.1f", averageDuration) + " мин\n"
                + "6. Услуг длительностью до 60 минут: " + shortServices + "\n"
                + "7. Услуг длительностью более 60 минут: " + (all.size() - shortServices);
        alert(Alert.AlertType.INFORMATION, "Статистика услуг", text);
    }

    @FXML
    private void showAnalytics() {
        try {
            JsonNode data = ApiClient.get("/analytics/summary");
            String text = "Всего записей: " + data.path("totalAppointments").asLong() + "\n"
                    + "Активных: " + data.path("activeAppointments").asLong() + "\n"
                    + "В архиве: " + data.path("archivedAppointments").asLong() + "\n"
                    + "Завершено: " + data.path("completedAppointments").asLong() + "\n"
                    + "Отменено: " + data.path("cancelledAppointments").asLong() + "\n"
                    + "Средняя стоимость услуги в записях: " + data.path("averageServicePrice").asText("0") + " ₽\n"
                    + "Выручка по завершённым процедурам: " + data.path("completedRevenue").asText("0") + " ₽\n"
                    + "Средняя длительность: " + data.path("averageDurationMinutes").asText("0") + " мин\n\n"
                    + "По статусам: " + data.path("byStatus") + "\n"
                    + "По услугам: " + data.path("byService") + "\n"
                    + "По приоритетам: " + data.path("byPriority") + "\n"
                    + "По месяцам: " + data.path("byMonth");
            alert(Alert.AlertType.INFORMATION, "Аналитика груминг-салона", text);
        } catch (Exception e) {
            showError("Не удалось загрузить аналитику из Backend.", e);
        }
    }

    @FXML
    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Экспорт текущего набора услуг");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-файл", "*.csv"));
        chooser.setInitialFileName("grooming-services.csv");
        java.io.File file = chooser.showSaveDialog(servicesTable.getScene().getWindow());
        if (file == null) return;
        try {
            StringBuilder csv = new StringBuilder("Название;Длительность (мин);Цена;Описание\r\n");
            for (GroomingService item : filteredServices) {
                csv.append(csv(item.title())).append(';').append(item.durationMinutes()).append(';')
                        .append(item.price()).append(';').append(csv(item.description())).append("\r\n");
            }
            Files.writeString(file.toPath(), "\uFEFF" + csv, StandardCharsets.UTF_8);
            alert(Alert.AlertType.INFORMATION, "Экспорт завершён", "Файл сохранён: " + file.getAbsolutePath());
        } catch (IOException e) {
            showError("Не удалось сохранить CSV-файл.", e);
        }
    }

    private static String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private void showError(String message, Exception exception) {
        alert(Alert.AlertType.ERROR, "Ошибка", message + (exception.getMessage() == null ? "" : "\n" + exception.getMessage()));
    }

    private void alert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Window window = servicesTable == null || servicesTable.getScene() == null ? null : servicesTable.getScene().getWindow();
        if (window != null) alert.initOwner(window);
        alert.showAndWait();
    }
}
