package com.satena.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:satena_fly.db";

    private DatabaseConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
            logger.info("Database connection established and initialized");
        } catch (ClassNotFoundException | SQLException e) {
            logger.error("Error initializing database connection", e);
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeDatabase() throws SQLException {
    
    String createDestinosTable = "CREATE TABLE IF NOT EXISTS destinos (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "nombre TEXT NOT NULL," +
        "pais TEXT NOT NULL," +
        "ciudad TEXT NOT NULL" +
        ")";

    String createVuelosTable = "CREATE TABLE IF NOT EXISTS vuelos (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "numero_vuelo TEXT NOT NULL UNIQUE," +
        "id_destino INTEGER NOT NULL," +
        "fecha_hora TEXT NOT NULL," +
        "capacidad INTEGER NOT NULL," +
        "FOREIGN KEY(id_destino) REFERENCES destinos(id)" +
        ")";

    String createPasajerosTable = "CREATE TABLE IF NOT EXISTS pasajeros (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
        "nombre TEXT NOT NULL," +
        "apellido TEXT NOT NULL," +
        "identificacion TEXT NOT NULL UNIQUE," +
        "numero_telefonico TEXT NOT NULL," +
        "asiento TEXT NOT NULL," +
        "id_vuelo INTEGER NOT NULL," +
        "fecha_registro TEXT NOT NULL," +
        "FOREIGN KEY(id_vuelo) REFERENCES vuelos(id)" +
        ")";

    try (Statement stmt = connection.createStatement()) {
        stmt.execute(createDestinosTable);
        stmt.execute(createVuelosTable);
        stmt.execute(createPasajerosTable);

        
        try {
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_pasajeros_identificacion ON pasajeros(identificacion)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_pasajeros_id_vuelo ON pasajeros(id_vuelo)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_vuelos_numero_vuelo ON vuelos(numero_vuelo)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_vuelos_id_destino ON vuelos(id_destino)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_destinos_nombre ON destinos(nombre)");
                // Ensure a seat can't be assigned twice on the same flight
                stmt.execute("CREATE UNIQUE INDEX IF NOT EXISTS idx_pasajeros_vuelo_asiento ON pasajeros(id_vuelo, asiento)");
        } catch (SQLException e) {
            
            logger.debug("Indices may already exist or could not be created", e);
        }
    }
    }

    public void insertarDestinosIniciales() {
        try {
            
            try (Statement stmt = connection.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM destinos")) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    try (Statement insertStmt = connection.createStatement()) {
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Bogotá', 'Colombia', 'Bogotá')");
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Medellín', 'Colombia', 'Medellín')");
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Cali', 'Colombia', 'Cali')");
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Cartagena', 'Colombia', 'Cartagena')");
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Santa Marta', 'Colombia', 'Santa Marta')");
                        insertStmt.execute("INSERT INTO destinos (nombre, pais, ciudad) VALUES ('Barranquilla', 'Colombia', 'Barranquilla')");
                        logger.info("Initial destinations inserted successfully");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting initial destinations", e);
        }
    }

    public void insertarVuelosIniciales() {
        
        logger.debug("Vuelos no se insertan automáticamente - serán agregados manualmente");
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed successfully");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }
}
