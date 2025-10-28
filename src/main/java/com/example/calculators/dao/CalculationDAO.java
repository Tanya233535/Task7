package com.example.calculators.dao;

import com.example.calculators.DatabaseConnection;
import javafx.concurrent.Task;

import java.sql.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CalculationDAO {

    private static final DecimalFormat df = new DecimalFormat("#.##");

    public static boolean saveCalculation(int userId, String type, String inputData, String result) {
        String sql = "INSERT INTO calculations (user_id, type, input_data, result) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setString(3, inputData);
            stmt.setString(4, result);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Task<Boolean> saveCalculationAsync(int userId, String type, String inputData, String result) {
        return new Task<>() {
            @Override
            protected Boolean call() {
                return saveCalculation(userId, type, inputData, result);
            }
        };
    }

    public static List<String[]> getUserCalculations(int userId) {
        return getCalculations("WHERE user_id = ?", userId);
    }

    public static List<String[]> getAllCalculations() {
        return getCalculations("", null);
    }

    private static List<String[]> getCalculations(String whereClause, Integer userId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT type, input_data, result, created_at FROM calculations " + whereClause + " ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (userId != null) stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                        rs.getString("type"),
                        rs.getString("input_data"),
                        rs.getString("result"),
                        rs.getString("created_at")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String formatResult(double value, String unit) {
        return df.format(value) + " " + unit;
    }

    public static double safeDivide(double numerator, double denominator) {
        if (denominator == 0) throw new ArithmeticException("Деление на ноль!");
        return numerator / denominator;
    }
}
