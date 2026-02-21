package com.ophtalmo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("= DEMARRAGE APPLICATION =");
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 1000, 600);
            scene.getStylesheets().add(
            	    getClass().getResource("/views/login.css").toExternalForm()
            	);
            
            primaryStage.setTitle("Cabinet d'Ophtalmologie - Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            
            primaryStage.show();
            
            System.out.println(" Interface de connexion démarrée");
            
        } catch (Exception e) {
            System.err.println(" Erreur démarrage: " + e.getMessage());
            e.printStackTrace();
            
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Impossible de démarrer");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
    
    @Override
    public void stop() {
        System.out.println("= ARRET APPLICATION =");
        com.ophtalmo.database.DatabaseConnection.closeConnection();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}