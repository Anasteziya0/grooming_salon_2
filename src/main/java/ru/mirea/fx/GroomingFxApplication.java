package ru.mirea.fx;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import ru.mirea.fx.dao.ApiClient;

public class GroomingFxApplication extends Application {
    @Override public void start(Stage stage) throws Exception {
        JsonNode user = login(stage);
        if (user == null) { stage.close(); return; }
        if (user.path("mustChangePassword").asBoolean() && !changeTemporaryPassword(stage)) { ApiClient.logout(); stage.close(); return; }
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/ru/mirea/fx/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 760);
        scene.getStylesheets().add(getClass().getResource("/ru/mirea/fx/style.css").toExternalForm());
        stage.setTitle("Груминг-салон — " + user.path("fullName").asText("Пользователь"));
        stage.setMinWidth(900); stage.setMinHeight(620); stage.setScene(scene);
        stage.setOnCloseRequest(e -> ApiClient.logout());
        stage.show();
    }
    private JsonNode login(Stage owner) {
        while (true) {
            Dialog<ButtonType> dialog = new Dialog<>(); dialog.setTitle("Вход в систему"); dialog.setHeaderText("Авторизация в Grooming Salon Backend");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            TextField email = new TextField(); email.setPromptText("admin@example.org");
            PasswordField password = new PasswordField(); password.setPromptText("Пароль");
            GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.addRow(0,new Label("Электронная почта"),email); grid.addRow(1,new Label("Пароль"),password);
            dialog.getDialogPane().setContent(grid); dialog.initOwner(owner);
            if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return null;
            try { return ApiClient.login(email.getText().trim(), password.getText()); }
            catch (Exception ex) { Alert alert=new Alert(Alert.AlertType.ERROR,"Не удалось войти: " + ex.getMessage(),ButtonType.OK); alert.setHeaderText("Ошибка авторизации"); alert.initOwner(owner); alert.showAndWait(); }
        }
    }
    private boolean changeTemporaryPassword(Stage owner) {
        Dialog<ButtonType> dialog=new Dialog<>(); dialog.setTitle("Смена временного пароля"); dialog.setHeaderText("Для продолжения необходимо установить новый пароль (не менее 10 символов).");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        PasswordField current=new PasswordField(); current.setPromptText("Временный пароль"); PasswordField next=new PasswordField(); next.setPromptText("Новый пароль"); PasswordField confirm=new PasswordField(); confirm.setPromptText("Повторите новый пароль");
        GridPane grid=new GridPane(); grid.setHgap(10);grid.setVgap(10);grid.addRow(0,new Label("Текущий пароль"),current);grid.addRow(1,new Label("Новый пароль"),next);grid.addRow(2,new Label("Подтверждение"),confirm);dialog.getDialogPane().setContent(grid);dialog.initOwner(owner);
        if(dialog.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return false;
        if(!next.getText().equals(confirm.getText())||next.getText().length()<10){new Alert(Alert.AlertType.ERROR,"Пароли должны совпадать, длина нового пароля — не менее 10 символов.").showAndWait();return false;}
        try{ApiClient.changePassword(current.getText(),next.getText());return true;}catch(Exception e){new Alert(Alert.AlertType.ERROR,"Не удалось сменить пароль: "+e.getMessage()).showAndWait();return false;}
    }
    public static void main(String[] args) { launch(args); }
}
