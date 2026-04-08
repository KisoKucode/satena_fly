 package com.satena.dao;

import com.satena.database.DatabaseConnection;
import com.satena.model.Destino;
import com.satena.model.Vuelo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.satena.model.Pasajero;
import com.satena.dao.PasajeroDAO;

public class VueloDAO {
    private static final Logger logger = LoggerFactory.getLogger(VueloDAO.class);
    private final Connection connection;
    private final DestinoDAO destinoDAO;

    public VueloDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.destinoDAO = new DestinoDAO();
    }

    public boolean insertar(Vuelo vuelo) {
        String sql = "INSERT INTO vuelos (numero_vuelo, id_destino, fecha_hora, capacidad) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, vuelo.getNumeroVuelo());
            pstmt.setInt(2, vuelo.getDestino().getId());
            pstmt.setString(3, vuelo.getFechaHora().toString());
            pstmt.setInt(4, vuelo.getCapacidad());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("Error al insertar vuelo {}", vuelo.getNumeroVuelo(), e);
            return false;
        }
    }

    public List<Vuelo> obtenerTodos() {
        List<Vuelo> vuelos = new ArrayList<>();
        String sql = "SELECT id, numero_vuelo, id_destino, fecha_hora, capacidad FROM vuelos";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int idDestino = rs.getInt("id_destino");
                Destino destino = destinoDAO.obtenerPorId(idDestino);
                LocalDateTime fechaHora = LocalDateTime.parse(rs.getString("fecha_hora"));
                Vuelo vuelo = new Vuelo(
                        rs.getInt("id"),
                        rs.getString("numero_vuelo"),
                        destino,
                        fechaHora,
                        rs.getInt("capacidad")
                );
                // Cargar pasajeros asociados a este vuelo
                try {
                    PasajeroDAO pasajeroDAO = new PasajeroDAO();
                    List<Pasajero> pasajeros = pasajeroDAO.obtenerPorVueloId(rs.getInt("id"));
                    vuelo.setPasajeros(pasajeros);
                } catch (Exception ex) {
                    logger.warn("No se pudieron cargar pasajeros para vuelo id={}", rs.getInt("id"));
                }
                vuelos.add(vuelo);
            }
        } catch (SQLException e) {
            logger.error("Error al obtener vuelos", e);
        }
        return vuelos;
    }

    public Vuelo obtenerPorId(int id) {
        String sql = "SELECT id, numero_vuelo, id_destino, fecha_hora, capacidad FROM vuelos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int idDestino = rs.getInt("id_destino");
                    Destino destino = destinoDAO.obtenerPorId(idDestino);
                    LocalDateTime fechaHora = LocalDateTime.parse(rs.getString("fecha_hora"));
                    return new Vuelo(
                            rs.getInt("id"),
                            rs.getString("numero_vuelo"),
                            destino,
                            fechaHora,
                            rs.getInt("capacidad")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Error al obtener vuelo por id {}", id, e);
        }
        return null;
    }
}
