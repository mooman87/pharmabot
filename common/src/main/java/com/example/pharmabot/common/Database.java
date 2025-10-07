package com.example.pharmabot.common;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.sql.*;

public class Database {
  private static final String DB_DIR = System.getProperty("user.home") + "/.pharmabot";
  private static final String DB_PATH = DB_DIR + "/pharmabot.db";
  private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

  static {
    try {
      Files.createDirectories(Path.of(DB_DIR));
      // If DB doesn't exist but a seed exists in the classpath at /seed/pharmabot.db, copy it.
      if (!Files.exists(Path.of(DB_PATH))) {
        try (InputStream in = Database.class.getResourceAsStream("/seed/pharmabot.db")) {
          if (in != null) {
            Files.copy(in, Path.of(DB_PATH));
          }
        } catch (IOException ignored) {}
      }
    } catch (IOException e) {
      throw new RuntimeException("Failed to prepare DB directory", e);
    }
    initSchema();
  }

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(DB_URL);
  }

  private static void initSchema() {
    try (Connection c = getConnection(); Statement st = c.createStatement()) {
      st.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
          "id TEXT PRIMARY KEY, " +
          "patient_name TEXT NOT NULL, " +
          "ndc TEXT NOT NULL, " +
          "quantity INTEGER NOT NULL, " +
          "status TEXT NOT NULL, " +
          "notes TEXT, " +
          "created_at TEXT NOT NULL" +
          ")");
      st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_orders_patient ON orders(patient_name)");
      st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)");
    } catch (SQLException e) {
      throw new RuntimeException("Schema init failed", e);
    }
  }
}