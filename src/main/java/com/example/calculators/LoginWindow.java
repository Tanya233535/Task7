package com.example.calculators;

import com.example.calculators.dao.User;
import com.example.calculators.dao.UserDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class LoginWindow extends Application {

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Имя пользователя:");
        TextField tfUser = new TextField();

        Label lblPass = new Label("Пароль:");
        PasswordField pfPass = new PasswordField();

        Label lblRole = new Label("Роль:");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("USER", "ADMIN");
        cbRole.setValue("USER");

        Button btnLogin = new Button("Войти");
        Button btnRegister = new Button("Регистрация");

        grid.add(lblUser, 0, 0); grid.add(tfUser, 1, 0);
        grid.add(lblPass, 0, 1); grid.add(pfPass, 1, 1);
        grid.add(lblRole, 0, 2); grid.add(cbRole, 1, 2);
        grid.add(btnLogin, 0, 3); grid.add(btnRegister, 1, 3);

        // Вход
        btnLogin.setOnAction(e -> {
            String role = cbRole.getValue();
            User user = UserDAO.loginUser(tfUser.getText(), pfPass.getText(), role);

            if (user != null) {
                Alert a = new Alert(Alert.AlertType.INFORMATION,
                        "Вход выполнен! Роль: " + user.getRole());
                a.showAndWait();


                MainMenuWindow menu = new MainMenuWindow(user);
                menu.show();

                stage.close();
            } else {
                Alert a = new Alert(Alert.AlertType.ERROR, "Неверное имя пользователя, пароль или роль!");
                a.showAndWait();
            }
        });

        // Регистрация
        btnRegister.setOnAction(e -> {
            String role = cbRole.getValue();
            boolean ok = UserDAO.registerUser(tfUser.getText(), pfPass.getText(), role);

            Alert a = new Alert(ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR,
                    ok ? "Регистрация успешна как " + role : "Не удалось зарегистрироваться!");
            a.showAndWait();
        });

        Scene scene = new Scene(grid, 400, 250);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Вход / Регистрация");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
