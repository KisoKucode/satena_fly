import java.sql.*;

public class VerificarDestinos {
    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:satena_fly.db");
            
            System.out.println("=== DESTINOS ===");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, nombre, pais, ciudad FROM destinos")) {
                while (rs.next()) {
                    System.out.printf("ID: %d | Nombre: %s | País: %s | Ciudad: %s%n",
                            rs.getInt("id"), rs.getString("nombre"), 
                            rs.getString("pais"), rs.getString("ciudad"));
                }
            }
            
            System.out.println("\n=== VUELOS ===");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, numero_vuelo, id_destino, fecha_hora, capacidad FROM vuelos")) {
                while (rs.next()) {
                    System.out.printf("ID: %d | Número: %s | Destino ID: %d | Fecha: %s | Capacidad: %d%n",
                            rs.getInt("id"), rs.getString("numero_vuelo"),
                            rs.getInt("id_destino"), rs.getString("fecha_hora"),
                            rs.getInt("capacidad"));
                }
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
