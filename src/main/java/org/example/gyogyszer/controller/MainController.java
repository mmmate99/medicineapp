package org.example.gyogyszer.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.gyogyszer.model.*;
import org.example.gyogyszer.repository.JsonRepository;
import org.example.gyogyszer.service.DoseCalculatorService;

import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML private TextField patientNameField;
    @FXML private Spinner<Integer> ageSpinner;
    @FXML private Spinner<Double> weightSpinner;
    @FXML private ComboBox<Drug> drugComboBox;
    @FXML private Spinner<Double> customDoseSpinner;
    @FXML private Spinner<Integer> frequencySpinner;

    @FXML private Label resultLabel;
    @FXML private Label dailyDoseLabel;
    @FXML private Label statusLabel;
    @FXML private TextArea warningArea;

    private JsonRepository repository;
    private DoseCalculatorService calculator;
    private List<Drug> drugs;

    @FXML
    public void initialize() {
        repository = new JsonRepository();
        calculator = new DoseCalculatorService();

        setupSpinners();
        loadDrugs();
        setupDrugComboBox();
    }

    private void setupSpinners() {
        ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 150, 30));
        weightSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(1, 300, 70, 0.5));
        customDoseSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 1000, 0, 1));
        frequencySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 3));
    }

    private void loadDrugs() {
        drugs = repository.loadDrugs();
        drugComboBox.setItems(FXCollections.observableArrayList(drugs));
    }

    private void setupDrugComboBox() {
        drugComboBox.setCellFactory(lv -> new ListCell<Drug>() {
            @Override
            protected void updateItem(Drug drug, boolean empty) {
                super.updateItem(drug, empty);
                setText(empty || drug == null ? "" : drug.toString());
            }
        });

        drugComboBox.valueProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                // Automatikusan beállítjuk az alapértelmezett dózist
                customDoseSpinner.getValueFactory().setValue(selected.getDefaultDoseMgPerKg());
                // Beállítjuk a max gyakoriságot
                frequencySpinner.setValueFactory(
                        new SpinnerValueFactory.IntegerSpinnerValueFactory(1, selected.getMaxDailyFrequency(), 2)
                );
            }
        });
    }

    @FXML
    private void handleCalculate() {
        try {
            // Bemeneti adatok összegyűjtése
            Patient patient = new Patient(
                    patientNameField.getText().trim(),
                    ageSpinner.getValue(),
                    weightSpinner.getValue()
            );

            Drug selectedDrug = drugComboBox.getValue();
            if (selectedDrug == null) {
                showAlert("Válasszon gyógyszert!", Alert.AlertType.WARNING);
                return;
            }

            double customDose = customDoseSpinner.getValue();
            int frequency = frequencySpinner.getValue();

            // Számítás
            DoseResult result = calculator.calculate(patient, selectedDrug, customDose, frequency);

            // Eredmény megjelenítése
            displayResult(result);

            // Mentés history-ba
            repository.addToHistory(result);

        } catch (IllegalArgumentException e) {
            showAlert(e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Hiba történt a számítás során: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void displayResult(DoseResult result) {
        resultLabel.setText(String.format("%.1f %s", result.getSingleDoseMg(), "mg"));
        dailyDoseLabel.setText(String.format("%.1f mg/nap", result.getDailyDoseMg()));

        statusLabel.setText(result.getStatus().getDescription());
        statusLabel.getStyleClass().setAll("status-label", result.getStatus().getCssClass());

        warningArea.setText(result.getWarningMessage());

        // Stílus frissítése
        warningArea.getStyleClass().clear();
        if (result.getStatus() == DoseStatus.DANGEROUS) {
            warningArea.getStyleClass().add("warning-dangerous");
        } else if (result.getStatus() == DoseStatus.HIGH) {
            warningArea.getStyleClass().add("warning-high");
        } else if (result.getStatus() == DoseStatus.LOW) {
            warningArea.getStyleClass().add("warning-low");
        }
    }

    @FXML
    private void openDrugManager() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DrugListView.fxml"));
            VBox root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Gyógyszerek kezelése");
            stage.setScene(new Scene(root, 700, 500));
            stage.showAndWait();
            loadDrugs(); // Frissítjük a listát
        } catch (IOException e) {
            showAlert("Nem sikerült megnyitni a gyógyszerkezelőt: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void openHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/HistoryView.fxml"));
            VBox root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Számítási előzmények");
            stage.setScene(new Scene(root, 800, 600));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Nem sikerült megnyitni a history-t: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Hiba" : "Figyelmeztetés");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleExit() {
        // Megerősítés kilépés előtt
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Kilépés");
        confirm.setHeaderText("Biztosan ki szeretnél lépni?");
        confirm.setContentText("A nem mentett adatok elvesznek!");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) patientNameField.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    private void showHelp() {
        Alert help = new Alert(Alert.AlertType.INFORMATION);
        help.setTitle("Használati útmutató");
        help.setHeaderText("💊 Gyógyszer Dóziskalkulátor - Használat");
        help.setContentText("""
        1. Add meg a beteg adatait (név, életkor, testtömeg)
        2. Válaszd ki a gyógyszert a legördülő listából
        3. Állítsd be a dózist (0=alapértelmezett) és a napi gyakoriságot
        4. Kattints a 'Dózis számítása' gombra
        5. Az eredmény azonnal megjelenik a státusszal és figyelmeztetésekkel
        
        💡 Tippek:
        - A gyógyszereket a 'Menü → Gyógyszerek kezelése' menüpontban szerkesztheted
        - A számítási előzményeket a 'Menü → Előzmények' menüpontban tekintheted meg
        - CSV exportálásra is van lehetőség a history ablakban
        """);
        help.showAndWait();
    }

    @FXML
    private void showAbout() {
        Alert about = new Alert(Alert.AlertType.INFORMATION);
        about.setTitle("Névjegy");
        about.setHeaderText("💊 Gyógyszer Dóziskalkulátor");
        about.setContentText("""
        Verzió: 1.0
        Készült: 2026
        
        Alkalmazás gyógyszerdózisok biztonságos kiszámításához.
        
        Funkciók:
        • Életkori csoportok automatikus kezelése
        • Dózis validáció és figyelmeztetések
        • Gyógyszer adatbázis kezelése
        • Számítási előzmények mentése
        • CSV exportálás
        
        © 2026 - Oktatási projekt
        """);
        about.showAndWait();
    }
}