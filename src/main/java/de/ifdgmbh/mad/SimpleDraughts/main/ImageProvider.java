/* 
 * Copyright (c) 2021 iFD  Chemnitz http://www.ifd-.com
 */
package de.ifdgmbh.mad.SimpleDraughts.main;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import javafx.scene.image.Image;

/**
 * Class for loading all the necessary images.</br>
 * Please make use of the class' getters to use the images.
 * 
 * @author MAD
 */
public class ImageProvider {
	/** player 1 image */
	private static Path player1;
	/** player 2 image */
	private static Path player2;
	/** save file (download) image */
	private static Path saveButtonIMG;
	/** open file (upload) image */
	private static Path openButtonIMG;
	/** timer button image */
	private static Path timer;
	/** switch player button image */
	private static Path switchPlayerIMG;

	/** represents the status of the image provider */
	private static boolean loaded;

	static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(ImageProvider.class);

	/**
	 * Constructor</br>
	 * Loads all the necessary files.
	 */
	private ImageProvider() {
	}

	/**
	 * Indicates weather all files are loaded or not.
	 * 
	 * @return true, if files are loaded and false, if not
	 */
	public static boolean isLoaded() {
		return loaded;
	}

	/**
	 * Tries to load all the given files.</br>
	 * (Checks for their existence.)
	 */
	public static void loadFiles() throws FileLoadingException, URISyntaxException {
		LOGGER.info("Loading game image files...");

		// reference all files here:
		player1 = Paths
				.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player1.png").toURI());
		player2 = Paths
				.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player2.png").toURI());
		saveButtonIMG = Paths
				.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/download.png").toURI());
		openButtonIMG = Paths
				.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/upload.png").toURI());
		timer = Paths.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/timer.png").toURI());
		switchPlayerIMG = Paths
				.get(ImageProvider.class.getResource("/de/ifdgmbh/mad/SimpleDraughts/images/switch.png").toURI());

		// add all files here:
		ArrayList<Path> files = new ArrayList<>();
		files.add(player1);
		files.add(player2);
		files.add(saveButtonIMG);
		files.add(openButtonIMG);
		files.add(timer);
		files.add(switchPlayerIMG);

		for (Path p : files)
			if (!load(p)) {
				loaded = false;
				throw new FileLoadingException(p.getFileName().toString());
			}

		LOGGER.info("Successfully loaded game image files!");
		loaded = true;
	}

	/**
	 * Method to load the files</br>
	 * 
	 * @return
	 */
	private static boolean load(Path path) {
		return Files.exists(path);
	}

	public static Image getPlayer1IMG() {
		try {
			return new Image(player1.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}

	public static Image getPlayer2IMG() {
		try {
			return new Image(player2.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}

	public static Image getSaveButtonIMG() {
		try {
			return new Image(saveButtonIMG.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}

	public static Image getOpenButtonIMG() {
		try {
			return new Image(openButtonIMG.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}

	public static Image getTimerIMG() {
		try {
			return new Image(timer.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}

	public static Image getSwitchPlayerIMG() {
		try {
			return new Image(switchPlayerIMG.toUri().toURL().toString());
		} catch (MalformedURLException e) {
			LOGGER.error("", e);
			return null;
		}
	}
}
