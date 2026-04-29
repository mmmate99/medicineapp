package org.example.gyogyszer.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.example.gyogyszer.model.*;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;
import java.time.LocalDateTime;

/**
 * Gson-alapú JSON repository - kezeli az összes adattárolást
 */
public class JsonRepository {

    private final Gson gson;
    private final Path dataDir;
    private final Path drugsFile;
    private final Path historyFile;

    public JsonRepository() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();

        // Adatkönyvtár létrehozása a projekt gyökerében
        this.dataDir = Paths.get(System.getProperty("user.dir"), "data");
        this.drugsFile = dataDir.resolve("drugs.json");
        this.historyFile = dataDir.resolve("history.json");

        initDataDirectory();
    }

    private void initDataDirectory() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
            // Alapértelmezett gyógyszerek betöltése ha még nem létezik
            if (!Files.exists(drugsFile)) {
                createDefaultDrugs();
            }
            if (!Files.exists(historyFile)) {
                saveHistory(new ArrayList<>());
            }
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült létrehozni az adatkönyvtárat", e);
        }
    }

    private void createDefaultDrugs() throws IOException {
        List<Drug> defaultDrugs = Arrays.asList(
                new Drug("Paracetamol", "Paracetamol", 10.0, 15.0, 12.5, 4),
                new Drug("Ibuprofen", "Ibuprofén", 5.0, 10.0, 7.5, 3),
                new Drug("Amoxicillin", "Amoxicillin", 20.0, 40.0, 30.0, 3),
                new Drug("Metformin", "Metformin", 500.0, 1000.0, 750.0, 3)
        );
        saveDrugs(defaultDrugs);
    }

    // ── Gyógyszerek kezelése ──────────────────────────────────────────────

    public List<Drug> loadDrugs() {
        try {
            if (!Files.exists(drugsFile)) {
                return new ArrayList<>();
            }
            String json = Files.readString(drugsFile);
            Type type = new TypeToken<List<Drug>>(){}.getType();
            List<Drug> drugs = gson.fromJson(json, type);
            return drugs != null ? drugs : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a gyógyszereket", e);
        }
    }

    public void saveDrugs(List<Drug> drugs) {
        try {
            String json = gson.toJson(drugs);
            Files.writeString(drugsFile, json);
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült menteni a gyógyszereket", e);
        }
    }

    public void addDrug(Drug drug) {
        List<Drug> drugs = loadDrugs();
        drugs.add(drug);
        saveDrugs(drugs);
    }

    public void updateDrug(Drug drug) {
        List<Drug> drugs = loadDrugs();
        for (int i = 0; i < drugs.size(); i++) {
            if (drugs.get(i).getId().equals(drug.getId())) {
                drugs.set(i, drug);
                break;
            }
        }
        saveDrugs(drugs);
    }

    public void deleteDrug(String drugId) {
        List<Drug> drugs = loadDrugs();
        drugs.removeIf(d -> d.getId().equals(drugId));
        saveDrugs(drugs);
    }

    // ── History kezelése ─────────────────────────────────────────────────

    public List<DoseResult> loadHistory() {
        try {
            if (!Files.exists(historyFile)) {
                return new ArrayList<>();
            }
            String json = Files.readString(historyFile);
            Type type = new TypeToken<List<DoseResult>>(){}.getType();
            List<DoseResult> history = gson.fromJson(json, type);
            return history != null ? history : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült betölteni a history-t", e);
        }
    }

    public void saveHistory(List<DoseResult> history) {
        try {
            String json = gson.toJson(history);
            Files.writeString(historyFile, json);
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült menteni a history-t", e);
        }
    }

    public void addToHistory(DoseResult result) {
        List<DoseResult> history = loadHistory();
        history.add(0, result); // Legújabb legfelül
        // Csak az utolsó 100 eredményt tartjuk meg
        if (history.size() > 100) {
            history = history.subList(0, 100);
        }
        saveHistory(history);
    }

    public void clearHistory() {
        saveHistory(new ArrayList<>());
    }

    // ── JSON adapter LocalDateTime-hoz ───────────────────────────────────

    private static class LocalDateTimeAdapter implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            return LocalDateTime.parse(json.getAsString());
        }
    }
}