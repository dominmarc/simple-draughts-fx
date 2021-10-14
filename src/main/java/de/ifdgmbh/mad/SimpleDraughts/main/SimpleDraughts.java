/* 
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.main;

import java.net.URISyntaxException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.ifdgmbh.mad.SimpleDraughts.helper.BasicGameFunctionsHelper;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main class for simple draughts game.
 * 
 * @author MAD
 *
 */
public class SimpleDraughts extends Application {

	static final Logger LOGGER = LoggerFactory.getLogger(SimpleDraughts.class);

	/**
	 * Loads the in .fxml file defined scene and applies it to the stage that is
	 * about to open
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		FxmlOpener newFXML = new FxmlOpener(FileProvider.getGameFileURL(), 0, null,
				FileProvider.getGameStyleFileURL().toString());

		// open
		if (!newFXML.open()) {
			LOGGER.error("Error on opening file!");
		} else {
			LOGGER.info("Success...");
		}
	}

	/**
	 * Application start point
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		for (int i = 1; i < 5; i++)
			LOGGER.info(BasicGameFunctionsHelper.getPrintBar());

		try {
			FileProvider.loadFiles();
			ImageProvider.loadFiles();
		} catch (FileLoadingException | URISyntaxException e) {
			LOGGER.error("", e);
			return;
		}
		launch(args);
	}

}
