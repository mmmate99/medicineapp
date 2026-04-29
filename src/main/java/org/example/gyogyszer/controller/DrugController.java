package org.example.gyogyszer.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.gyogyszer.model.Drug;
import org.example.gyogyszer.repository.JsonRepository;

public class DrugController {

    @FXML private TableView<Drug> drugTable;
    @FXML private TableColumn<Drug, String> nameColumn;
    @FXML private TableColumn<Drug, String> ingredientColumn;
    @FXML private TableColumn<Drug, Double> minDoseColumn;
    @FXML private TableColumn<Drug, Double> maxDoseColumn;
    @FXML private TableColumn<Drug, Double> defaultDoseColumn;
    @FXML private TableColumn<Drug, Integer> maxFreqColumn;

    @FXML private TextField nameField;
    @FXML private TextField ingredientField;
    @FXML private Spinner<Double> minDoseSpinner;
    @FXML private Spinner<Double> maxDoseSpinner;
    @FXML private Spinner<Double> defaultDoseSpinner;
    @FXML private Spinner<Integer> maxFreqSpinner;
    @FXML private TextArea notesArea;

    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private JsonRepository repository;
    private Drug selectedDrug;

    @FXML
    public void initialize() {
        repository = new JsonRepository();
        setupTable();
        setupSpinners();
        loadDrugs();
        setupSelectionListener();
    }

    private void setupTable() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        ingredientColumn.setCellValueFactory(new PropertyValueFactory<>("activeIngredient"));
        minDoseColumn.setCellValueFactory(new PropertyValueFactory<>("minDoseMgPerKg"));
        maxDoseColumn.setCellValueFactory(new PropertyValueFactory<>("maxDoseMgPerKg"));
        defaultDoseColumn.setCellValueFactory(new PropertyValueFactory<>("defaultDoseMgPerKg"));
        maxFreqColumn.setCellValueFactory(new PropertyValueFactory<>("maxDailyFrequency"));
    }

    private void setupSpinners() {
        minDoseSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.1, 10000, 5, 1));
        maxDoseSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.1, 10000, 10, 1));
        defaultDoseSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0.1, 10000, 7.5, 1));
        maxFreqSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 3, 1));
    }

    private void loadDrugs() {
        drugTable.setItems(FXCollections.observableArrayList(repository.loadDrugs()));
    }

    private void setupSelectionListener() {
        drugTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                selectedDrug = selected;
                populateForm(selected);
                saveButton.setText("Frissítés");
                deleteButton.setDisable(false);
            }
        });
    }

    private void populateForm(Drug drug) {
        nameField.setText(drug.getName());
        ingredientField.setText(drug.getActiveIngredient());
        minDoseSpinner.getValueFactory().setValue(drug.getMinDoseMgPerKg());
        maxDoseSpinner.getValueFactory().setValue(drug.getMaxDoseMgPerKg());
        defaultDoseSpinner.getValueFactory().setValue(drug.getDefaultDoseMgPerKg());
        maxFreqSpinner.getValueFactory().setValue(drug.getMaxDailyFrequency());
        notesArea.setText(drug.getNotes());
    }

    @FXML
    private void handleSave() {
        try {
            if (!validateInput()) {
                return;
            }

            if (selectedDrug == null) {
                // Új gyógyszer
                Drug newDrug = new Drug(
                        nameField.getText().trim(),
                        ingredientField.getText().trim(),
                        minDoseSpinner.getValue(),
                        maxDoseSpinner.getValue(),
                        defaultDoseSpinner.getValue(),
                        maxFreqSpinner.getValue()
                );
                newDrug.setNotes(notesArea.getText());
                repository.addDrug(newDrug);
                showAlert("Gyógyszer sikeresen hozzáadva!", Alert.AlertType.INFORMATION);
            } else {
                // Meglévő frissítése
                selectedDrug.setName(nameField.getText().trim());
                selectedDrug.setActiveIngredient(ingredientField.getText().trim());
                selectedDrug.setMinDoseMgPerKg(minDoseSpinner.getValue());
                selectedDrug.setMaxDoseMgPerKg(maxDoseSpinner.getValue());
                selectedDrug.setDefaultDoseMgPerKg(defaultDoseSpinner.getValue());
                selectedDrug.setMaxDailyFrequency(maxFreqSpinner.getValue());
                selectedDrug.setNotes(notesArea.getText());
                repository.updateDrug(selectedDrug);
                showAlert("Gyógyszer sikeresen frissítve!", Alert.AlertType.INFORMATION);
            }

            clearForm();
            loadDrugs();

        } catch (Exception e) {
            showAlert("Hiba a mentés során: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedDrug == null) {
            showAlert("Nincs kijelölve gyógyszer!", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Megerősítés");
        confirm.setHeaderText("Gyógyszer törlése");
        confirm.setContentText("Biztosan törölni szeretnéd a(z) " + selectedDrug.getName() + " gyógyszert?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            repository.deleteDrug(selectedDrug.getId());
            clearForm();
            loadDrugs();
            showAlert("Gyógyszer sikeresen törölve!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private void clearForm() {
        selectedDrug = null;
        nameField.clear();
        ingredientField.clear();
        minDoseSpinner.getValueFactory().setValue(5.0);
        maxDoseSpinner.getValueFactory().setValue(10.0);
        defaultDoseSpinner.getValueFactory().setValue(7.5);
        maxFreqSpinner.getValueFactory().setValue(3);
        notesArea.clear();
        saveButton.setText("Hozzáadás");
        deleteButton.setDisable(true);
        drugTable.getSelectionModel().clearSelection();
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            showAlert("A gyógyszer neve kötelező!", Alert.AlertType.WARNING);
            return false;
        }

        double min = minDoseSpinner.getValue();
        double max = maxDoseSpinner.getValue();
        double def = defaultDoseSpinner.getValue();

        if (min >= max) {
            showAlert("A minimális dózisnak kisebbnek kell lennie a maximálisnál!", Alert.AlertType.WARNING);
            return false;
        }

        if (def < min || def > max) {
            showAlert("Az alapértelmezett dózisnak a min és max értékek között kell lennie!", Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Hiba" : "Információ");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}