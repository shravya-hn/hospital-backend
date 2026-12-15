package com.hospital;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class BookTokenServlet {

    public static boolean bookToken(int patientId, int doctorId,
                                    int tokenNumber, String appointmentDate,
                                    String status) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO tokens (patient_id, doctor_id, token_number, appointment_date, status) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setInt(3, tokenNumber);
            ps.setString(4, appointmentDate);
            ps.setString(5, status);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}