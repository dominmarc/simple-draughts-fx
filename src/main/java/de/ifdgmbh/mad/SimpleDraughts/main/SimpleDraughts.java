/* 
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.main;

import java.net.URISyntaxException;
import java.util.Objects;

import de.ifdgmbh.mad.SimpleDraughts.helper.BasicGameFunctionsHelper;
import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import javafx.application.Application;
import javafx.stage.Stage;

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
			FxmlOpener newFXML = new FxmlOpener(FileProvider.getStartFileURL(), 0, null,
					Objects.requireNonNull(FileProvider.getStartStyleURL()).toString());

			// open
			if (!newFXML.open())
				LOGGER.error("Error on opening file!");
			else
				LOGGER.info("Success...");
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
			LOGGER.info(BasicGameFunctionsHelper.getPrintBar());

		try {
			FileProvider.loadFiles();
			ImageProvider.loadFiles();
		} catch (FileLoadingException | URISyntaxException e) {
			LOGGER.error("{}", e.getMessage());
			return;
		}
		launch(args);
	}

}
