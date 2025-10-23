package supermarketmanagementsystem;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Contrôleur principal pour la gestion des interfaces de connexion
 * @author ASUS (modifié)
 */
public class FXMLDocumentController implements Initializable {
    
    @FXML private AnchorPane main_form;
    @FXML private AnchorPane admin_form;
    @FXML private AnchorPane employee_form;
    @FXML private TextField admin_username;
    @FXML private PasswordField admin_password;
    @FXML private Button admin_loginBtn;
    @FXML private Hyperlink admin_hyperLink;
    @FXML private TextField employee_id;
    @FXML private PasswordField employee_password;
    @FXML private Button employee_loginBtn;
    @FXML private Hyperlink employee_hyperLink;
    
    // Variables pour le déplacement de la fenêtre
    private double x = 0;
    private double y = 0;
    
    /**
     * Initialise le contrôleur
     * @param url L'URL de localisation
     * @param rb Le ResourceBundle
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Par défaut, afficher le formulaire d'administration
        admin_form.setVisible(true);
        employee_form.setVisible(false);
    }    
    
    /**
     * Connecte un administrateur en vérifiant ses identifiants dans la base de données
     */
    @FXML
    public void adminLogin() {
        String adminData = "SELECT * FROM admin WHERE username = ? AND password = ?";
        
        try {
            // Vérifier que les champs sont remplis
            if (admin_username.getText().isEmpty() || admin_password.getText().isEmpty()) {
                showAlert(AlertType.ERROR, "Erreur", "Veuillez remplir tous les champs.");
                return;
            }
            
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(adminData);
            prepare.setString(1, admin_username.getText());
            prepare.setString(2, admin_password.getText());
            ResultSet result = prepare.executeQuery();
            
            if (result.next()) {
                
                getData.username = admin_username.getText();
                
                showAlert(AlertType.INFORMATION, "Information", "Connexion réussie !");
                openDashboard("adminDashboard.fxml", "Tableau de bord - Administrateur", true);
            } else {
                showAlert(AlertType.ERROR, "Erreur", "Nom d'utilisateur ou mot de passe incorrect");
            }
            
            // Fermer les ressources
            result.close();
            prepare.close();
            connect.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Une erreur s'est produite: " + e.getMessage());
        }
    }
    
    /**
     * Connecte un employé en vérifiant ses identifiants dans la base de données
     */
    @FXML
    public void employeeLogin() {
        String employeeData = "SELECT * FROM employee WHERE employee_id = ? AND password = ?";
        
        try {
            // Vérifier que les champs sont remplis
            if (employee_id.getText().isEmpty() || employee_password.getText().isEmpty()) {
                showAlert(AlertType.ERROR, "Erreur", "Veuillez remplir tous les champs.");
                return;
            }
            
            Connection connect = database.connectDb();
            PreparedStatement prepare = connect.prepareStatement(employeeData);
            prepare.setString(1, employee_id.getText());
            prepare.setString(2, employee_password.getText());
            ResultSet result = prepare.executeQuery();
            
            if (result.next()) {
                // Stockage des informations de l'employé si nécessaire
                getData.employeeId = employee_id.getText();
                
                showAlert(AlertType.INFORMATION, "Information", "Connexion réussie !");
                openDashboard("employeeDashboard.fxml", "Tableau de bord - Employé", true);
            } else {
                showAlert(AlertType.ERROR, "Erreur", "ID employé ou mot de passe incorrect");
            }
            
            // Fermer les ressources
            result.close();
            prepare.close();
            connect.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Une erreur s'est produite: " + e.getMessage());
        }
    }
    
    /**
     * Ouvre un tableau de bord spécifique
     * @param fxmlFile Le fichier FXML à charger
     * @param title Le titre de la fenêtre
     * @param draggable Si la fenêtre peut être déplacée
     */
    private void openDashboard(String fxmlFile, String title, boolean draggable) {
        try {
            // Fermer la fenêtre de connexion
            admin_loginBtn.getScene().getWindow().hide();
            
            Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title);
            
            if (draggable) {
                // Configuration pour pouvoir déplacer la fenêtre
                root.setOnMousePressed((MouseEvent event) -> {
                    x = event.getSceneX();
                    y = event.getSceneY();
                });
                
                root.setOnMouseDragged((MouseEvent event) -> {
                    stage.setX(event.getScreenX() - x);
                    stage.setY(event.getScreenY() - y);
                });
                
                stage.initStyle(StageStyle.TRANSPARENT);
            }
            
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Impossible de charger le tableau de bord: " + e.getMessage());
        }
    }
    
    /**
     * Affiche une alerte à l'utilisateur
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param content Le contenu de l'alerte
     */
    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Bascule entre les formulaires de connexion admin et employé
     * @param event L'événement déclenché par le clic sur l'hyperlien
     */
    @FXML
    public void switchForm(ActionEvent event) {
        if (event.getSource() == admin_hyperLink) {
            admin_form.setVisible(false);
            employee_form.setVisible(true);
        } else if (event.getSource() == employee_hyperLink) {
            admin_form.setVisible(true);
            employee_form.setVisible(false);
        }
    }
    
    /**
     * Ferme l'application
     */
    @FXML
    public void close() {
        System.exit(0);
    }
}