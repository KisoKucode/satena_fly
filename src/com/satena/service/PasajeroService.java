package com.satena.service;

import com.satena.dao.PasajeroDAO;
import com.satena.database.DatabaseConnection;
import com.satena.model.Pasajero;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class PasajeroService {
    private static final Logger logger = LoggerFactory.getLogger(PasajeroService.class);
    private final PasajeroDAO pasajeroDAO = new PasajeroDAO();
    public RegistrationResult registerPasajero(Pasajero pasajero) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            conn.setAutoCommit(false);
            try {

                if (pasajeroDAO.existeIdentificacion(pasajero.getIdentificacion())) {
                    conn.rollback();
                    return new RegistrationResult(false, "Identificación ya registrada");
                }


                if (pasajeroDAO.existeAsientoEnVuelo(pasajero.getAsiento(), pasajero.getIdVuelo())) {
                    conn.rollback();
                    return new RegistrationResult(false, "Asiento ya ocupado");
                }

                boolean inserted = pasajeroDAO.insertar(pasajero);
                if (!inserted) {
                    conn.rollback();
                    return new RegistrationResult(false, "Error al insertar pasajero");
                }

                conn.commit();
                return new RegistrationResult(true, "Registro exitoso");
            } finally {

                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignore) {
                    logger.debug("No se pudo restaurar autoCommit", ignore);
                }
            }
        } catch (SQLException e) {
            logger.error("Error transaccional al registrar pasajero", e);
            try {
                conn.rollback();
            } catch (SQLException ignore) {
                logger.debug("Rollback falló", ignore);
            }
            return new RegistrationResult(false, "Error de base de datos: " + e.getMessage());
        }
    }
}
