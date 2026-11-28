package com.project;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.InputStream;

/**
 * Cel·la personalitzada per als ListView.
 * Dibuixa cada fila combinant una miniatura de la imatge a l'esquerra i el nom a la dreta.
 */
public class ControllerListItem extends ListCell<Controller.NintendoItem> {

    private final ImageView imageView = new ImageView();
    private final HBox box = new HBox(15);

    public ControllerListItem() {
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(5));

        // Mida fixa per a les miniatures de la llista
        imageView.setFitWidth(75);
        imageView.setFitHeight(65);
        imageView.setPreserveRatio(true);

        box.getChildren().add(imageView);
    }

    /**
     * Mètode que JavaFX crida automàticament cada vegada que ha de pintar
     * o reciclar una fila de la llista.
     */
    @Override
    protected void updateItem(Controller.NintendoItem item, boolean empty) {
        super.updateItem(item, empty);

        // Si la fila és buida, netegem el text i els gràfics per evitar dades residuals
        if (empty || item == null) {
            setText(null);
            setGraphic(null);
            return;
        }

        // Assignem el nom de l'element i la mida de lletra
        setText(item.name);
        setStyle("-fx-font-size: 18px;");

        // Netegem la imatge anterior abans de carregar la nova
        imageView.setImage(null);

        if (item.image != null && !item.image.isBlank()) {
            InputStream stream = getClass().getResourceAsStream("/icons/data/images/" + item.image);
            if (stream != null) {
                imageView.setImage(new Image(stream));
            }
        }

        // Mostrem el contenidor HBox amb la imatge al costat del text
        setGraphic(box);
    }
}