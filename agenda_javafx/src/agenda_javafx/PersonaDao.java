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

public class PersonaDao {
    private final Database db;
    private final TelefonoDao telefonoDao;

    public PersonaDao(Database db) {
        this.db = db;
        this.telefonoDao = new TelefonoDao(db);
    }

    public Persona create(Persona p) throws SQLException {
        String sql = "INSERT INTO Personas (nombre, direccion) VALUES (?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
            // insertar telefonos (si hay)
            for (Telefono t : p.getTelefonos()) {
                t.setPersonaId(p.getId());
                telefonoDao.create(t);
            }
        }
        return p;
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Personas WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public boolean update(Persona p) throws SQLException {
        String sql = "UPDATE Personas SET nombre=?, direccion=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDireccion());
            ps.setInt(3, p.getId());
            int rows = ps.executeUpdate();
            // Manejo simple de telefonos: borrar existentes y volver a insertar
            telefonoDao.deleteByPersonaId(p.getId());
            for (Telefono t : p.getTelefonos()) {
                t.setPersonaId(p.getId());
                telefonoDao.create(t);
            }
            return rows > 0;
        }
    }

    public Persona findById(int id) throws SQLException {
        String sql = "SELECT id, nombre, direccion FROM Personas WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"));
                    p.setTelefonos(telefonoDao.findByPersonaId(p.getId()));
                    return p;
                }
            }
        }
        return null;
    }

    public List<Persona> findAll() throws SQLException {
        List<Persona> list = new ArrayList<>();
        String sql = "SELECT id, nombre, direccion FROM Personas";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"));
                p.setTelefonos(telefonoDao.findByPersonaId(p.getId()));
                list.add(p);
            }
        }
        return list;
    }
}

