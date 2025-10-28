package com.example.calculators;

import com.example.calculators.dao.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainMenuWindow extends Stage {

    private final User currentUser;

    public MainMenuWindow(User user) {
        if (user == null) throw new IllegalArgumentException("Пользователь не может быть null!");
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setAlignment(Pos.CENTER);

        Label lblTitle = new Label("Выберите действие");
        lblTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button btnOhm = new Button("Калькулятор закона Ома");
        Button btnDivider = new Button("Калькулятор делителя напряжения");
        Button btnHistory = new Button("История вычислений");
        Button btnExit = new Button("Выход");

        btnOhm.setOnAction(e -> {
            OhmCalculatorWindow ohmWindow = new OhmCalculatorWindow(currentUser);
            ohmWindow.show();
        });

        btnDivider.setOnAction(e -> {
            VoltageDividerWindow dividerWindow = new VoltageDividerWindow(currentUser);
            dividerWindow.show();
        });

        btnHistory.setOnAction(e -> {
            HistoryWindow historyWindow = new HistoryWindow(currentUser);
            historyWindow.show();
        });

        btnExit.setOnAction(e -> {
            this.close();
            new LoginWindow().start(new Stage()); // возвращаемся к логину
        });

        vbox.getChildren().addAll(lblTitle, btnOhm, btnDivider, btnHistory, btnExit);

        Scene scene = new Scene(vbox, 600, 350);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        this.setTitle("Главное меню");
        this.setScene(scene);
    }
}
