package main.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

public class StatisticsController {
    
    @FXML
    private BarChart<String, Number> statsChart;
    
    @FXML
    public void initialize() {
        loadChartData();
    }
    
    @FXML
    private void handlePrevious() {
        System.out.println("Previous week");
        // TODO: Load previous week data
    }
    
    @FXML
    private void handleNext() {
        System.out.println("Next week");
        // TODO: Load next week data
    }
    
    @FXML
    private void handleSettings() {
        System.out.println("Settings from stats");
    }
    
    private void loadChartData() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Focus Time");
        
        // Sample data for the week
        series.getData().add(new XYChart.Data<>("Po", 4.5));
        series.getData().add(new XYChart.Data<>("Út", 6.2));
        series.getData().add(new XYChart.Data<>("St", 3.8));
        series.getData().add(new XYChart.Data<>("Čt", 7.5));
        series.getData().add(new XYChart.Data<>("Pá", 5.1));
        series.getData().add(new XYChart.Data<>("So", 2.3));
        series.getData().add(new XYChart.Data<>("Ne", 4.0));
        
        statsChart.getData().add(series);
    }
}
