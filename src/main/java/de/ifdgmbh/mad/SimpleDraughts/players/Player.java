/* 
 * Copyright (c) 2021 iFD  Chemnitz http://www.ifd-.com
 */
package de.ifdgmbh.mad.SimpleDraughts.players;

import java.util.Optional;

import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import javafx.geometry.Insets;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;

/**
 * Player class for simple draughts
 * 
 * @author MAD
 *
 */
public class Player {

	private String name;
	private boolean active;
	private boolean doubleJumpMode = false;
	private int id;
	private int figuresLeft;
	private int queenLine;
	private String selection;
	private Background queenBackground;
	static final String NON_SELECTION = "-fx-border-color: #000000; -fx-border-width: 0px;";
	static final Background RED = new Background(new BackgroundFill(Color.RED, null, null));
	static final Background GREEN = new Background(new BackgroundFill(Color.GREEN, null, null));

	final static DraughtsLogger LOGGER = DraughtsLogger.getLogger(Player.class);

	/**
	 * Constructor
	 * 
	 * @param id   Player Identification
	 * @param name Player Name
	 */
	public Player(int id, Optional<String> name) {
		this.id = id;
		if (id <= 0 || id > 2)
			id = 1;

		if (name.isPresent())
			this.name = name.get();
		else
			this.name = "Player" + id;

		if (id == 1) {
			this.selection = "-fx-border-color: #2AB4FF; -fx-border-width: 4px;";
			this.queenBackground = new Background(new BackgroundFill(Color.DARKBLUE, null, new Insets(0)));
			this.queenLine = 8;
		} else {
			this.selection = "-fx-border-color: #FE2B2B; -fx-border-width: 4px;";
			this.queenBackground = new Background(new BackgroundFill(Color.DARKRED, null, new Insets(0)));
			this.queenLine = 1;
		}
		this.figuresLeft = 12;
		this.active = false;
	}

	/**
	 * Switches the player to active or non-active
	 */
	public void switchStatus() {
		if (this.active)
			this.active = false;
		else
			this.active = true;
	}

	/**
	 * Function to get the appropriate status label background
	 * 
	 * @return
	 */
	public Background getStatusBackground() {
		if (this.active)
			return GREEN;
		else
			return RED;
	}

	// Getters and Setters
	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public int getId() {
		return id;
	}

	public int getFiguresLeft() {
		return figuresLeft;
	}

	/**
	 * You should not use this function.</br>
	 * Better to use:</br>
	 * {@link resetFiguresLeft} </br>
	 * {@link removeFigure} </br>
	 * {@link removeFigures}
	 * 
	 * @param figuresLeft
	 */
	public void setFiguresLeft(int figuresLeft) {
		this.figuresLeft = figuresLeft;
	}

	/**
	 * Resets the figures left to its original value.
	 */
	public void resetFiguresLeft() {
		this.figuresLeft = 12;
	}

	/**
	 * Removes one figure from the figures left list
	 */
	public void removeFigure() {
		this.figuresLeft = this.figuresLeft - 1;
	}

	/**
	 * Removes z figures from the figures left list
	 * 
	 * @param z Number of figures you want to remove
	 */
	public void removeFigures(int z) {
		this.figuresLeft = this.figuresLeft - z;
	}

	public String getSelection() {
		return selection;
	}

	public static String getNonSelection() {
		return NON_SELECTION;
	}

	public Background getQueenBackground() {
		return queenBackground;
	}

	/**
	 * Returns the y coordinate where the player gets a queen.
	 * 
	 * @return y coordinate as int
	 */
	public int getQueenLine() {
		return queenLine;
	}

	/**
	 * Checks if player should be able to double jump.
	 * 
	 * @return
	 */
	public boolean isDoubleJumpMode() {
		return doubleJumpMode;
	}

	public void setDoubleJumpMode(boolean doubleJumpMode) {
		if (doubleJumpMode != this.doubleJumpMode) {
			this.doubleJumpMode = doubleJumpMode;
			LOGGER.info("Setting double jump mode of player: {} to: {}", this.name, this.doubleJumpMode);
		}
	}

}
