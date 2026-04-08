package com.satena.dao;

import com.satena.database.DatabaseConnection;
import com.satena.model.Pasajero;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PasajeroDAO {
    private static final Logger logger = LoggerFactory.getLogger(PasajeroDAO.class);
    private static final String IDENT_TOKEN = "identificacion";
    private final java.sql.Connection connection;

    public PasajeroDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean insertar(Pasajero pasajero) {
        String sql = "INSERT INTO pasajeros (nombre, apellido, identificacion, numero_telefonico, asiento, id_vuelo, fecha_registro) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, pasajero.getNombre());
            pstmt.setString(2, pasajero.getApellido());
            pstmt.setString(3, pasajero.getIdentificacion());
            pstmt.setString(4, pasajero.getNumeroTelefonico());
            pstmt.setString(5, pasajero.getAsiento());
            pstmt.setInt(6, pasajero.getIdVuelo());
            pstmt.setString(7, java.time.LocalDateTime.now().toString());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            // If the error is due to unique constraint on (id_vuelo, asiento) or identificacion, provide clearer logging
            String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (msg.contains("unique") || msg.contains("constraint") || msg.contains("idx_pasajeros_vuelo_asiento") || msg.contains(IDENT_TOKEN)) {
                logger.warn("Inserción inválida - posible duplicado (identificación o asiento ocupado): {} - vuelo={}, asiento={}",
                        pasajero.getIdentificacion(), pasajero.getIdVuelo(), pasajero.getAsiento());
            } else {
                logger.error("Error al insertar pasajero {}", pasajero.getIdentificacion(), e);
            }
            return false;
        }
    }

    public boolean existeAsientoEnVuelo(String asiento, int idVuelo) {
        String sql = "SELECT COUNT(*) FROM pasajeros WHERE asiento = ? AND id_vuelo = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, asiento);
            pstmt.setInt(2, idVuelo);
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error al verificar asiento {} para vuelo {}", asiento, idVuelo, e);
            return false;
        }
    }

    public List<Pasajero> obtenerPorVueloId(int idVuelo) {
        List<Pasajero> pasajeros = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, identificacion, numero_telefonico, asiento FROM pasajeros WHERE id_vuelo = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idVuelo);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
            Pasajero pasajero = new Pasajero(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString(IDENT_TOKEN),
                rs.getString("numero_telefonico"),
                rs.getString("asiento"),
                idVuelo
            );
                    pasajeros.add(pasajero);
                }
            }
        } catch (SQLException e) {
            logger.error("Error al obtener pasajeros para vuelo {}", idVuelo, e);
        }
        return pasajeros;
    }

    public List<Pasajero> obtenerTodos() {
        List<Pasajero> pasajeros = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, identificacion, numero_telefonico, asiento, id_vuelo FROM pasajeros";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
        Pasajero pasajero = new Pasajero(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("apellido"),
            rs.getString(IDENT_TOKEN),
            rs.getString("numero_telefonico"),
            rs.getString("asiento"),
            rs.getInt("id_vuelo")
        );
                pasajeros.add(pasajero);
            }
        } catch (SQLException e) {
            logger.error("Error al obtener todos los pasajeros", e);
        }
        return pasajeros;
    }

    public boolean existeIdentificacion(String identificacion) {
        String sql = "SELECT COUNT(*) FROM pasajeros WHERE identificacion = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, identificacion);
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error al verificar identificacion {}", identificacion, e);
            return false;
        }
    }
}
