package com.hospital;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Hospital Token Backend...");
        DBConnection.getConnection();

      int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // 1. Status Check
        server.createContext("/api/status", exchange -> {
            if (handleCors(exchange)) return;
            sendResponse(exchange, 200, "{\"status\":\"Backend running on port 8080\"}");
        });

        // 2. Patient Registration
        server.createContext("/api/register", exchange -> {
            if (handleCors(exchange)) return;
            try {
                Map<String, String> data = parseRequestData(exchange);
                String name = data.getOrDefault("name", data.getOrDefault("fullname", "")).trim();
                String phone = data.getOrDefault("phone", data.getOrDefault("mobile", "")).trim();
                String email = data.getOrDefault("email", "").trim();
                String ageStr = data.getOrDefault("age", "0").trim();
                int age = ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr);
                String gender = data.getOrDefault("gender", "").trim();
                String password = data.getOrDefault("password", "").trim();

                if (email.isEmpty() || password.isEmpty()) {
                    sendResponse(exchange, 400, "{\"success\":false,\"message\":\"Email and password required\"}");
                    return;
                }

                boolean ok = RegisterServlet.registerPatient(name, phone, email, age, gender, password);
                sendResponse(exchange, ok ? 200 : 400, "{\"success\":" + ok + "}");
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        });

        // 3. Patient Login
        server.createContext("/api/login", exchange -> {
            if (handleCors(exchange)) return;
            try {
                Map<String, String> data = parseRequestData(exchange);
                String email = data.getOrDefault("email", "").trim();
                String password = data.getOrDefault("password", "").trim();

                boolean ok = LoginServlet.loginPatient(email, password);
                sendResponse(exchange, ok ? 200 : 401, "{\"success\":" + ok + "}");
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        });

        // 4. Book Token (Sequential 1, 2, 3...)
        server.createContext("/api/book-token", exchange -> {
            if (handleCors(exchange)) return;
            try {
                Map<String, String> data = parseRequestData(exchange);
                int patientId = Integer.parseInt(data.getOrDefault("patientId", "1"));
                int doctorId = Integer.parseInt(data.getOrDefault("doctorId", "1"));
                String date = data.getOrDefault("date", "");

                int tokenNumber = 1;
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(
                         "SELECT COALESCE(MAX(token_number), 0) + 1 FROM tokens WHERE doctor_id = ? AND appointment_date = ?")) {
                    ps.setInt(1, doctorId);
                    ps.setString(2, date);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tokenNumber = rs.getInt(1);
                        }
                    }
                }

                boolean ok = BookTokenServlet.bookToken(patientId, doctorId, tokenNumber, date, "WAITING");
                sendResponse(exchange, ok ? 200 : 400, "{\"success\":" + ok + ",\"tokenNumber\":" + tokenNumber + "}");
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"success\":false}");
            }
        });

        // 5. Get All Tokens (For Doctor & Admin Dashboard)
        server.createContext("/api/tokens", exchange -> {
            if (handleCors(exchange)) return;
            List<String> items = new ArrayList<>();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT * FROM tokens ORDER BY token_id DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(String.format(
                        "{\"tokenId\":%d,\"patientId\":%d,\"doctorId\":%d,\"tokenNumber\":%d,\"date\":\"%s\",\"status\":\"%s\"}",
                        rs.getInt("token_id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                        rs.getInt("token_number"), rs.getString("appointment_date"), rs.getString("status")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            sendResponse(exchange, 200, "[" + String.join(",", items) + "]");
        });

        // 6. Update Token Status (Doctor calls next / completes token)
        server.createContext("/api/update-token", exchange -> {
            if (handleCors(exchange)) return;
            try {
                Map<String, String> data = parseRequestData(exchange);
                int tokenId = Integer.parseInt(data.getOrDefault("tokenId", "0"));
                String status = data.getOrDefault("status", "COMPLETED");
                boolean ok = false;
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement("UPDATE tokens SET status = ? WHERE token_id = ?")) {
                    ps.setString(1, status);
                    ps.setInt(2, tokenId);
                    ok = ps.executeUpdate() > 0;
                }
                sendResponse(exchange, ok ? 200 : 400, "{\"success\":" + ok + "}");
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"success\":false}");
            }
        });

        // 7. Get All Registered Patients (For Admin Dashboard)
        server.createContext("/api/patients", exchange -> {
            if (handleCors(exchange)) return;
            List<String> items = new ArrayList<>();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT patient_id, fullname, mobile, email, age, gender FROM patients");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(String.format(
                        "{\"patientId\":%d,\"name\":\"%s\",\"phone\":\"%s\",\"email\":\"%s\",\"age\":%d,\"gender\":\"%s\"}",
                        rs.getInt("patient_id"), rs.getString("fullname"), rs.getString("mobile"),
                        rs.getString("email"), rs.getInt("age"), rs.getString("gender")
                    ));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            sendResponse(exchange, 200, "[" + String.join(",", items) + "]");
        });

        server.start();
        System.out.println("Server running at http://localhost:8080");
    }

    static boolean handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private static Map<String, String> parseRequestData(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
        Map<String, String> map = new HashMap<>();
        if (body.isEmpty()) {
            return map;
        }
        if (body.startsWith("{") && body.endsWith("}")) {
            String inner = body.substring(1, body.length() - 1).trim();
            if (!inner.isEmpty()) {
                for (String pair : inner.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)")) {
                    String[] kv = pair.split(":", 2);
                    if (kv.length == 2) {
                        String key = kv[0].trim().replaceAll("^\"|\"$", "");
                        String val = kv[1].trim().replaceAll("^\"|\"$", "");
                        map.put(key, val);
                    }
                }
            }
        } else {
            for (String pair : body.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                }
            }
        }
        return map;
    }

    private static void sendResponse(HttpExchange exchange, int code, String json) throws IOException {
        if (!exchange.getResponseHeaders().containsKey("Access-Control-Allow-Origin")) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
}
exchange.getResponseHeaders().add("Content-Type", "application/json");
byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
exchange.sendResponseHeaders(code, bytes.length);
try (OutputStream os = exchange.getResponseBody()) {
os.write(bytes);
}
}
}