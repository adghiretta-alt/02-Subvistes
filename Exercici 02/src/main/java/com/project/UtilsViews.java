package com.project;

import javafx.scene.control.Label;

/**
 * Classe d'utilitat amb mètodes estàtics per crear components visuals
 * amb estils homogenis arreu de l'aplicació.
 */
public class UtilsViews {

    /**
     * Crea una etiqueta estilitzada com a títol principal.
     */
    public static Label createTitle(String text) {
        Label label = new Label(text);
        label.setStyle("""
                -fx-font-size: 30px;
                -fx-font-weight: bold;
                """);
        return label;
    }

    /**
     * Crea una etiqueta estilitzada per a textos descriptius llargs
     * amb salt de línia automàtic (wrapText).
     */
    public static Label createDescription(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("""
                -fx-font-size: 18px;
                """);
        return label;
    }
}