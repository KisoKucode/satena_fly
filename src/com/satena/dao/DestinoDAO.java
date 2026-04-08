package com.satena.dao;

import com.satena.database.DatabaseConnection;
import com.satena.model.Destino;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DestinoDAO {
    private static final Logger logger = LoggerFactory.getLogger(DestinoDAO.class);
    private final Connection connection;

    public DestinoDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public List<Destino> obtenerTodos() {
        List<Destino> destinos = new ArrayList<>();
        String sql = "SELECT id, nombre, pais, ciudad FROM destinos";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Destino destino = new Destino(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("pais"),
                        rs.getString("ciudad")
                );
                destinos.add(destino);
            }
        } catch (SQLException e) {
            logger.error("Error al obtener destinos", e);
        }
        return destinos;
    }

    public Destino obtenerPorId(int id) {
        String sql = "SELECT id, nombre, pais, ciudad FROM destinos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Destino(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("pais"),
                            rs.getString("ciudad")
                    );
                }
            }
        } catch (SQLException e) {
            logger.error("Error al obtener destino por id {}", id, e);
        }
        return null;
    }
}
