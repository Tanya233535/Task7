package com.example.calculators;

import com.example.calculators.dao.CalculationDAO;
import com.example.calculators.dao.User;
import com.example.calculators.dao.VoltageDividerSolution;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class VoltageDividerWindow extends Stage {

    private final User currentUser;

    private double lastVin = Double.NaN;
    private double lastVRequired = Double.NaN;

    public VoltageDividerWindow(User user) {
        if (user == null) throw new IllegalArgumentException("Пользователь не может быть null!");
        this.currentUser = user;
        initUI();
    }

    private void initUI() {
        // форма ввода
        GridPane form = new GridPane();
        form.setPadding(new Insets(12));
        form.setVgap(10);
        form.setHgap(10);
        form.setAlignment(Pos.CENTER);

        Label lblVin = new Label("Vin (В):");
        TextField tfVin = new TextField();

        Label lblVout = new Label("Vout (В):");
        TextField tfVout = new TextField();

        Label lblTol = new Label("Допуск (%):");
        TextField tfTol = new TextField("1");

        Label lblSeries = new Label("Ряд:");
        ComboBox<String> cbSeries = new ComboBox<>();
        cbSeries.getItems().addAll("E6", "E12", "E24", "E96");
        cbSeries.setValue("E12");

        Label lblMin = new Label("Мин R (Ом):");
        TextField tfMin = new TextField("1");

        Label lblMax = new Label("Макс R (Ом):");
        TextField tfMax = new TextField("100000");

        Label lblNumRes = new Label("Кол-во резисторов:");
        ComboBox<Integer> cbNumRes = new ComboBox<>();
        cbNumRes.getItems().addAll(2, 3, 4);
        cbNumRes.setValue(2);

        Button btnCalc = new Button("Найти комбинации");
        Button btnBack = new Button("Назад");

        form.addRow(0, lblVin, tfVin, lblVout, tfVout);
        form.addRow(1, lblTol, tfTol, lblSeries, cbSeries);
        form.addRow(2, lblMin, tfMin, lblMax, tfMax);
        form.addRow(3, lblNumRes, cbNumRes, btnCalc, btnBack);

        // список решений
        Label lblHistory = new Label("История вычислений");
        lblHistory.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        ListView<VoltageDividerSolution> lvSolutions = new ListView<>();
        lvSolutions.setPrefWidth(600);
        VBox leftBox = new VBox(10, lblHistory, lvSolutions);
        leftBox.setAlignment(Pos.TOP_CENTER);

        // область рисования
        Label lblScheme = new Label("Схема делителя");
        lblScheme.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Canvas canvas = new Canvas(880, 500);
        Label detailsLabel = new Label();
        detailsLabel.setWrapText(true);
        detailsLabel.setMaxWidth(canvas.getWidth());

        VBox canvasBox = new VBox(8, lblScheme, canvas, detailsLabel);
        canvasBox.setAlignment(Pos.TOP_CENTER);

        // центр
        HBox centerBox = new HBox(16, leftBox, canvasBox);
        centerBox.setPadding(new Insets(12));
        centerBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(14, form, centerBox);
        root.setPadding(new Insets(16));
        root.setAlignment(Pos.TOP_CENTER);

        // кнопка Назад
        btnBack.setOnAction(e -> {
            this.close();
            new MainMenuWindow(currentUser).show();
        });

        // кнопка расчета
        btnCalc.setOnAction(e -> {
            try {
                double Vin = Double.parseDouble(tfVin.getText().trim());
                double VRequired = Double.parseDouble(tfVout.getText().trim());
                double tol = Double.parseDouble(tfTol.getText().trim()) / 100.0;
                double minR = Double.parseDouble(tfMin.getText().trim());
                double maxR = Double.parseDouble(tfMax.getText().trim());
                String series = cbSeries.getValue();
                int numResistors = cbNumRes.getValue();

                lastVin = Vin;
                lastVRequired = VRequired;

                Task<List<VoltageDividerSolution>> task = new Task<>() {
                    @Override
                    protected List<VoltageDividerSolution> call() {
                        return findSolutions(Vin, VRequired, tol,
                                getStandardValues(series, minR, maxR), minR, maxR, numResistors);
                    }
                };

                task.setOnSucceeded(ev -> {
                    List<VoltageDividerSolution> solutions = task.getValue();
                    solutions.sort(Comparator
                            .comparingDouble(VoltageDividerSolution::getError)
                            .thenComparing(sol -> sol.getResistors().length)
                            .thenComparingDouble(sol -> {
                                double s = 0;
                                for (double res : sol.getResistors()) s += res;
                                return s;
                            })
                    );
                    ObservableList<VoltageDividerSolution> data = FXCollections.observableArrayList(solutions);
                    lvSolutions.setItems(data);

                    if (!solutions.isEmpty()) {
                        VoltageDividerSolution best = solutions.get(0);
                        drawSolution(canvas, best);
                        showDetails(detailsLabel, best);
                        String inputData = String.format("Vin=%.3f, Vreq=%.3f, tol=%.2f%%", Vin, VRequired, tol*100.0);
                        String result = best.toString();
                        Task<Boolean> saveTask = CalculationDAO.saveCalculationAsync(
                                currentUser.getId(), "Делитель напряжения", inputData, result);
                        new Thread(saveTask).start();
                    } else {
                        detailsLabel.setText("Решений не найдено в заданном диапазоне/ряде.");
                        GraphicsContext gc = canvas.getGraphicsContext2D();
                        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                    }
                });

                new Thread(task).start();

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Некорректный ввод: проверьте числа.").showAndWait();
            }
        });

        lvSolutions.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                drawSolution(canvas, newVal);
                showDetails(detailsLabel, newVal);
            }
        });

        Scene scene = new Scene(root, 1250, 800);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        this.setScene(scene);
        this.setTitle("Калькулятор делителя напряжения");
    }



