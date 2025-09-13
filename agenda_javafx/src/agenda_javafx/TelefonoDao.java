/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agenda_javafx;

/**
 *
 * @author Asus TUF
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TelefonoDao {
    private final Database db;

    public TelefonoDao(Database db) { this.db = db; }

    public Telefono create(Telefono t) throws SQLException {
        String sql = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getPersonaId());
            ps.setString(2, t.getTelefono());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getInt(1));
            }
        }
        return t;
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Telefonos WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Telefono> findByPersonaId(int personaId) throws SQLException {
        List<Telefono> list = new ArrayList<>();
        String sql = "SELECT id, personaId, telefono FROM Telefonos WHERE personaId = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Telefono(rs.getInt("id"), rs.getInt("personaId"), rs.getString("telefono")));
                }
            }
        }
        return list;
    }

    public boolean deleteByPersonaId(int personaId) throws SQLException {
        String sql = "DELETE FROM Telefonos WHERE personaId = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            ps.executeUpdate();
            return true;
        }
    }
}
