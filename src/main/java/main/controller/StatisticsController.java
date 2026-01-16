package main.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.StackedBarChart;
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
import javafx.stage.Stage;
import main.controller.PopupData;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;

public class StatisticsController {

    @FXML private StackedBarChart<String, Number> statsChart;
    @FXML private Label periodLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Label completedTasksLabel;
    @FXML private ImageView modeIconView;

    // filterBox už nepotřebujeme jako proměnnou, pozici zjistíme z kliknutí
    // @FXML private HBox filterBox;

    private Image iconWork;
    private Image iconCoffee;
    private final ColorAdjust whiteEffect = new ColorAdjust();

    private boolean isGraphWorkMode = true;

    @FXML
    public void initialize() {
        statsChart.setLegendVisible(false);
        statsChart.setAnimated(false);
        whiteEffect.setBrightness(1.0);

        try {
            iconWork = new Image(getClass().getResourceAsStream("/icon/work.png"));
            iconCoffee = new Image(getClass().getResourceAsStream("/icon/coffee.png"));

            updateBottomIcon();
            updateGraphUI();

        } catch (Exception e) {
            System.err.println("Chyba načítání ikon v StatisticsController.");
        }

        if (completedTasksLabel != null) {
            completedTasksLabel.setText(String.valueOf(PopupData.getInstance().getCompletedTasks()));
        }

        if (totalTimeLabel != null) {
            long totalSeconds = PopupData.getInstance().getTotalFocusSeconds();
            long days = totalSeconds / (24 * 3600);
            long hours = (totalSeconds % (24 * 3600)) / 3600;
            long minutes = (totalSeconds % 3600) / 60;
            long secs = totalSeconds % 60;
            totalTimeLabel.setText(String.format("%dd %dh %dm %ds", days, hours, minutes, secs));
        }

        loadChartData();
    }

    private void updateBottomIcon() {
        if (modeIconView == null || iconWork == null || iconCoffee == null) return;
        if (PopupData.getInstance().isWorkMode()) {
            modeIconView.setImage(iconWork);
        } else {
            modeIconView.setImage(iconCoffee);
        }
    }

    private void updateGraphUI() {
        if (periodLabel != null) {
            if (isGraphWorkMode) {
                periodLabel.setText("Práce");
            } else {
                periodLabel.setText("Doma");
            }
        }
        loadChartData();
    }

    private void loadChartData() {
        statsChart.getData().clear();

        XYChart.Series<String, Number> series1 = new XYChart.Series<>();
        series1.setName("DarkBlue");
        series1.getData().addAll(
                new XYChart.Data<>("Mon", 3.0), new XYChart.Data<>("Tue", 4.5),
                new XYChart.Data<>("Wed", 4.5), new XYChart.Data<>("Thu", 7.0),
                new XYChart.Data<>("Fri", 1.5), new XYChart.Data<>("Sat", 6.0),
                new XYChart.Data<>("Sun", 1.5));

        XYChart.Series<String, Number> series2 = new XYChart.Series<>();
        series2.setName("LightBlue");
        series2.getData().addAll(
                new XYChart.Data<>("Mon", 2.5), new XYChart.Data<>("Tue", 0.5),
                new XYChart.Data<>("Wed", 1.5), new XYChart.Data<>("Thu", 1.5),
                new XYChart.Data<>("Fri", 3.0), new XYChart.Data<>("Sat", 1.5),
                new XYChart.Data<>("Sun", 2.5));

        XYChart.Series<String, Number> series3 = new XYChart.Series<>();
        series3.setName("White");
        series3.getData().addAll(
                new XYChart.Data<>("Mon", 2.0), new XYChart.Data<>("Tue", 4.0),
                new XYChart.Data<>("Wed", 2.0), new XYChart.Data<>("Thu", 0.5),
                new XYChart.Data<>("Fri", 3.5), new XYChart.Data<>("Sat", 0.5),
                new XYChart.Data<>("Sun", 3.5));

        statsChart.getData().addAll(series1, series2, series3);
    }

    // ============================
    //        POPUP MENU LOGIKA
    // ============================

    // --- KLIKNUTÍ NA FILTR (NAHOŘE) ---
    @FXML
    void handleFilterClick(MouseEvent event) {
        Consumer<Boolean> onSelect = (selectedIsWork) -> {
            this.isGraphWorkMode = selectedIsWork;
            updateGraphUI();
        };

        Popup popup = createPopup(onSelect);

        // ZMĚNA: Používáme přímo zdroj události (ten HBox, na který jste klikla)
        Node source = (Node) event.getSource();

        // Získáme přesné souřadnice prvku na obrazovce
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());

        // bounds.getMinX() = Levý okraj textu/filtry
        // bounds.getMaxY() = Spodní okraj textu/filtru
        // Pokud se vám to zdá stále daleko, můžete zkusit odečíst pár pixelů od Y (např. -5)
        popup.show(source, bounds.getMinX(), bounds.getMaxY());
    }

    // --- KLIKNUTÍ NA IKONU REŽIMU (DOLE) ---
    @FXML
    void handleCoffeeClick(MouseEvent event) {
        Consumer<Boolean> onSelect = (selectedIsWork) -> {
            PopupData.getInstance().setWorkMode(selectedIsWork);
            updateBottomIcon();
        };

        Popup popup = createPopup(onSelect);

        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        popup.show(source, bounds.getMinX() - 22, bounds.getMinY() - 128);
    }

    // --- TVORBA POPUPU ---
    private Popup createPopup(Consumer<Boolean> onAction) {
        Popup popup = new Popup();
        popup.setAutoHide(true);

        HBox workItem = createCustomMenuItem("Práce", iconWork);
        workItem.getStyleClass().add("first-item");
        workItem.setOnMouseClicked(e -> {
            onAction.accept(true);
            popup.hide();
        });

        Region separator = new Region();
        separator.getStyleClass().add("mode-separator");

        HBox homeItem = createCustomMenuItem("Doma", iconCoffee);
        homeItem.getStyleClass().add("last-item");
        homeItem.setOnMouseClicked(e -> {
            onAction.accept(false);
            popup.hide();
        });

        VBox popupContainer = new VBox(workItem, separator, homeItem);
        popupContainer.getStyleClass().add("mode-popup-container");

        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        popup.getContent().add(popupContainer);
        return popup;
    }

    private HBox createCustomMenuItem(String text, Image iconImage) {
        ImageView icon = new ImageView(iconImage);
        icon.setFitWidth(24);
        icon.setFitHeight(24);
        icon.setEffect(whiteEffect);

        Label label = new Label(text);
        label.getStyleClass().add("mode-menu-label");

        HBox item = new HBox(icon, label);
        item.getStyleClass().add("mode-menu-item");
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    // ============================
    //        NAVIGACE
    // ============================

    @FXML
    void handleHomeClick(MouseEvent event) { navigate(event, "/fxml/MainLayout.fxml"); }
    @FXML
    void handleStatsClick(MouseEvent event) { navigate(event, "/fxml/Statistics.fxml"); }
    @FXML
    void handleSettingsClick(MouseEvent event) { navigate(event, "/fxml/Settings.fxml"); }

    private void navigate(MouseEvent event, String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) resource = getClass().getResource(fxmlPath.replace("/fxml/", "/"));
            if (resource == null) return;

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setWidth(430);
            stage.setHeight(900);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}