// ------------------- генерация рядов -------------------
    private List<Double> getStandardValues(String series, double minR, double maxR) {
        double[] base;
        switch (series) {
            case "E6" -> base = new double[]{1.0, 1.5, 2.2, 3.3, 4.7, 6.8};
            case "E12" -> base = new double[]{1.0, 1.2, 1.5, 1.8, 2.2, 2.7, 3.3, 3.9, 4.7, 5.6, 6.8, 8.2};
            case "E24" -> base = new double[]{1.0, 1.1, 1.2, 1.3, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7, 3.0,
                    3.3, 3.6, 3.9, 4.3, 4.7, 5.1, 5.6, 6.2, 6.8, 7.5, 8.2, 9.1};
            case "E96" -> base = new double[]{1.00, 1.02, 1.05, 1.07, 1.10, 1.13, 1.15, 1.18, 1.21,
                    1.24, 1.27, 1.30, 1.33, 1.37, 1.40, 1.43, 1.47, 1.50, 1.54, 1.58, 1.62,
                    1.65, 1.69, 1.74, 1.78, 1.82, 1.87, 1.91, 1.96, 2.00};
            default -> base = new double[]{1.0, 1.5, 2.2, 3.3, 4.7, 6.8};
        }

        List<Double> values = new ArrayList<>();
        double multiplier = 1.0;
        while (multiplier <= maxR) {
            for (double b : base) {
                double val = b * multiplier;
                if (val >= minR && val <= maxR) {
                    values.add(val);
                }
            }
            multiplier *= 10;
        }
        return values;
    }

    // ------------------- поиск решений -------------------
    private List<VoltageDividerSolution> findSolutions(double Vin, double VRequired, double tol,
                                                       List<Double> standard, double minR, double maxR, int numResistors) {
        List<VoltageDividerSolution> list = new ArrayList<>();

        if (numResistors >= 2) {
            for (double R1 : standard) {
                for (double R2 : standard) {
                    double Vout = Vin * R2 / (R1 + R2);
                    double error = Math.abs(Vout - VRequired) / VRequired;
                    if (error <= tol) list.add(new VoltageDividerSolution(Vout, error, new double[]{R1, R2}, "2R"));
                }
            }
        }
        return list;
    }

    // ------------------- отрисовка -------------------
    private void drawSolution(Canvas canvas, VoltageDividerSolution sol) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double[] r = sol.getResistors();

        double startX = 100, startY = 100;
        double resHeight = 40, resWidth = 15, spacing = 60;

        gc.setLineWidth(2);
        gc.setStroke(Color.BLACK);

        // Vin
        gc.setFill(Color.RED);
        gc.fillOval(startX - 6, startY - 6, 12, 12);
        gc.setFill(Color.BLACK);
        gc.fillText("Vin", startX - 40, startY + 5);

        double currentY = startY;

        for (int i = 0; i < r.length; i++) {
            gc.strokeLine(startX, currentY, startX, currentY + spacing / 2);
            currentY += spacing / 2;

            gc.setFill(Color.LIGHTGRAY);
            gc.fillRect(startX - resWidth / 2, currentY, resWidth, resHeight);
            gc.strokeRect(startX - resWidth / 2, currentY, resWidth, resHeight);

            gc.setFill(Color.BLACK);
            gc.fillText("R" + (i + 1) + " = " + r[i] + " Ом", startX + 30, currentY + resHeight / 2);

            currentY += resHeight;
        }

        gc.strokeLine(startX, currentY, startX, currentY + 40);
        gc.setFill(Color.BLUE);
        gc.fillOval(startX - 6, currentY + 34, 12, 12);
        gc.setFill(Color.BLACK);
        gc.fillText("GND", startX - 40, currentY + 40);

        double voutY = startY + spacing / 2 + resHeight;
        gc.setStroke(Color.GREEN);
        gc.strokeLine(startX, voutY, startX + 200, voutY);
        gc.setFill(Color.GREEN);
        gc.fillOval(startX + 200 - 6, voutY - 6, 12, 12);
        gc.setFill(Color.RED);
        gc.fillText(String.format("Vout = %.3f В", sol.getVOut()), startX + 220, voutY + 5);
    }

    private void showDetails(Label detailsLabel, VoltageDividerSolution sol) {
        detailsLabel.setText(sol.toString());
    }
}
