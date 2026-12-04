package ru.mirea.fx;

import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;
import ru.mirea.fx.dao.ApiClient;
import ru.mirea.fx.dao.AppointmentDao;
import ru.mirea.fx.dao.AppointmentDao.AppointmentRow;
import ru.mirea.fx.dao.ServiceDao;
import ru.mirea.fx.service.AppointmentFxService;
import ru.mirea.model.GroomingService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.io.File;

/** Контроллер вкладки «Записи клиентов». */
public class AppointmentsController {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private TableView<AppointmentRow> appointmentsTable;
    @FXML private Button addAppointmentButton;
    @FXML private Button editAppointmentButton;
    @FXML private Button deleteAppointmentButton;
    @FXML private Button importCsvButton;
    @FXML private TableColumn<AppointmentRow, Number> idColumn;
    @FXML private TableColumn<AppointmentRow, LocalDateTime> startColumn;
    @FXML private TableColumn<AppointmentRow, String> endColumn;
    @FXML private TableColumn<AppointmentRow, String> clientColumn;
    @FXML private TableColumn<AppointmentRow, String> petColumn;
    @FXML private TableColumn<AppointmentRow, String> breedColumn;
    @FXML private TableColumn<AppointmentRow, String> serviceColumn;
    @FXML private TableColumn<AppointmentRow, ru.mirea.model.AppointmentStatus> statusColumn;

    private final AppointmentFxService service = new AppointmentFxService(new AppointmentDao());
    private final ServiceDao serviceDao = new ServiceDao();

