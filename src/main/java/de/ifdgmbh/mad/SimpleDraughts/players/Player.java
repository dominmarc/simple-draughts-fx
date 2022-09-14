/*
 * Copyright (c) 2021 iFD  Chemnitz http://www.ifd-.com
 */
package de.ifdgmbh.mad.SimpleDraughts.players;

import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import de.ifdgmbh.mad.SimpleDraughts.main.Settings;
import javafx.geometry.Insets;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;

/**
 * Player class for simple draughts
 *
 * @author MAD
 */
public class Player {

    private final String name;
    private final String shortName;
    private boolean active;
    private boolean doubleJumpMode = false;
    private final int id;
    private int figuresLeft;
    private final int queenLine;
    private final String selection;
    private final Background queenBackground;
    static final String NON_SELECTION = "-fx-border-color: #000000; -fx-border-width: 0px;";
    static final Background RED = new Background(new BackgroundFill(Color.RED, null, null));
    static final Background GREEN = new Background(new BackgroundFill(Color.GREEN, null, null));

    final static DraughtsLogger LOGGER = DraughtsLogger.createLogger(Player.class);

    /**
     * Constructor
     *
     * @param id   Player Identification
     * @param name Player Name
     */
    public Player(int id, final String name) {
        this.id = id;
        if (id != Settings.PLAYER_1_ID && id != Settings.PLAYER_2_ID)
            throw new RuntimeException("Invalid Player-ID: " + id);

        this.name = name;
        this.shortName = name.length() > 7 ? name.substring(0, 7) : name;

        if (id == Settings.PLAYER_1_ID) {
            this.selection = Settings.get().PLAYER_1_SELECTION_COLOR + Settings.SELECTION_BORDER_WIDTH;
            this.queenBackground = new Background(new BackgroundFill(Settings.get().PLAYER_1_QUEEN_COLOR, null, new Insets(0)));
            this.queenLine = 8;
        } else {
            this.selection = Settings.get().PLAYER_2_SELECTION_COLOR + Settings.SELECTION_BORDER_WIDTH;
            this.queenBackground = new Background(new BackgroundFill(Settings.get().PLAYER_2_QUEEN_COLOR, null, new Insets(0)));
            this.queenLine = 1;
        }

        this.figuresLeft = Settings.get().START_FIGURES;
        this.active = false;
    }

    /**
     * Switches the player to active or non-active
     */
    public void switchStatus() {
        this.active = !this.active;
    }

    /**
     * Function to get the appropriate status label background
     *
     * @return background
     */
    public Background getStatusBackground() {
        return this.active ? GREEN : RED;
    }

    // Getters and Setters
    public String getName() {
        return this.name;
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
     * You should not use this function.<br/>
     * Better to use:<br/>
     * {@link Player#resetFiguresLeft} <br/>
     * {@link Player#removeFigure} <br/>
     * {@link Player#removeFigures}
     *
     * @param figuresLeft left over figures
     */
    public void setFiguresLeft(int figuresLeft) {
        this.figuresLeft = figuresLeft;
    }

    /**
     * Resets the figures left to its original value.
     */
    public void resetFiguresLeft() {
        this.figuresLeft = Settings.get().START_FIGURES;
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

    public String getShortName() {
        return shortName;
    }

    /**
     * Checks if player should be able to double jump.
     *
     * @return true, if double jump is active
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
