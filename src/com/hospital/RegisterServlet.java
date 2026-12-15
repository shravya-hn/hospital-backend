package com.hospital;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:hospital.db?busy_timeout=5000";
    private static Connection sharedCon = null;

    public static synchronized Connection getConnection() {
        try {
            if (sharedCon == null || sharedCon.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                sharedCon = DriverManager.getConnection(URL);
                try (Statement st = sharedCon.createStatement()) {
                    st.execute("PRAGMA journal_mode=WAL;");
                    st.execute("CREATE TABLE IF NOT EXISTS patients (" +
                               "patient_id INTEGER PRIMARY KEY AUTOINCREMENT, fullname VARCHAR(100), " +
                               "mobile VARCHAR(20), email VARCHAR(100) UNIQUE, age INT, " +
                               "gender VARCHAR(20), password VARCHAR(100))");
                    st.execute("CREATE TABLE IF NOT EXISTS tokens (" +
                               "token_id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INT, doctor_id INT, " +
                               "token_number INT, appointment_date VARCHAR(20), status VARCHAR(20))");
                }
                System.out.println("SQLite Database Connected Successfully");
            }
            return sharedCon;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