    @FXML
    private void initialize() {
        boolean canEdit = ApiClient.canEdit();
        addAppointmentButton.setDisable(!canEdit);
        editAppointmentButton.setDisable(!canEdit);
        deleteAppointmentButton.setDisable(!canEdit);
        importCsvButton.setDisable(!canEdit);
        idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().id()));
        startColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().startTime()));
        startColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(DATE_TIME));
            }
        });
        endColumn.setCellValueFactory(data -> {
            AppointmentRow row = data.getValue();
            LocalDateTime end = row.endTime();
            String text = end.toLocalDate().equals(row.startTime().toLocalDate()) ? end.format(TIME) : end.format(DATE_TIME);
            return new ReadOnlyObjectWrapper<>(text);
        });
        clientColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().clientName()));
        petColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().petName()));
        breedColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().petBreed()));
        serviceColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().serviceTitle()));
        statusColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().status()));
        reload();

    }

    /** Заново читает записи из базы. Вызывается и после изменений на вкладке «Услуги». */
    public void reload() {
        try {
            appointmentsTable.setItems(FXCollections.observableArrayList(service.getAll()));
        } catch (Exception e) {
            Alerts.error(appointmentsTable, "Не удалось загрузить записи клиентов. Проверьте, что Spring Boot Backend запущен по адресу http://localhost:8080.\n" + e.getMessage());
        }
    }

    @FXML
    private void addAppointment() {
        showDialog(null);
    }

    @FXML
    private void editAppointment() {
        AppointmentRow selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info(appointmentsTable, "Выберите запись", "Для редактирования выберите строку таблицы.");
            return;
        }
        showDialog(selected);
    }

    @FXML
    private void deleteAppointment() {
        AppointmentRow selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info(appointmentsTable, "Выберите запись", "Для удаления выберите строку таблицы.");
            return;
        }
        String header = "Удалить запись клиента «" + selected.clientName() + "» на "
                + selected.startTime().format(DATE_TIME) + "?";
        if (!Alerts.confirm(appointmentsTable, header, null)) return;
        try {
            service.delete(selected.id());
            reload();
        } catch (Exception e) {
            Alerts.error(appointmentsTable, "Не удалось удалить запись: " + e.getMessage());
        }
    }

    @FXML
    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Экспорт записей груминг-салона");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-файл", "*.csv"));
        chooser.setInitialFileName("grooming-appointments.csv");
        File file = chooser.showSaveDialog(appointmentsTable.getScene().getWindow());
        if (file == null) return;
        try {
            ApiClient.downloadCsv("/appointments/export?archived=false", file.toPath());
            Alerts.info(appointmentsTable, "Экспорт завершён", "Файл сохранён: " + file.getAbsolutePath());
        } catch (Exception e) {
            Alerts.error(appointmentsTable, "Не удалось экспортировать записи: " + e.getMessage());
        }
    }

    @FXML
    private void importCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Выберите CSV-файл записей");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-файл", "*.csv"));
        File file = chooser.showOpenDialog(appointmentsTable.getScene().getWindow());
        if (file == null) return;
        try {
            var preview = ApiClient.uploadCsv("/appointments/import/preview", file.toPath(), Map.of());
            int valid = preview.path("validRows").asInt();
            int invalid = preview.path("invalidRows").asInt();
            String details = "Всего строк: " + preview.path("totalRows").asInt() + "\nКорректных: " + valid + "\nОшибочных: " + invalid;
            if (invalid > 0) {
                var errors = preview.path("errors");
                StringBuilder message = new StringBuilder(details).append("\n\nОшибки:");
                for (int i = 0; i < Math.min(errors.size(), 8); i++)
                    message.append("\nСтрока ").append(errors.get(i).path("row").asInt()).append(": ").append(errors.get(i).path("message").asText());
                Alerts.info(appointmentsTable, "Проверка CSV", message.toString());
                return;
            }
            if (valid == 0) { Alerts.info(appointmentsTable, "Импорт CSV", "В файле нет записей для импорта."); return; }
            ChoiceDialog<String> modeDialog = new ChoiceDialog<>("NEW_ONLY", List.of("NEW_ONLY", "UPSERT_BY_CODE"));
            modeDialog.setTitle("Режим импорта");
            modeDialog.setHeaderText(details);
            modeDialog.setContentText("NEW_ONLY — только новые записи; UPSERT_BY_CODE — обновлять по коду записи:");
            var mode = modeDialog.showAndWait();
            if (mode.isEmpty()) return;
            var result = ApiClient.uploadCsv("/appointments/import/apply", file.toPath(), Map.of("mode", mode.get()));
            Alerts.info(appointmentsTable, "Импорт завершён", "Создано: " + result.path("created").asInt()
                    + "\nОбновлено: " + result.path("updated").asInt() + "\nОшибок: " + result.path("failed").asInt());
            reload();
        } catch (Exception e) {
            Alerts.error(appointmentsTable, "Не удалось импортировать CSV: " + e.getMessage());
        }
    }

    private void showDialog(AppointmentRow selected) {
        List<GroomingService> services;
        try {
            services = serviceDao.findAll();
        } catch (Exception e) {
            Alerts.error(appointmentsTable, "Не удалось загрузить список услуг: " + e.getMessage());
            return;
        }
        if (services.isEmpty()) {
            Alerts.info(appointmentsTable, "Нет услуг", "Сначала добавьте хотя бы одну услугу на вкладке «Услуги».");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(selected == null ? "Запись клиента" : "Редактирование записи");
        dialog.setHeaderText("Введите сведения о записи");
        ButtonType saveType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, Alerts.CANCEL);

        TextField client = new TextField(selected == null ? "" : selected.clientName());
        TextField phone = new TextField(selected == null ? "" : selected.clientPhone()); phone.setPromptText("+7 900 000-00-00");
        TextField pet = new TextField(selected == null ? "" : selected.petName());
        TextField species = new TextField(selected == null ? "Собака" : selected.petSpecies());
        TextField breed = new TextField(selected == null || selected.petBreed() == null ? "" : selected.petBreed());
        ComboBox<GroomingService> serviceBox = new ComboBox<>(FXCollections.observableArrayList(services));
        serviceBox.setPromptText("Выберите услугу");
        serviceBox.setMaxWidth(Double.MAX_VALUE);
        serviceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(GroomingService s) {
                return s == null ? "" : s.title() + " (" + s.durationMinutes() + " мин, " + s.price().toPlainString() + " ₽)";
            }

            @Override
            public GroomingService fromString(String text) {
                return null;
            }
        });
        if (selected != null) {
            services.stream().filter(s -> s.id() == selected.serviceId()).findFirst()
                    .ifPresent(serviceBox.getSelectionModel()::select);
        }
        // Для новой записи предлагаем ближайшее время, кратное получасу, и не даём выбрать прошедшие дни.
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime suggested = now.plusMinutes(30 - now.getMinute() % 30);
        LocalDate firstAllowedDay = selected != null && selected.startTime().toLocalDate().isBefore(now.toLocalDate())
                ? selected.startTime().toLocalDate() : now.toLocalDate();
        DatePicker date = new DatePicker(selected == null ? suggested.toLocalDate() : selected.startTime().toLocalDate());
        date.setEditable(false);
        date.setMaxWidth(Double.MAX_VALUE);
        date.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(!empty && item.isBefore(firstAllowedDay));
            }
        });
        TextField time = new TextField((selected == null ? suggested : selected.startTime()).format(TIME));
        time.setPromptText("ЧЧ:ММ");
        ComboBox<ru.mirea.model.AppointmentStatus> statusBox = new ComboBox<>(FXCollections.observableArrayList(ru.mirea.model.AppointmentStatus.values()));
        statusBox.getSelectionModel().select(selected == null ? ru.mirea.model.AppointmentStatus.NEW : selected.status());
        statusBox.setMaxWidth(Double.MAX_VALUE);

        Label endLabel = new Label();
        endLabel.getStyleClass().add("muted");
        Runnable updateEnd = () -> endLabel.setText(describeEnd(serviceBox.getValue(), date.getValue(), time.getText()));
        serviceBox.valueProperty().addListener((obs, o, n) -> updateEnd.run());
        date.valueProperty().addListener((obs, o, n) -> updateEnd.run());
        time.textProperty().addListener((obs, o, n) -> updateEnd.run());
        updateEnd.run();

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #a94442; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(480);
        errorLabel.setManaged(false);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints labelsColumn = new ColumnConstraints();
        labelsColumn.setMinWidth(Region.USE_PREF_SIZE);
        ColumnConstraints fieldsColumn = new ColumnConstraints();
        fieldsColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelsColumn, fieldsColumn);
        grid.addRow(0, new Label("Клиент*"), client);
        grid.addRow(1, new Label("Телефон*"), phone);
        grid.addRow(2, new Label("Питомец*"), pet);
        grid.addRow(3, new Label("Вид животного*"), species);
        grid.addRow(4, new Label("Порода"), breed);
        grid.addRow(5, new Label("Услуга*"), serviceBox);
        grid.addRow(6, new Label("Дата*"), date);
        grid.addRow(7, new Label("Время начала*"), time);
        grid.addRow(8, new Label("Статус записи"), statusBox);
        grid.add(endLabel, 1, 9);
        grid.add(errorLabel, 0, 10, 2, 1);
        for (javafx.scene.Node field : List.of(client, phone, pet, species, breed, serviceBox, date, time, statusBox)) {
            GridPane.setHgrow(field, Priority.ALWAYS);
        }
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(520);

        // Сохранение выполняется до закрытия окна: при ошибке (например, время занято) окно остаётся открытым.
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                service.save(selected == null ? null : selected.id(), client.getText(), phone.getText(), pet.getText(), species.getText(), breed.getText(),
                        serviceBox.getValue(), date.getValue(), time.getText(), statusBox.getValue());
                errorLabel.setText("");
            } catch (IllegalArgumentException e) {
                showDialogError(errorLabel, e.getMessage());
                event.consume();
            } catch (Exception e) {
                showDialogError(errorLabel, "Не удалось сохранить запись: " + e.getMessage());
                event.consume();
            }
        });

        if (dialog.showAndWait().filter(button -> button == saveType).isPresent()) {
            reload();
        }
    }

    private static void showDialogError(Label label, String message) {
        label.setText(message);
        label.setManaged(true);
        label.getScene().getWindow().sizeToScene();
    }

    private static String describeEnd(GroomingService service, LocalDate date, String timeText) {
        if (service == null || date == null) return "";
        try {
            LocalTime start = LocalTime.parse(timeText.trim(), DateTimeFormatter.ofPattern("H:mm"));
            LocalDateTime end = LocalDateTime.of(date, start).plusMinutes(service.durationMinutes());
            return "Процедура закончится: " + (end.toLocalDate().equals(date) ? end.format(TIME) : end.format(DATE_TIME));
        } catch (DateTimeParseException e) {
            return "";
        }
    }
}
