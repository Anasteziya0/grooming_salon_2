package ru.mirea.fx.dao;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream input = Database.class.getResourceAsStream("/database.properties")) {
            if (input == null) throw new IllegalStateException("Не найден database.properties");
            CONFIG.load(input);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Database() {}

    public static Connection connect() throws SQLException {
        String password = System.getenv().getOrDefault("GROOMING_DB_PASSWORD", CONFIG.getProperty("db.password", ""));
        return DriverManager.getConnection(CONFIG.getProperty("db.url"), CONFIG.getProperty("db.user"), password);
    }
}
