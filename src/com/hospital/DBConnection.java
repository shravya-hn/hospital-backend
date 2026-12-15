package com.hospital;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {

   private static final String HOST = "dpg-dcdqu59tdbs73a1s1i80-a.oregon-postgres." + "render" + ".com";
   private static final String URL = "jdbc:postgresql://" + HOST + ":5432/hospital_db_07gt?sslmode=require";
    private static final String USER = "hospital_db_07gt_user";
    private static final String PASSWORD = "CmgyeCzHPV84r5s54rBz3PhioIzUwPyU";

    public static Connection getConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS patients (" +
                           "patient_id SERIAL PRIMARY KEY, fullname VARCHAR(100), " +
                           "mobile VARCHAR(20), email VARCHAR(100) UNIQUE, age INT, " +
                           "gender VARCHAR(20), password VARCHAR(100))");
                st.execute("CREATE TABLE IF NOT EXISTS tokens (" +
                           "token_id SERIAL PRIMARY KEY, patient_id INT, doctor_id INT, " +
                           "token_number INT, appointment_date VARCHAR(20), status VARCHAR(20))");
            }
            System.out.println("Render Postgres Connected Successfully");
            return con;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
