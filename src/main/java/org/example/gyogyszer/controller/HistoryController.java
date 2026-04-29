// src/main/java/org/example/gyogyszer/controller/HistoryController.java
package org.example.gyogyszer.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import org.example.gyogyszer.model.DoseResult;
import org.example.gyogyszer.repository.JsonRepository;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

public class HistoryController {

    @FXML private TableView<DoseResult> historyTable;
    @FXML private TableColumn<DoseResult, String> timestampColumn;
    @FXML private TableColumn<DoseResult, String> drugColumn;
    @FXML private TableColumn<DoseResult, Double> doseColumn;
    @FXML private TableColumn<DoseResult, String> statusColumn;
    @FXML private TableColumn<DoseResult, String> patientColumn;

    @FXML private TextArea detailsArea;
    @FXML private Button deleteButton;
    @FXML private Button exportButton;

    private JsonRepository repository;
    private List<DoseResult> history;

    @FXML
    public void initialize() {
        System.out.println("HistoryController inicializálódott!"); // Debug

        repository = new JsonRepository();
        setupTable();
        loadHistory();
        setupSelectionListener();
    }

    private void setupTable() {
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        drugColumn.setCellValueFactory(new PropertyValueFactory<>("drugName"));
        doseColumn.setCellValueFactory(new PropertyValueFactory<>("singleDoseMg"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        patientColumn.setCellValueFactory(new PropertyValueFactory<>("patientName"));
    }

    private void loadHistory() {
        history = repository.loadHistory();
        historyTable.setItems(FXCollections.observableArrayList(history));
        System.out.println("Betöltve " + history.size() + " rekord"); // Debug
    }

    private void setupSelectionListener() {
        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                displayDetails(selected);
                if (deleteButton != null) deleteButton.setDisable(false);
                if (exportButton != null) exportButton.setDisable(false);
            } else {
                if (deleteButton != null) deleteButton.setDisable(true);
                if (exportButton != null) exportButton.setDisable(true);
            }
        });
    }

    private void displayDetails(DoseResult result) {
        StringBuilder details = new StringBuilder();
        details.append("═══════════════════════════════════════\n");
        details.append("         SZÁMÍTÁS RÉSZLETEI\n");
        details.append("═══════════════════════════════════════\n\n");

        details.append("📅 Időpont: ").append(result.getTimestamp()).append("\n");
        details.append("👤 Beteg: ").append(result.getPatientName()).append("\n");
        details.append("🎂 Életkor: ").append(result.getPatientAge()).append(" év\n");
        details.append("⚖️ Testtömeg: ").append(String.format("%.1f", result.getPatientWeightKg())).append(" kg\n");
        details.append("👥 Korcsoport: ").append(result.getAgeGroup().getLabel()).append("\n\n");

        details.append("💊 Gyógyszer: ").append(result.getDrugName()).append("\n");
        details.append("📊 Dózis: ").append(String.format("%.1f", result.getDoseMgPerKg())).append(" mg/kg\n");
        details.append("🔄 Napi gyakoriság: ").append(result.getDailyFrequency()).append(" alkalom\n\n");

        details.append("💉 EGYSZERI ADAG: ").append(String.format("%.1f", result.getSingleDoseMg())).append(" mg\n");
        details.append("📆 NAPI ÖSSZADAG: ").append(String.format("%.1f", result.getDailyDoseMg())).append(" mg\n\n");

        details.append("⚠️ STÁTUSZ: ").append(result.getStatus().getDescription()).append("\n");
        if (result.getWarningMessage() != null && !result.getWarningMessage().isEmpty()) {
            details.append("\n📝 FIGYELMEZTETÉS:\n").append(result.getWarningMessage());
        }

        detailsArea.setText(details.toString());
    }

    @FXML
    private void handleRefresh() {
        loadHistory();
        showAlert("History frissítve!", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleExportCSV() {
        if (history.isEmpty()) {
            showAlert("Nincs mit exportálni!", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportálás CSV fájlba");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV fájlok", "*.csv")
        );
        fileChooser.setInitialFileName("dose_history_" + java.time.LocalDate.now().toString() + ".csv");

        File file = fileChooser.showSaveDialog(historyTable.getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println("Időpont;Beteg neve;Életkor;Testsúly;Korcsoport;Gyógyszer;Adag mg/kg;Napi gyakoriság;Egyszeri adag (mg);Napi összadag (mg);Státusz;Figyelmeztetés");

                for (DoseResult r : history) {
                    writer.printf("%s;%s;%d;%.1f;%s;%s;%.1f;%d;%.1f;%.1f;%s;%s%n",
                            r.getTimestamp(),
                            r.getPatientName(),
                            r.getPatientAge(),
                            r.getPatientWeightKg(),
                            r.getAgeGroup().getLabel(),
                            r.getDrugName(),
                            r.getDoseMgPerKg(),
                            r.getDailyFrequency(),
                            r.getSingleDoseMg(),
                            r.getDailyDoseMg(),
                            r.getStatus().getDescription(),
                            r.getWarningMessage() != null ? r.getWarningMessage().replace(";", ",") : ""
                    );
                }

                showAlert("Exportálás sikeres: " + file.getName(), Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                showAlert("Hiba az exportálás során: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleDeleteSelected() {
        DoseResult selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Megerősítés");
        confirm.setHeaderText("Törlés a history-ból");
        confirm.setContentText("Biztosan törölni szeretnéd ezt a rekordot?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            history.remove(selected);
            repository.saveHistory(history);
            loadHistory();
            detailsArea.clear();
            showAlert("Rekord sikeresen törölve!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleClearAll() {
        if (history.isEmpty()) {
            showAlert("A history már üres!", Alert.AlertType.INFORMATION);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Megerősítés");
        confirm.setHeaderText("Teljes history törlése");
        confirm.setContentText("Biztosan törölni szeretnéd az ÖSSZES rekordot? Ez a művelet nem visszavonható!");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            repository.clearHistory();
            loadHistory();
            detailsArea.clear();
            showAlert("A history sikeresen törölve!", Alert.AlertType.INFORMATION);
        }
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Hiba" : "Információ");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}