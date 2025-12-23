package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;

import java.io.IOException;

public class StatisticsController {

    // --- FXML PRVKY ---
    @FXML private BarChart<String, Number> statsChart;
    @FXML private Label periodLabel;
    @FXML private Label totalTimeLabel;
    @FXML private ImageView modeIconView; // Ikona vlevo dole (káva)

    // --- PROMĚNNÉ PRO POPUP MENU ---
    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();

    @FXML
    public void initialize() {
        System.out.println("Statistiky načteny.");

        // 1. Nastavení efektu pro bílé ikony
        whiteEffect.setBrightness(1.0);

        // 2. Bezpečné načtení ikon
        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));
        } catch (Exception e) {
            System.err.println("Chyba načítání ikon v StatisticsController.");
        }

        // 3. Naplnění grafu daty
        loadChartData();
    }

    private void loadChartData() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Po", 2.5));
        series.getData().add(new XYChart.Data<>("Út", 4.0));
        series.getData().add(new XYChart.Data<>("St", 3.2));
        series.getData().add(new XYChart.Data<>("Čt", 5.5));
        series.getData().add(new XYChart.Data<>("Pá", 1.0));
        series.getData().add(new XYChart.Data<>("So", 6.0));
        series.getData().add(new XYChart.Data<>("Ne", 2.0));

        statsChart.getData().add(series);
    }

    // --- NAVIGACE TÝDNŮ ---
    @FXML
    void handlePrevious() {
        System.out.println("Předchozí týden");
        periodLabel.setText("Minulý týden");
        // Zde bys v budoucnu načetl jiná data
    }

    @FXML
    void handleNext() {
        System.out.println("Další týden");
        periodLabel.setText("Tento týden");
    }

    // =========================================================
    // === NAVIGACE SPODNÍ LIŠTY (FIX VELIKOSTI OKNA) ===
    // =========================================================

    @FXML
    void handleHomeClick(MouseEvent event) {
        changeScene(event, "/fxml/MainLayout.fxml");
    }

    @FXML
    void handleSettingsClick(MouseEvent event) {
        changeScene(event, "/fxml/Settings.fxml");
    }

    // Univerzální metoda pro změnu scény bez změny velikosti okna
    private void changeScene(MouseEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            // Získáme aktuální scénu
            Scene currentScene = ((Node) event.getSource()).getScene();

            // DŮLEŽITÉ: Pouze vyměníme kořenový prvek scény.
            // Okno (Stage) zůstává stejné, velikost se nemění.
            currentScene.setRoot(root);


        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Chyba při načítání scény: " + fxmlPath);
        }
    }

    // =========================================================
    // === POPUP MENU (Káva/Práce) ===
    // =========================================================

    @FXML
    void handleCoffeeClick(MouseEvent event) {
        Popup popup = new Popup();
        popup.setAutoHide(true);

        // Položka Práce
        HBox workItem = createCustomMenuItem("Práce", iconWork);
        workItem.getStyleClass().add("first-item");
        workItem.setOnMouseClicked(e -> {
            if (iconWork != null) modeIconView.setImage(iconWork);
            popup.hide();
        });

        Region separator = new Region();
        separator.getStyleClass().add("mode-separator");

        // Položka Doma
        HBox homeItem = createCustomMenuItem("Doma", iconCoffee);
        homeItem.getStyleClass().add("last-item");
        homeItem.setOnMouseClicked(e -> {
            if (iconCoffee != null) modeIconView.setImage(iconCoffee);
            popup.hide();
        });

        VBox popupContainer = new VBox(workItem, separator, homeItem);
        popupContainer.getStyleClass().add("mode-popup-container");

        // Načtení stylů pro popup
        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception e) {}

        popup.getContent().add(popupContainer);

        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        // Zobrazení popupu
        popup.show(source, bounds.getMinX() - 22, bounds.getMinY() - 128);
    }

    private HBox createCustomMenuItem(String text, Image iconImage) {
        ImageView icon = new ImageView();
        if (iconImage != null) {
            icon.setImage(iconImage);
            icon.setFitWidth(24);
            icon.setFitHeight(24);
            icon.setEffect(whiteEffect);
        }
        Label label = new Label(text);
        label.getStyleClass().add("mode-menu-label");

        HBox itemBox = new HBox(icon, label);
        itemBox.getStyleClass().add("mode-menu-item");
        return itemBox;
    }
}