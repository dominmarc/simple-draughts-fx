/*
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.main;

import de.ifdgmbh.mad.SimpleDraughts.exceptions.FileLoadingException;
import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import de.ifdgmbh.mad.SimpleDraughts.helper.FileProvider;
import de.ifdgmbh.mad.SimpleDraughts.helper.FxmlOpener;
import de.ifdgmbh.mad.SimpleDraughts.helper.ImageProvider;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;

import static de.ifdgmbh.mad.SimpleDraughts.helper.Constants.*;

/**
 * Main class for simple draughts game.
 *
 * @author MAD
 */
public class SimpleDraughts extends Application {

    static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(SimpleDraughts.class);

    /**
     * Loads the in .fxml file defined scene and applies it to the stage that is
     * about to open
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            FxmlOpener newFXML = new FxmlOpener(FileProvider.get().getFile("gameFile"), 0, null,
                    FileProvider.get().getFile("gameStyle"));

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

    /**
     * Application start point
     *
     * @param args commando arguments
     */
    public static void main(String[] args) {
        try {
            DraughtsLogger.load();
        } catch (FileLoadingException e) {
            return;
        }

        for (int i = 1; i < 5; i++)
            LOGGER.info(DraughtsLogger.bar());

        try {
            addFile(GAME_FILE, "/de/ifdgmbh/mad/SimpleDraughts/main/Draughts.fxml");
            addFile(GAME_STYLE, "/de/ifdgmbh/mad/SimpleDraughts/main/StyleFile.css");
            addFile(START_FILE, "/de/ifdgmbh/mad/SimpleDraughts/main/StartingForm.fxml");
            addFile(START_STYLE, "/de/ifdgmbh/mad/SimpleDraughts/main/StartStyle.css");
            addFile(SETTINGS_FILE, "/de/ifdgmbh/mad/SimpleDraughts/main/Settings.fxml");
            addFile(SETTINGS_STYLE, "/de/ifdgmbh/mad/SimpleDraughts/main/SettingsStyle.css");

            addImage(PLAYER1_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/player1.png");
            addImage(PLAYER2_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/player2.png");
            addImage(OPEN_BUTTON_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/download.png");
            addImage(SAVE_BUTTON_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/upload.png");
            addImage(TIMER_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/timer.png");
            addImage(SWITCH_PLAYER_IMG, "/de/ifdgmbh/mad/SimpleDraughts/images/switch.png");

            FileProvider.get().loadFiles();
            ImageProvider.get().loadImages();
        } catch (Exception e) {
            LOGGER.error("{}", e.getMessage());
            return;
        }
        launch(args);
    }

    private static void addFile(final String name, final String path) throws FileNotFoundException, URISyntaxException, InvalidKeyException {
        FileProvider.get().addFile(name, path);
    }

    private static void addImage(final String name, final String path) throws FileNotFoundException, URISyntaxException, InvalidKeyException {
        ImageProvider.get().addFile(name, path);
    }

}
