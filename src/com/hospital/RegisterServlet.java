package com.hospital;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class RegisterServlet {
    public static boolean registerPatient(String fullname, String mobile, String email, int age, String gender, String password) {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection is null!");
                return false;
            }

            // Automatically ensures the table and password column exist
            try (Statement st = con.createStatement()) {
                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS patients (" +
                    "patient_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "fullname VARCHAR(100), " +
                    "mobile VARCHAR(20), " +
                    "email VARCHAR(100) UNIQUE, " +
                    "age INT, " +
                    "gender VARCHAR(20), " +
                    "password VARCHAR(100))"
                );
                try {
                    st.executeUpdate("ALTER TABLE patients ADD COLUMN password VARCHAR(100)");
                } catch (Exception ignored) {
                    // Column already exists
                }
            }

            String sql = "INSERT INTO patients (fullname, mobile, email, age, gender, password) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, fullname);
                ps.setString(2, mobile);
                ps.setString(3, email);
                ps.setInt(4, age);
                ps.setString(5, gender);
                ps.setString(6, password);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.out.println("REGISTER ERROR: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}