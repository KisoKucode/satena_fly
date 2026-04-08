import com.satena.gui.VentanaPrincipal;
import com.satena.database.DatabaseConnection;


public class Main {
    public static void main(String[] args) {
        
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        dbConnection.insertarDestinosIniciales();
        dbConnection.insertarVuelosIniciales();

        
        javax.swing.SwingUtilities.invokeLater(VentanaPrincipal::new);
    }
}


