package supermarketmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Classe utilitaire pour gérer la connexion à la base de données MySQL
 * @author ASUS
 */
public class database {
    
    /**
     * Établit une connexion avec la base de données MySQL
     * @return Objet Connection ou null en cas d'échec
     */
    public static Connection connectDb() {
        Connection connect = null;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            connect = DriverManager.getConnection(
    "jdbc:mysql://127.0.0.1:3307/market?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8", 
    "root", 
    "");
            return connect;
        } catch (ClassNotFoundException e) {
            showErrorAlert("Driver MySQL introuvable", 
                    "Veuillez vous assurer que le pilote MySQL est correctement installé.\n" +
                    "Erreur: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            showErrorAlert("Erreur de connexion à la base de données", 
                "Impossible de se connecter à la base de données.\n" +
                "Vérifiez que:\n" +
                "1. Le serveur MySQL est démarré\n" +
                "2. La base de données 'market' existe\n" +
                "3. Le nom d'utilisateur et mot de passe sont corrects\n\n" +
                "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Affiche une boîte de dialogue d'erreur
     * @param title Le titre de la boîte de dialogue
     * @param content Le contenu du message d'erreur
     */
    private static void showErrorAlert(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}