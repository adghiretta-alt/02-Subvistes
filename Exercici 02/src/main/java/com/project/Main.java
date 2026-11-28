package com.project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Punt d'entrada de l'aplicació JavaFX.
 * Configura la finestra principal i escolta els canvis de mida per aplicar el disseny adaptatiu.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Controller controller = new Controller();
        BorderPane root = controller.createView();

        // Creem l'escena amb una mida inicial d'escriptori (1200x750)
        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("Nintendo DB");
        stage.setScene(scene);

        // Establim una mida mínima perquè la interfície no es trenqui
        stage.setMinWidth(400);
        stage.setMinHeight(500);

        stage.show();

        // Comprovem l'amplada inicial per ajustar la vista (Desktop o Mòbil)
        controller.updateResponsiveView(stage.getWidth());

        // Listener que detecta cada vegada que l'usuari redimensiona l'amplada de la finestra
        stage.widthProperty().addListener((obs, oldValue, newValue) -> {
            controller.updateResponsiveView(newValue.doubleValue());
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}