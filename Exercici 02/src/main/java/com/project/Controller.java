package com.project;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador principal que gestiona la lògica de la interfície adaptativa,
 * la càrrega de dades des d'arxius JSON i la navegació entre vistes (Desktop/Mòbil).
 */
public class Controller {

    // Contenidor principal de l'aplicació (dividit en Top, Left, Center, etc.)
    private BorderPane root;

    // Components de la vista d'escriptori (Desktop)
    private ComboBox<String> categoryCombo;
    private ListView<NintendoItem> listView;
    private ImageView detailImage;
    private Label detailTitle;
    private Label detailInfo;

    // Estat actual de la categoria seleccionada (per defecte "Jocs")
    private String currentCategory = "Jocs";

    // Llista en memòria amb els elements carregats de l'arxiu JSON actual
    private final List<NintendoItem> items = new ArrayList<>();

    /**
     * Inicialitza l'estructura base de la interfície i carrega la vista inicial.
     */
    public BorderPane createView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: white;");

        // Capçalera superior fixa per a totes les vistes
        Label header = new Label("Nintendo DB");
        header.setMaxWidth(Double.MAX_VALUE);
        header.setAlignment(Pos.CENTER);
        header.setStyle("""
                -fx-background-color: #4b9bea;
                -fx-font-size: 30px;
                -fx-padding: 25px;
                """);

        root.setTop(header);

        // Per defecte arrenquem amb la vista d'escriptori i les dades de "Jocs"
        crearVistaDesktop();
        cargarDatos("Jocs");

