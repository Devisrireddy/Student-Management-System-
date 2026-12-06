package com.devisri.sms;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/** Routes each browser request to the right action and sends back HTML. */
public class StudentController implements HttpHandler {

    private final StudentDao dao;

    public StudentController(StudentDao dao) {
        this.dao = dao;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            boolean get = ex.getRequestMethod().equalsIgnoreCase("GET");
            boolean post = ex.getRequestMethod().equalsIgnoreCase("POST");

            if (get && path.equals("/")) {
                showList(ex);
            } else if (get && path.equals("/add")) {
                send(ex, 200, Pages.form(null, null));
            } else if (post && path.equals("/add")) {
                save(ex, false);
            } else if (get && path.equals("/edit")) {
                showEdit(ex);
            } else if (post && path.equals("/edit")) {
                save(ex, true);
            } else if (post && path.equals("/delete")) {
                delete(ex);
            } else {
                send(ex, 404, Pages.message("Page not found."));
            }
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, Pages.message("Something went wrong on the server."));
        }
    }

    private void showList(HttpExchange ex) throws IOException, SQLException {
        String q = parse(ex.getRequestURI().getRawQuery()).get("q");
        send(ex, 200, Pages.list(dao.findAll(q), q));
    }

    private void showEdit(HttpExchange ex) throws IOException, SQLException {
        Integer id = toInt(parse(ex.getRequestURI().getRawQuery()).get("id"));
        Student s = id == null ? null : dao.findById(id);
        if (s == null) {
            send(ex, 404, Pages.message("Student not found."));
        } else {
            send(ex, 200, Pages.form(s, null));
        }
    }

    private void save(HttpExchange ex, boolean editing) throws IOException, SQLException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

        int id = editing ? orZero(toInt(f.get("id"))) : 0;
        int year = orZero(toInt(f.get("year")));
        Student s = new Student(id, clean(f.get("rollNo")), clean(f.get("name")),
                clean(f.get("email")), clean(f.get("department")), year, clean(f.get("phone")));

        String error = validate(s);
        if (error != null) {
            send(ex, 400, Pages.form(s, error));
            return;
        }
        try {
            if (editing) {
                dao.update(s);
            } else {
                dao.insert(s);
            }
        } catch (SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("UNIQUE")) {
                send(ex, 400, Pages.form(s, "A student with this roll number already exists."));
                return;
            }
            throw e;
        }
        redirect(ex, "/");
    }

    private void delete(HttpExchange ex) throws IOException, SQLException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        Integer id = toInt(f.get("id"));
        if (id != null) {
            dao.delete(id);
        }
        redirect(ex, "/");
    }

    private String validate(Student s) {
        if (s.rollNo().isEmpty()) {
            return "Roll number is required.";
        }
        if (s.name().isEmpty()) {
            return "Name is required.";
        }
        if (s.year() < 1 || s.year() > 4) {
            return "Year must be between 1 and 4.";
        }
        if (!s.email().isEmpty() && !s.email().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Please enter a valid email address.";
        }
        if (!s.phone().isEmpty() && !s.phone().matches("^[0-9+\\- ]{7,15}$")) {
            return "Phone number should contain 7 to 15 digits.";
        }
        return null;
    }

    // ----- small helpers -----

    private static Map<String, String> parse(String data) {
        Map<String, String> map = new HashMap<>();
        if (data == null || data.isEmpty()) {
            return map;
        }
        for (String pair : data.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private static Integer toInt(String s) {
        try {
            return s == null ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int orZero(Integer i) {
        return i == null ? 0 : i;
    }

    private static void send(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
}
