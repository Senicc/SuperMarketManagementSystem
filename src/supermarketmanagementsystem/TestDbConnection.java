package supermarketmanagementsystem;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestDbConnection {
    public static void main(String[] args) {
        try {
            System.out.println("Tentative de connexion à la base de données...");
            
            // Essayez plusieurs combinaisons :
            
            // Option 1 : localhost port standard
            try {
                Connection connect = DriverManager.getConnection("jdbc:mysql://localhost:3307/market", "root", "");
                System.out.println("Connexion réussie avec localhost:3306!");
                connect.close();
            } catch (Exception e) {
                System.out.println("Échec avec localhost:3306: " + e.getMessage());
            }
            
            // Option 2 : 127.0.0.1 port standard
            try {
                Connection connect = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/market", "root", "");
                System.out.println("Connexion réussie avec 127.0.0.1:3306!");
                connect.close();
            } catch (Exception e) {
                System.out.println("Échec avec 127.0.0.1:3306: " + e.getMessage());
            }
            
            // Option 3 : 127.0.0.1 port 307
            try {
                Connection connect = DriverManager.getConnection("jdbc:mysql://127.0.0.1:307/market", "root", "");
                System.out.println("Connexion réussie avec 127.0.0.1:307!");
                connect.close();
            } catch (Exception e) {
                System.out.println("Échec avec 127.0.0.1:307: " + e.getMessage());
            }
            
            // Option 4 : 127.0.0.1 port 3307 (au cas où ce serait une erreur de frappe)
            try {
                Connection connect = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3307/market", "root", "");
                System.out.println("Connexion réussie avec 127.0.0.1:3307!");
                connect.close();
            } catch (Exception e) {
                System.out.println("Échec avec 127.0.0.1:3307: " + e.getMessage());
            }
            
            // Option 5 : avec paramètres supplémentaires
            try {
                Connection connect = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/market?useSSL=false&allowPublicKeyRetrieval=true", 
                    "root", "");
                System.out.println("Connexion réussie avec paramètres supplémentaires!");
                connect.close();
            } catch (Exception e) {
                System.out.println("Échec avec paramètres supplémentaires: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("Erreur générale: " + e.getMessage());
            e.printStackTrace();
        }
    }
}