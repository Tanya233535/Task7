package com.example.calculators.db;

import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try (Connection conn = Database.getConnection()) {
            System.out.println("✅ Соединение с MySQL успешно!");
        } catch (Exception e) {
            System.out.println("❌ Ошибка подключения:");
            e.printStackTrace();
        }
    }
}

