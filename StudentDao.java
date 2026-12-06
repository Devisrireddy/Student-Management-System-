package com.devisri.sms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the students table (create, read, update, delete, search). */
public class StudentDao {

    private static final String COLUMNS = "id, roll_no, name, email, department, year, phone";

    /** Returns all students, or only those matching the search text. */
    public List<Student> findAll(String search) throws SQLException {
        boolean hasSearch = search != null && !search.isBlank();
        String sql = "SELECT " + COLUMNS + " FROM students "
                + (hasSearch ? "WHERE name LIKE ? OR roll_no LIKE ? OR department LIKE ? " : "")
                + "ORDER BY roll_no";
        List<Student> result = new ArrayList<>();
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (hasSearch) {
                String like = "%" + search.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    public Student findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (roll_no, name, email, department, year, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.rollNo());
            ps.setString(2, s.name());
            ps.setString(3, s.email());
            ps.setString(4, s.department());
            ps.setInt(5, s.year());
            ps.setString(6, s.phone());
            ps.executeUpdate();
        }
    }

    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET roll_no = ?, name = ?, email = ?, "
                + "department = ?, year = ?, phone = ? WHERE id = ?";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.rollNo());
            ps.setString(2, s.name());
            ps.setString(3, s.email());
            ps.setString(4, s.department());
            ps.setInt(5, s.year());
            ps.setString(6, s.phone());
            ps.setInt(7, s.id());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("roll_no"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department"),
                rs.getInt("year"),
                rs.getString("phone"));
    }
}
