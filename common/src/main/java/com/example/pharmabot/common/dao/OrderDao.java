package com.example.pharmabot.common.dao;

import com.example.pharmabot.common.Database;
import com.example.pharmabot.common.domain.PrescriptionOrder;
import java.sql.*;
import java.time.Instant;
import java.util.*;

public class OrderDao {
  public void insert(PrescriptionOrder o) {
    String sql = "INSERT INTO orders(id, patient_name, ndc, quantity, status, notes, created_at) VALUES(?,?,?,?,?,?,?)";
    try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, o.getId());
      ps.setString(2, o.getPatientName());
      ps.setString(3, o.getDrugNdc());
      ps.setInt(4, o.getQuantity());
      ps.setString(5, o.getStatus().name());
      ps.setString(6, o.getNotes());
      ps.setString(7, o.getCreatedAt().toString());
      ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  public void updateStatus(String id, PrescriptionOrder.Status status) {
    try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE orders SET status=? WHERE id=?")) {
      ps.setString(1, status.name());
      ps.setString(2, id);
      ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  public Optional<PrescriptionOrder> findById(String id) {
    try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM orders WHERE id=?")) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  public List<PrescriptionOrder> findByPatient(String nameLike) {
    List<PrescriptionOrder> out = new ArrayList<>();
    try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM orders WHERE patient_name LIKE ? ORDER BY created_at DESC")) {
      ps.setString(1, "%" + nameLike + "%");
      try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(map(rs)); }
    } catch (SQLException e) { throw new RuntimeException(e); }
    return out;
  }

  public List<PrescriptionOrder> listRecent(int limit) {
    List<PrescriptionOrder> out = new ArrayList<>();
    try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM orders ORDER BY created_at DESC LIMIT ?")) {
      ps.setInt(1, limit);
      try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(map(rs)); }
    } catch (SQLException e) { throw new RuntimeException(e); }
    return out;
  }

  private PrescriptionOrder map(ResultSet rs) throws SQLException {
    return new PrescriptionOrder(
      rs.getString("id"),
      rs.getString("patient_name"),
      rs.getString("ndc"),
      rs.getInt("quantity"),
      PrescriptionOrder.Status.valueOf(rs.getString("status")),
      rs.getString("notes"),
      Instant.parse(rs.getString("created_at"))
    );
  }
}