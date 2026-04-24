package com.boostphysioclinic.infrastructure.persistence;

import com.boostphysioclinic.application.persistence.PatientRepository;
import com.boostphysioclinic.domain.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class JdbcPatientRepository implements PatientRepository {

    private final String url;
    private final String user;
    private final String pass;

    public JdbcPatientRepository(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
    }

    @Override
    public void save(Patient patient) {
        if (patient == null) return;

        // H2 path (safe)
        if (url.startsWith("jdbc:h2:")) {
            String sql = "MERGE INTO patients (id, name, address, phone) KEY(id) VALUES (?, ?, ?, ?)";
            try (Connection c = DriverManager.getConnection(url, user, pass);
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, patient.getId());
                ps.setString(2, patient.getName());
                ps.setString(3, patient.getAddress());
                ps.setString(4, patient.getPhone());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to save patient (H2)", e);
            }
            return;
        }

        // PostgreSQL path
        String sql = """
            INSERT INTO patients (id, name, address, phone)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
              name = EXCLUDED.name,
              address = EXCLUDED.address,
              phone = EXCLUDED.phone
            """;

        try (Connection c = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, patient.getId());
            ps.setString(2, patient.getName());
            ps.setString(3, patient.getAddress());
            ps.setString(4, patient.getPhone());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save patient (Postgres)", e);
        }
    }

    @Override
    public void deleteById(String patientId) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection c = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, patientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete patient", e);
        }
    }

    @Override
    public List<Patient> findAll() {
        String sql = "SELECT id, name, address, phone FROM patients ORDER BY id";
        List<Patient> out = new ArrayList<>();

        try (Connection c = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(new Patient(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("phone")
                ));
            }
            return out;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load patients", e);
        }
    }
}