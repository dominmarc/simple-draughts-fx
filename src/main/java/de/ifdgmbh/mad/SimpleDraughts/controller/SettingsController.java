package de.ifdgmbh.mad.SimpleDraughts.controller;

import de.ifdgmbh.mad.SimpleDraughts.exceptions.SettingsCreateException;
import de.ifdgmbh.mad.SimpleDraughts.helper.*;
import de.ifdgmbh.mad.SimpleDraughts.interfaces.IController;
import de.ifdgmbh.mad.SimpleDraughts.main.Settings;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SettingsController implements IController {
    @FXML
    private AnchorPane mainPane;
    @FXML
    private Label topBar;
    @FXML
    private Button closeButton;
    @FXML
    private Button minButton;
    @FXML
    private ComboBox<ScreenResolution> screenResCombo;
    @FXML
    private AnchorPane colorPane;
    @FXML
    private ColorPicker colorPicker2;
    @FXML
    private Label player2Label;
    @FXML
    private ColorPicker colorPicker1;
    @FXML
    private Label player1Label;
    @FXML
    private TextField fieldSizeText;
    @FXML
    private Button applyButton;
    @FXML
    private RadioButton playerSwitchRadio;
    @FXML
    private TextField timerText;
    @FXML
    private Button loadButton;
    @FXML
    private RadioButton timerRadio;
    @FXML
    private Button exportButton;
    @FXML
    private RadioButton adjustFiguresRadio;

    private static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(SettingsController.class);

    @Override
    public void initVariable(String value) {
    }

    @Override
    public void initialize() {
        screenResCombo.getItems().addAll(Settings.RESOLUTIONS);
        screenResCombo.getSelectionModel().select(0);
        colorPicker1.setValue(Settings.STANDARD_COLOR_1);
        colorPicker2.setValue(Settings.STANDARD_COLOR_2);
    }

    /**
     * Click on minimize button
     */
    public void minButtonClick() {
        Stage tempStage = (Stage) mainPane.getScene().getWindow();
        tempStage.setIconified(true);
    }

    /**
     * Button to close the application
     */
    public void closeButtonClick() {
        Stage temp = (Stage) mainPane.getScene().getWindow();

        if (temp != null) {
            LOGGER.warn("Closed the settings menu.");
            LOGGER.info("==============================================");
            temp.close();
        } else
            LOGGER.error("Could not close settings menu! (Stage is null)");

        try {
            LOGGER.info("Trying to open the start menu...");
            FxmlOpener newFXML = new FxmlOpener(FileProvider.get().getFile(Constants.START_FILE), 0, null,
                    FileProvider.get().getFile(Constants.START_STYLE));

            // open
            if (newFXML.open()) {
                LOGGER.info("Success...");
            } else {
                LOGGER.error("Error on opening file!");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to build FxmlOpener - {}", e.getMessage());
        }
    }

    public void applyButtonClicked() {
        String res = Settings.setSettings(screenResCombo.getValue(), colorPicker1.getValue(), colorPicker2.getValue(), timerRadio.isSelected() ? timerText.getText() : "0", playerSwitchRadio.isSelected(), adjustFiguresRadio.isSelected(), fieldSizeText.getText());
        if (res != null && !res.trim().isEmpty()) {
            PopUpProvider.createInfoPopUp(res).showPopUp();
        }
    }

    public void loadButtonClicked() {
        // create dialog
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select your gamefield file!");
        chooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Settings", "*.settings"));

        // show dialog, get file to open

        Path settings = chooser.showOpenDialog(null).toPath();
        if (!Files.exists(settings)) {
            // not able to create file
            PopUpProvider.createInfoPopUp("Error on opening file!").showPopUp();
            LOGGER.error("Error on opening a file!");
            return;
        }

        final Map<String, String> settingsMap = new HashMap<>();

        try (BufferedReader buffR = Files.newBufferedReader(settings, StandardCharsets.UTF_8)) {
            String lineStr;
            while ((lineStr = buffR.readLine()) != null) {
                String[] s = lineStr.split("=");
                if (s.length == 2) {
                    final String key = s[0];
                    final String value = s[1];
                    settingsMap.put(key, value);
                }
            }
        } catch (IOException e) {
            LOGGER.warn("IOException while reading settings file! {}", e);
        }

        timerText.setText(settingsMap.getOrDefault(Constants.SETTINGS_TIMER, ""));
        colorPicker1.setValue(Color.valueOf(settingsMap.getOrDefault(Constants.SETTINGS_P1_COLOR, SettingsHelper.toHexString(Settings.STANDARD_COLOR_1))));
        colorPicker2.setValue(Color.valueOf(settingsMap.getOrDefault(Constants.SETTINGS_P2_COLOR, SettingsHelper.toHexString(Settings.STANDARD_COLOR_2))));
        final String width = settingsMap.getOrDefault(Constants.SETTINGS_WIDTH, "");
        final String height = settingsMap.getOrDefault(Constants.SETTINGS_HEIGHT, "");
        fieldSizeText.setText(String.format("%s x %s", width, height));
        adjustFiguresRadio.setSelected(Boolean.parseBoolean(settingsMap.getOrDefault(Constants.SETTINGS_ADJUST_FIGURES, "false")));
        timerRadio.setSelected(Boolean.parseBoolean(settingsMap.getOrDefault(Constants.SETTINGS_SELECTED_TIMER, "false")));
        playerSwitchRadio.setSelected(Boolean.parseBoolean(settingsMap.getOrDefault(Constants.SETTINGS_PLAYER_SWITCH, "false")));
        screenResCombo.setValue(SettingsHelper.getByRes(settingsMap.getOrDefault(Constants.SETTINGS_RES, Settings.STANDARD_RES.getResolution())));
    }

    public void exportButtonClicked() {
        String result = exportSettings();
        PopUpProvider.createInfoPopUp(result).showPopUp();
    }

    private String exportSettings() {
        LOGGER.info("User wants to export the settings...");
        final Map<String, String> settingsMap = new HashMap<>();
        settingsMap.put(Constants.SETTINGS_TIMER, timerText.getText());
        settingsMap.put(Constants.SETTINGS_P1_COLOR, SettingsHelper.toHexString(colorPicker1.getValue()));
        settingsMap.put(Constants.SETTINGS_P2_COLOR, SettingsHelper.toHexString(colorPicker2.getValue()));
        settingsMap.put(Constants.SETTINGS_ADJUST_FIGURES, String.valueOf(adjustFiguresRadio.isSelected()));
        settingsMap.put(Constants.SETTINGS_SELECTED_TIMER, String.valueOf(timerRadio.isSelected()));
        settingsMap.put(Constants.SETTINGS_PLAYER_SWITCH, String.valueOf(playerSwitchRadio.isSelected()));
        settingsMap.put(Constants.SETTINGS_RES, screenResCombo.getValue().getResolution());
        try {
            settingsMap.put(Constants.SETTINGS_WIDTH, String.valueOf(SettingsHelper.extractWidthFields(fieldSizeText.getText())));
            settingsMap.put(Constants.SETTINGS_HEIGHT, String.valueOf(SettingsHelper.extractHeightFields(fieldSizeText.getText())));
        } catch (SettingsCreateException e) {
            LOGGER.info("Skipping settings entry... ({})", e);
        }

        // create dialog
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save your file!");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Settings", "*.settings"));

        // open dialog
        Path settingsFile = fileChooser.showSaveDialog(null).toPath();

        // ensure existence
        if (!Files.exists(settingsFile)) {
            try {
                Files.createFile(settingsFile);
            } catch (IOException e) {
                LOGGER.error("Error saving file: [{}] = {}: {}", settingsFile.getFileName(), e.getClass().getName(),
                        e.getMessage());
                return "Error on saving file!";
            }
        }

        // write to created file
        try (BufferedWriter buffW = Files.newBufferedWriter(settingsFile, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            for (String key : settingsMap.keySet()) {
                buffW.write(String.format("%s=%s\n", key, settingsMap.get(key)));
            }
            LOGGER.info("Successfully saved file: {}", settingsFile.getFileName());
            return ("Successfully saved file: " + settingsFile.getFileName());
        } catch (IOException e) {
            // Buffered writer problem
            LOGGER.error("Error on writing to file: [{}] = {}: {}", settingsFile, e.getClass().getName(), e.getMessage());
            return ("Error on writing to your specified file!\nYou might try a different location!");
        }
    }
}
