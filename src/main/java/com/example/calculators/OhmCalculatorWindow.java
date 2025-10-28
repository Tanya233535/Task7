package com.example.calculators;

import com.example.calculators.dao.CalculationDAO;
import com.example.calculators.dao.User;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OhmCalculatorWindow extends Stage {

    private final User currentUser;

    public OhmCalculatorWindow(User user) {
        this.currentUser = user;
        if (currentUser == null) throw new IllegalArgumentException("Пользователь не может быть null!");
        initUI();
    }

    private void initUI() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        Label lblQuestion = new Label("Что хотите рассчитать?");
        lblQuestion.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> cbChoice = new ComboBox<>();
        cbChoice.getItems().addAll("Напряжение (U)", "Сила тока (I)", "Сопротивление (R)");

        GridPane inputGrid = new GridPane();
        inputGrid.setVgap(10);
        inputGrid.setHgap(10);
        inputGrid.setAlignment(Pos.CENTER);

        Label lbl1 = new Label();
        TextField tf1 = new TextField();
        ComboBox<String> cbUnit1 = new ComboBox<>();

        Label lbl2 = new Label();
        TextField tf2 = new TextField();
        ComboBox<String> cbUnit2 = new ComboBox<>();

        Button btnCalc = new Button("Рассчитать");
        Button btnHistory = new Button("История");
        Button btnBack = new Button("Назад");
        Label lblResult = new Label();
        lblResult.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");

        // обработка выбора
        cbChoice.setOnAction(e -> {
            inputGrid.getChildren().clear();
            lblResult.setText("");

            switch (cbChoice.getValue()) {
                case "Напряжение (U)" -> {
                    lbl1.setText("Сила тока I:");
                    cbUnit1.getItems().setAll("А", "мА");
                    cbUnit1.setValue("А");

                    lbl2.setText("Сопротивление R:");
                    cbUnit2.getItems().setAll("Ом", "кОм", "МОм");
                    cbUnit2.setValue("Ом");

                    inputGrid.addRow(0, lbl1, tf1, cbUnit1);
                    inputGrid.addRow(1, lbl2, tf2, cbUnit2);
                }
                case "Сила тока (I)" -> {
                    lbl1.setText("Напряжение U:");
                    cbUnit1.getItems().setAll("В", "мВ");
                    cbUnit1.setValue("В");

                    lbl2.setText("Сопротивление R:");
                    cbUnit2.getItems().setAll("Ом", "кОм", "МОм");
                    cbUnit2.setValue("Ом");

                    inputGrid.addRow(0, lbl1, tf1, cbUnit1);
                    inputGrid.addRow(1, lbl2, tf2, cbUnit2);
                }
                case "Сопротивление (R)" -> {
                    lbl1.setText("Напряжение U:");
                    cbUnit1.getItems().setAll("В", "мВ");
                    cbUnit1.setValue("В");

                    lbl2.setText("Сила тока I:");
                    cbUnit2.getItems().setAll("А", "мА");
                    cbUnit2.setValue("А");

                    inputGrid.addRow(0, lbl1, tf1, cbUnit1);
                    inputGrid.addRow(1, lbl2, tf2, cbUnit2);
                }
            }
        });

        // обработка расчета
        btnCalc.setOnAction(e -> {
            try {
                String choice = cbChoice.getValue();
                if (choice == null) {
                    lblResult.setText("Выберите, что рассчитать!");
                    return;
                }

                double val1 = Double.parseDouble(tf1.getText());
                double val2 = Double.parseDouble(tf2.getText());

                // конвертация в базовые единицы
                if (cbUnit1.getValue() != null) {
                    switch (cbUnit1.getValue()) {
                        case "мВ" -> val1 /= 1000.0;
                        case "мА" -> val1 /= 1000.0;
                        case "кОм" -> val1 *= 1000.0;
                        case "МОм" -> val1 *= 1_000_000.0;
                    }
                }
                if (cbUnit2.getValue() != null) {
                    switch (cbUnit2.getValue()) {
                        case "мВ" -> val2 /= 1000.0;
                        case "мА" -> val2 /= 1000.0;
                        case "кОм" -> val2 *= 1000.0;
                        case "МОм" -> val2 *= 1_000_000.0;
                    }
                }

                String result;
                String inputData;
                switch (choice) {
                    case "Напряжение (U)" -> {
                        double U = val1 * val2;
                        result = String.format("U = I × R = %s × %s = %s",
                                formatValue(val1, "А"),
                                formatValue(val2, "Ом"),
                                formatValue(U, "В"));
                        inputData = String.format("I=%s, R=%s",
                                formatValue(val1, "А"),
                                formatValue(val2, "Ом"));
                    }
                    case "Сила тока (I)" -> {
                        double I = CalculationDAO.safeDivide(val1, val2);
                        result = String.format("I = U ÷ R = %s ÷ %s = %s",
                                formatValue(val1, "В"),
                                formatValue(val2, "Ом"),
                                formatValue(I, "А"));
                        inputData = String.format("U=%s, R=%s",
                                formatValue(val1, "В"),
                                formatValue(val2, "Ом"));
                    }
                    case "Сопротивление (R)" -> {
                        double R = CalculationDAO.safeDivide(val1, val2);
                        result = String.format("R = U ÷ I = %s ÷ %s = %s",
                                formatValue(val1, "В"),
                                formatValue(val2, "А"),
                                formatValue(R, "Ом"));
                        inputData = String.format("U=%s, I=%s",
                                formatValue(val1, "В"),
                                formatValue(val2, "А"));
                    }
                    default -> {
                        result = "Ошибка!";
                        inputData = "";
                    }
                }

                lblResult.setText(result);

                // сохраняем в историю
                Task<Boolean> task = CalculationDAO.saveCalculationAsync(
                        currentUser.getId(),
                        "Закон Ома",
                        inputData,
                        result
                );
                new Thread(task).start();

            } catch (NumberFormatException ex) {
                lblResult.setText("Ошибка: введите числа!");
            }
        });

        btnHistory.setOnAction(e -> {
            HistoryWindow hw = new HistoryWindow(currentUser);
            hw.show();
        });

        btnBack.setOnAction(e -> {
            MainMenuWindow menu = new MainMenuWindow(currentUser);
            menu.show();
            this.close();
        });

        // блок с кнопками
        HBox buttonsBox = new HBox(15, btnCalc, btnHistory, btnBack);
        buttonsBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(lblQuestion, cbChoice, inputGrid, buttonsBox, lblResult);

        Scene scene = new Scene(root, 600, 400);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        this.setTitle("Калькулятор закона Ома");
        this.setScene(scene);
    }


    private String formatValue(double value, String unit) {
        return switch (unit) {
            case "В" -> {
                if (value < 0.01) yield String.format("%.3f мВ", value * 1000);
                else yield String.format("%.3f В", value);
            }
            case "А" -> {
                if (value < 0.01) yield String.format("%.3f мА", value * 1000);
                else yield String.format("%.3f А", value);
            }
            case "Ом" -> {
                if (value >= 1_000_000) yield String.format("%.3f МОм", value / 1_000_000);
                else if (value >= 1000) yield String.format("%.3f кОм", value / 1000);
                else yield String.format("%.3f Ом", value);
            }
            default -> String.format("%.3f %s", value, unit);
        };
    }
}