        return root;
    }

    /**
     * Construeix la interfície per a pantalles grans (escriptori):
     * Panell esquerre amb selector i llista, i panell central amb el detall.
     */
    private void crearVistaDesktop() {
        // --- PANELL ESQUERRE (Selector de categoria + Llista) ---
        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setPrefWidth(380);

        categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Personatges", "Jocs", "Consoles");
        categoryCombo.setValue(currentCategory);
        categoryCombo.setMaxWidth(Double.MAX_VALUE);

        // Quan canvia la categoria al desplegable, recarreguem les dades
        categoryCombo.setOnAction(event -> {
            currentCategory = categoryCombo.getValue();
            cargarDatos(currentCategory);
        });

        listView = new ListView<>();
        // Assignem la cel·la personalitzada (imatge + nom) per a cada fila
        listView.setCellFactory(param -> new ControllerListItem());

        // En fer clic a un element de la llista, mostrem el seu detall a la dreta
        listView.setOnMouseClicked(event -> {
            NintendoItem item = listView.getSelectionModel().getSelectedItem();
            if (item != null) {
                mostrarDetalle(item);
            }
        });

        // Fem que la llista ocupi tota l'alçada disponible del panell esquerre
        VBox.setVgrow(listView, Priority.ALWAYS);

        leftPanel.getChildren().addAll(categoryCombo, listView);
        root.setLeft(leftPanel);

        // --- PANELL CENTRAL/DRET (Detall de l'element seleccionat) ---
        VBox rightPanel = new VBox(25);
        rightPanel.setAlignment(Pos.TOP_CENTER);
        rightPanel.setPadding(new Insets(50));

        detailImage = new ImageView();
        detailImage.setFitWidth(350);
        detailImage.setFitHeight(300);
        detailImage.setPreserveRatio(true);

        detailTitle = UtilsViews.createTitle("Nintendo DB");
        detailInfo = UtilsViews.createDescription("");

        rightPanel.getChildren().addAll(detailImage, detailTitle, detailInfo);
        root.setCenter(rightPanel);
    }

    /**
     * Canvia dinàmicament entre la vista mòbil i la d'escriptori
     * segons l'amplada actual de la finestra.
     */
    public void updateResponsiveView(double width) {
        if (width < 700) {
            crearVistaMobile();
        } else {
            crearVistaDesktop();
            cargarDatos(currentCategory);
        }
    }

    /**
     * Construeix el menú principal per a pantalles estretes (mòbil):
     * Elimina el panell lateral i mostra botons de categoria a pantalla completa.
     */
    private void crearVistaMobile() {
        VBox menu = new VBox();
        menu.setStyle("-fx-background-color: white;");

        crearBotonCategoria(menu, "Personatges");
        crearBotonCategoria(menu, "Jocs");
        crearBotonCategoria(menu, "Consoles");

        root.setLeft(null);
        root.setCenter(menu);
    }

    /**
     * Crea un botó estilitzat per al menú de categories en mode mòbil.
     */
    private void crearBotonCategoria(VBox container, String categoria) {
        Button button = new Button(categoria);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #dddddd;
                -fx-border-width: 0 0 1 0;
                -fx-font-size: 20px;
                -fx-padding: 20px;
                """);

        // En prémer la categoria, passem a la subvista de llista mòbil
        button.setOnAction(event -> {
            currentCategory = categoria;
            mostrarListaMobile(categoria);
        });

        container.getChildren().add(button);
    }

    /**
     * Llegeix l'arxiu JSON corresponent a la categoria escollida,
     * omple la llista d'objectes NintendoItem i actualitza la interfície.
     */
    private void cargarDatos(String categoria) {
        items.clear();

        // Determinem quin fitxer JSON toca carregar
        String archivo;
        switch (categoria) {
            case "Personatges":
                archivo = "characters.json";
                break;
            case "Consoles":
                archivo = "consoles.json";
                break;
            default:
                archivo = "games.json";
                break;
        }

        try {
            // Llegim l'arxiu des de la carpeta resources
            InputStream input = getClass().getResourceAsStream("/icons/data/" + archivo);

            if (input == null) {
                System.out.println("No se encuentra: " + archivo);
                return;
            }

            // Convertim els bytes de l'arxiu a text UTF-8 i el parsejem com a array JSON
            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            JsonArray array = JsonParser.parseString(json).getAsJsonArray();

            // Recorrem cada objecte del JSON i el mapegem a un NintendoItem
            for (JsonElement element : array) {
                JsonObject obj = element.getAsJsonObject();
                NintendoItem item = new NintendoItem();

                // Camps comuns a totes les categories
                item.name = getString(obj, "name");
                item.image = getString(obj, "image");

                // Camps específics de Jocs
                if (categoria.equals("Jocs")) {
                    item.year = getString(obj, "year");
                    item.type = getString(obj, "type");
                    item.plot = getString(obj, "plot");
                }

                // Camps específics de Consoles
                if (categoria.equals("Consoles")) {
                    item.date = getString(obj, "date");
                    item.procesador = getString(obj, "procesador");
                    item.color = getString(obj, "color");
                    item.unitsSold = getString(obj, "units_sold");
                }

                // Camps específics de Personatges
                if (categoria.equals("Personatges")) {
                    item.color = getString(obj, "color");
                    item.game = getString(obj, "game");
                }

                items.add(item);
            }

            // Si estem a la vista d'escriptori, bolquem les dades al ListView
            // i seleccionem automàticament el primer element
            if (listView != null) {
                listView.getItems().setAll(items);

                if (!items.isEmpty()) {
                    listView.getSelectionModel().select(0);
                    mostrarDetalle(items.get(0));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Mètode auxiliar per extreure de forma segura un String d'un JsonObject
     * evitant errors si el camp no existeix o és null.
     */
    private String getString(JsonObject object, String campo) {
        if (object.has(campo) && !object.get(campo).isJsonNull()) {
            return object.get(campo).getAsString();
        }
        return "";
    }

    /**
     * Actualitza el panell dret de la vista d'escriptori amb les dades i la imatge
     * de l'element seleccionat.
     */
    private void mostrarDetalle(NintendoItem item) {
        detailTitle.setText(item.name);
        detailInfo.setText(obtenerInformacion(item));

        // Càrrega de la imatge de detall
        if (item.image != null && !item.image.isBlank()) {
            InputStream stream = getClass().getResourceAsStream("/icons/data/images/" + item.image);
            if (stream != null) {
                detailImage.setImage(new Image(stream));
            }
        }
    }

    /**
     * Mostra la subvista amb el llistat d'elements d'una categoria en mode mòbil.
     */
    private void mostrarListaMobile(String categoria) {
        cargarDatos(categoria);

        VBox container = new VBox(10);
        container.setPadding(new Insets(15));

        Label title = UtilsViews.createTitle(categoria);

        ListView<NintendoItem> lista = new ListView<>();
        lista.getItems().setAll(items);
        lista.setCellFactory(param -> new ControllerListItem());

        // En tocar un element de la llista mòbil, naveguem al seu detall
        lista.setOnMouseClicked(event -> {
            NintendoItem item = lista.getSelectionModel().getSelectedItem();
            if (item != null) {
                mostrarDetalleMobile(item);
            }
        });

        VBox.setVgrow(lista, Priority.ALWAYS);

        container.getChildren().addAll(title, lista);
        root.setCenter(container);
    }

    /**
     * Mostra la subvista amb el detall d'un element en mode mòbil,
     * incloent un botó per tornar enrere a la llista.
     */
    private void mostrarDetalleMobile(NintendoItem item) {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_CENTER);
        container.setPadding(new Insets(20));

        // Botó de navegació enrere
        Button back = new Button("← Tornar");
        back.setOnAction(event -> mostrarListaMobile(currentCategory));

        ImageView image = new ImageView();
        image.setFitWidth(300);
        image.setFitHeight(300);
        image.setPreserveRatio(true);

        InputStream stream = getClass().getResourceAsStream("/icons/data/images/" + item.image);
        if (stream != null) {
            image.setImage(new Image(stream));
        }

        Label name = UtilsViews.createTitle(item.name);
        Label info = UtilsViews.createDescription(obtenerInformacion(item));

        container.getChildren().addAll(back, image, name, info);
        root.setCenter(container);
    }

    /**
     * Formata el text descriptiu d'un element segons la categoria activa.
     */
    private String obtenerInformacion(NintendoItem item) {
        if (currentCategory.equals("Jocs")) {
            return "Any: " + item.year
                    + "\n\nTipus: " + item.type
                    + "\n\n" + item.plot;
        }

        if (currentCategory.equals("Consoles")) {
            return "Data: " + item.date
                    + "\n\nProcessador: " + item.procesador
                    + "\n\nColor: " + item.color
                    + "\n\nUnitats venudes: " + item.unitsSold;
        }

        // Per defecte ("Personatges")
        return "Color: " + item.color + "\n\nJoc: " + item.game;
    }

    /**
     * Classe model que emmagatzema tots els possibles atributs
     * d'un element carregat des dels fitxers JSON.
     */
    public static class NintendoItem {
        String name;
        String image;

        // Atributs de Jocs
        String year;
        String type;
        String plot;

        // Atributs de Consoles
        String date;
        String procesador;
        String color;
        String unitsSold;

        // Atributs de Personatges
        String game;
        String description;
    }
}