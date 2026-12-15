package com.hospital;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterServlet {
    public static boolean registerPatient(String fullname, String mobile, String email, int age, String gender, String password) {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("Database connection is null!");
                return false;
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
