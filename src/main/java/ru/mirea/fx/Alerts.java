package ru.mirea.fx;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

final class Alerts {
    /** Кнопка «Отмена» для всех диалогов приложения (стандартная показывает английское Cancel). */
    static final ButtonType CANCEL = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

    private Alerts() {}

    static void info(Node owner, String title, String message) {
        show(owner, Alert.AlertType.INFORMATION, title, null, message).showAndWait();
    }

    static void error(Node owner, String message) {
        show(owner, Alert.AlertType.ERROR, "Ошибка", null, message).showAndWait();
    }

    static boolean confirm(Node owner, String header, String message) {
        Alert alert = show(owner, Alert.AlertType.CONFIRMATION, "Подтверждение удаления", header, message);
        alert.getButtonTypes().setAll(ButtonType.OK, CANCEL);
        return alert.showAndWait().orElse(CANCEL) == ButtonType.OK;
    }

    private static Alert show(Node owner, Alert.AlertType type, String title, String header, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        Window window = owner == null || owner.getScene() == null ? null : owner.getScene().getWindow();
        if (window != null) alert.initOwner(window);
        return alert;
    }
}
