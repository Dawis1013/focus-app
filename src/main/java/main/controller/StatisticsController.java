package main.controller;

import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import logic.FocusMode;
import logic.RegisteredUser;
import logic.Task;
import logic.datahandling.AccountSession;

import java.util.Optional;

public class StatisticsController {
    @FXML private StackedBarChart<String, Number> statsChart;
    @FXML private Label periodLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Label completedTasksLabel;
    @FXML private ImageView modeIconView;
    @FXML private HBox filterBox;

    private Popup popupFocusModes;

    private final ColorAdjust whiteEffect = new ColorAdjust();


    @FXML
    public void initialize() {
        statsChart.setLegendVisible(false);
        statsChart.setAnimated(false);

        whiteEffect.setBrightness(1.0);

        AccountSession.getCurrentUser(RegisteredUser.class).ifPresentOrElse(
            user -> {
            if (user.getCurrentFocusMode() != null) {
                showModeStats(user.getCurrentFocusMode());
            } else {
                showAllStats();
            }
        }, this::showAllStats);

        loadChartData();
    }

    @FXML
    private void handleFilterClick(MouseEvent event) {
        Optional<RegisteredUser> userOptional = AccountSession.getCurrentUser(RegisteredUser.class);
        if (userOptional.isEmpty()) {
            System.out.println("[StatisticsController] Err: User not registered.");
            return;
        }
        RegisteredUser user = userOptional.get();

        if (popupFocusModes != null && popupFocusModes.isShowing()) {
            popupFocusModes.hide();
            popupFocusModes = null;
            return;
        }

        popupFocusModes = new Popup();
        popupFocusModes.setAutoHide(true);
        popupFocusModes.setOnHiding(e -> popupFocusModes = null);

        VBox popupContainer = new VBox();
        popupContainer.getStyleClass().add("mode-popup-container");

        try {
            popupContainer.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        HBox allItem = createCustomMenuItem("Vše");
        allItem.getStyleClass().add("first-item");
        if ("Vše".equals(periodLabel.getText())) {
            allItem.getStyleClass().add("mode-menu-item-active");
        }

        allItem.setOnMouseClicked(e -> {
            showAllStats();
            popupFocusModes.hide();
        });
        popupContainer.getChildren().add(allItem);

        int index = 0;
        int size = user.getFocusModes().size();

        for (FocusMode mode : user.getFocusModes()) {
            HBox item = createCustomMenuItem(mode.getName());

            if (index == size - 1) item.getStyleClass().add("last-item");

            if (mode.getName().equals(periodLabel.getText())) {
                item.getStyleClass().add("mode-menu-item-active");
            }

            item.setOnMouseClicked(e -> {
                showModeStats(mode);
                popupFocusModes.hide();
            });
            popupContainer.getChildren().add(item);
            index++;
        }

        popupFocusModes.getContent().add(popupContainer);

        // Calculate position relative to the filterBox
        Node source = (Node) event.getSource();
        Bounds bounds = source.localToScreen(source.getBoundsInLocal());
        double yOffset = 10 + (popupContainer.getChildren().size() * 45);
        popupFocusModes.show(source, bounds.getMinX(), bounds.getMinY() - yOffset);
    }

    private void showAllStats() {
        Optional<RegisteredUser> userOpt = AccountSession.getCurrentUser(RegisteredUser.class);
        if (userOpt.isEmpty()) return;
        RegisteredUser user = userOpt.get();

        int totalSeconds = 0;
        int totalCompleted = 0;

        for (FocusMode mode : user.getFocusModes()) {
            totalSeconds += mode.getTimeSpent();
            totalCompleted += (int) mode.getTasks().stream().filter(Task::isCompleted).count();
        }

        updateStatsUI("Vše", totalSeconds, totalCompleted);
        loadChartData("Vše");
    }

    private void showModeStats(FocusMode mode) {
        int seconds = mode.getTimeSpent();
        int completed = (int) mode.getTasks().stream().filter(Task::isCompleted).count();
        updateStatsUI(mode.getName(), seconds, completed);
        loadChartData(mode.getName());
    }

    private void updateStatsUI(String title, long totalSeconds, int completedTasks) {
        if (periodLabel != null) periodLabel.setText(title);
        if (completedTasksLabel != null) completedTasksLabel.setText(String.valueOf(completedTasks));
        if (totalTimeLabel != null) totalTimeLabel.setText(formatTime(totalSeconds));
    }

    private HBox createCustomMenuItem(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("mode-menu-label");

        HBox item = new HBox(label);
        item.getStyleClass().add("mode-menu-item");
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    private String formatTime(long totalSeconds) {
        long days = totalSeconds / (24 * 3600);
        long hours = (totalSeconds % (24 * 3600)) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long secs = totalSeconds % 60;
        return String.format("%dd %dh %dm %ds", days, hours, minutes, secs);
    }

    private void loadChartData() {
        loadChartData(periodLabel != null ? periodLabel.getText() : "Vše");
    }

    private void loadChartData(String profileName) {
        if (statsChart == null) return;
        statsChart.getData().clear();

        XYChart.Series<String, Number> series1 = new XYChart.Series<>();
        series1.setName("FocusTime");

        //fallback dáta pre rôzne profily
        if ("Vše".equals(profileName)) {
            // Dáta pre Vše: celkový prehľad
            series1.getData().addAll(
                    new XYChart.Data<>("Mon", 3.0), new XYChart.Data<>("Tue", 4.5),
                    new XYChart.Data<>("Wed", 4.5), new XYChart.Data<>("Thu", 7.0),
                    new XYChart.Data<>("Fri", 1.5), new XYChart.Data<>("Sat", 6.0),
                    new XYChart.Data<>("Sun", 1.5));
        } else if ("Domov".equals(profileName)) {
            // Dáta Domov: vyššie hodnoty cez víkend
            series1.getData().addAll(
                    new XYChart.Data<>("Mon", 1.5), new XYChart.Data<>("Tue", 2.0),
                    new XYChart.Data<>("Wed", 1.0), new XYChart.Data<>("Thu", 2.5),
                    new XYChart.Data<>("Fri", 3.5), new XYChart.Data<>("Sat", 8.0),
                    new XYChart.Data<>("Sun", 7.5));
        } else {
            // Dáta pre ostatné profily: stredné hodnoty s variáciou
            series1.getData().addAll(
                    new XYChart.Data<>("Mon", 5.0), new XYChart.Data<>("Tue", 3.5),
                    new XYChart.Data<>("Wed", 6.0), new XYChart.Data<>("Thu", 4.0),
                    new XYChart.Data<>("Fri", 5.5), new XYChart.Data<>("Sat", 2.0),
                    new XYChart.Data<>("Sun", 3.0));
        }

        statsChart.getData().add(series1);
    }
}