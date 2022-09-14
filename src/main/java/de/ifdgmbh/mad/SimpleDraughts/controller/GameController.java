/*
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.controller;

import de.ifdgmbh.mad.SimpleDraughts.helper.BasicGameFunctionsHelper;
import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import de.ifdgmbh.mad.SimpleDraughts.helper.ImageProvider;
import de.ifdgmbh.mad.SimpleDraughts.helper.PopUpProvider;
import de.ifdgmbh.mad.SimpleDraughts.interfaces.IController;
import de.ifdgmbh.mad.SimpleDraughts.main.Settings;
import de.ifdgmbh.mad.SimpleDraughts.players.Player;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Controller class for simple draughts local multiplayer mode
 *
 * @author MAD
 */
public class GameController implements IController {
    @FXML
    private AnchorPane basePane;
    /**
     * Container for all main elements
     */
    @FXML
    private AnchorPane mainPane;
    /**
     * Container for all buttons/ game fields
     */
    @FXML
    private AnchorPane buttonPane;
    /**
     * Button array to save all the game fields
     */
    @FXML
    private Button[] buttons;
    /**
     * minimize button
     */
    @FXML
    private Button minButton;
    /**
     * full-screen button
     */
    @FXML
    private Button fullscreenButton;
    /**
     * close button
     */
    @FXML
    private Button closeButton;
    /**
     * start button
     */
    @FXML
    private Button startButton;
    /**
     * surrender button
     */
    @FXML
    private Button surrenderButton;
    /**
     * Button to manually switch the active player
     */
    @FXML
    private Button switchPlayerButton;
    /**
     * Button to start and set a timer
     */
    @FXML
    private Button timerButton;
    /**
     * button to export a gamefield
     */
    @FXML
    private Button exportButton;
    /**
     * button to import a gamefield
     */
    @FXML
    private Button importButton;
    /**
     * Label that shows the player1 name and his figures left
     */
    @FXML
    private Label player1LeftLabel;
    /**
     * Label that shows the player2 name and his figures left
     */
    @FXML
    private Label player2LeftLabel;
    /**
     * Label that shows the player 1's active status
     */
    @FXML
    private Label active1Label;
    /**
     * Label that shows the player 2's active status
     */
    @FXML
    private Label active2Label;
    /**
     * Label that plays the role of a title bar
     */
    @FXML
    private Label topBar;
    /**
     * shows some game status information
     */
    @FXML
    private Label infoLabel;
    /**
     * label showing the timer
     */
    @FXML
    private Label timerLabel;

    @FXML
    private Rectangle gameRec;

    private static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(GameController.class);

    /**
     * game field
     */
    int[][] game_field;

    /**
     * [0]=ButtonIndex (1...64) </br>
     * [1]=PlayerInfo (1,2) </br>
     * zeroes mean no selected button
     */
    int[] selectedButton = {0, 0};

    /**
     * 0 = oldX, 1 = oldY, 2 = newX, 3 = newY</br>
     * old = former position, new = current position
     */
    int[] lastMove = {0, 0, 0, 0};

    boolean gameActive = false;

    /**
     * player1 instance
     */
    Player player1;
    /**
     * player2 instance
     */
    Player player2;

    /**
     * the timer value, -1 means not initialized
     */
    private int timer = -1;
    /**
     * the counter for the timer
     */
    private final int[] timerCounter = new int[1];

    private int BUTTON_SIZE;

//====================================================================================================
//==																								==	
//==Initialization:														                 	        ==
//==																								==	
//====================================================================================================		

    @Override
    public void initVariable(String value) {
    }

    @Override
    public void initialize() {
        LOGGER.info(DraughtsLogger.bar());
        LOGGER.info("==============Local Multiplayer===============");
        LOGGER.info(DraughtsLogger.bar());
        LOGGER.info("Starting initialization...");
        calculateSizes();

        prepareTimer();

        askForPlayers();

        // activity label
        updateActiveLabel();

        switchPlayerButton.setDisable(!Settings.get().MANUAL_SWITCH);

        // set all Buttons
        startButton.setText(Settings.BUTTON_START_TEXT);
        exportButton.setPadding(Settings.BUTTON_INSETS_PICTURE);
        importButton.setPadding(Settings.BUTTON_INSETS_PICTURE);
        switchPlayerButton.setPadding(Settings.BUTTON_INSETS_PICTURE);
        timerButton.setPadding(Settings.BUTTON_INSETS_PICTURE);

        exportButton.setGraphic(new ImageView(ImageProvider.getSaveButtonIMG()));
        importButton.setGraphic(new ImageView(ImageProvider.getOpenButtonIMG()));
        timerButton.setGraphic(new ImageView(ImageProvider.getTimerIMG()));
        switchPlayerButton.setGraphic(new ImageView(ImageProvider.getSwitchPlayerIMG()));

        buildGamefield();
        drawLines();
        LOGGER.info("Initialization finished!");
        LOGGER.info(DraughtsLogger.bar());
    }

    private void calculateSizes() {
        final Settings settings = Settings.get();

        double heightDiff = (double) settings.WINDOW_HEIGHT / Settings.getStandard().WINDOW_HEIGHT;
        double widthDiff = (double) settings.WINDOW_WIDTH / Settings.getStandard().WINDOW_WIDTH;

        mainPane.setMinWidth(mainPane.getPrefWidth() * widthDiff);
        mainPane.setMinHeight(mainPane.getPrefHeight() * heightDiff);
        alignTopBar(settings.WINDOW_WIDTH);

        for (Node n : mainPane.getChildrenUnmodifiable()) {
            if (n instanceof Region) {
                Region r = (Region) n;
                r.setMinHeight(r.getPrefHeight() * heightDiff);
                r.setMinWidth(r.getPrefWidth() * widthDiff);
                r.setLayoutX(r.getLayoutX() * widthDiff);
                r.setLayoutY(r.getLayoutY() * heightDiff);
                continue;
            }
            if (n instanceof Rectangle) {
                Rectangle r = (Rectangle) n;
                r.setHeight(r.getHeight() * heightDiff);
                r.setWidth(r.getWidth() * widthDiff);
                r.setLayoutX(r.getLayoutX() * widthDiff);
                r.setLayoutY(r.getLayoutY() * heightDiff);
            }
        }

        BUTTON_SIZE = (int) (settings.WINDOW_HEIGHT - gameRec.getLayoutY() - 10) / settings.GAME_FIELD_HEIGHT;
        BUTTON_SIZE -= BUTTON_SIZE % 2 != 0 ? 1 : 0; // make sure it is dividable by zero

        buttonPane.setLayoutX((double) settings.WINDOW_WIDTH / 2 - (double) settings.GAME_FIELD_WIDTH * BUTTON_SIZE / 2);
        if (buttonPane.getLayoutX() < gameRec.getWidth() + 4) {
            buttonPane.setLayoutX(gameRec.getLayoutX() + gameRec.getWidth() + 5);
        }
    }

    private void alignTopBar(final double width) {
        topBar.setMinWidth(width);
        closeButton.setLayoutX(width - closeButton.getPrefWidth());
        fullscreenButton.setLayoutX(width - closeButton.getPrefWidth() - fullscreenButton.getPrefWidth());
        minButton.setLayoutX(width - closeButton.getPrefWidth() - fullscreenButton.getPrefWidth() - minButton.getPrefWidth());
    }

    private void prepareTimer() {
        if ((timer = Settings.get().TIMER) == 0)
            return;

        LOGGER.info("Timer activated! (Set to {})", timer);
        infoUser("Timer is set to " + timer + ".\nSet to 0 to disable!");
    }

    /**
     * Function to add the buttons to the game pane and assign their functionality.
     *
     * @param x layout x of button
     * @param y layout y of button
     * @param t game field coordinate x
     * @param i game field coordinate y
     * @param z button index value
     */
    private void buildButton(int x, int y, int t, int i, int z) {
        buttons[z] = new Button();
        buttonPane.getChildren().add(buttons[z]);
        buttons[z].setLayoutX(x);
        buttons[z].setLayoutY(y);
        buttons[z].setPrefWidth(BUTTON_SIZE);
        buttons[z].setPrefHeight(BUTTON_SIZE);
        buttons[z].setPadding(Settings.BUTTON_INSETS_PICTURE);

        setBackgrounds(t, i, z);

        // buttons[z].setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        final int btnIdx = z;
        buttons[z].setOnMouseClicked(e -> {
            if (!gameActive) {
                infoUser("Please start the game!");
                return;
            }

            if (e.getButton().equals(MouseButton.PRIMARY))
                // click on field function
                clickOnField(btnIdx);
            else if (e.getButton().equals(MouseButton.SECONDARY))
                removeClickOnField(btnIdx);

        });
    }

    private void drawLines() {
        LOGGER.info("Drawing lines...");
        // draw game field lines
        for (int l = 0; l <= BUTTON_SIZE * 8; l += BUTTON_SIZE) {
            Line line = new Line(0, 0, 0, BUTTON_SIZE * 8);
            line.setLayoutX(l);
            buttonPane.getChildren().add(line);
            Line line2 = new Line(0, 0, BUTTON_SIZE * 8, 0);
            buttonPane.getChildren().add(line2);
            line2.setLayoutY(l);
        }
        resetGlobalVars();
        LOGGER.info("Successfully drew lines!");
    }

    private void buildGamefield() {
        LOGGER.info("Building the gamefield...");
        buttons = new Button[Settings.get().GAME_FIELD_HEIGHT * Settings.get().GAME_FIELD_WIDTH + 1];
        int x = 0;
        int y = 0;
        int z = 1;
        for (int i = 1; i <= Settings.get().GAME_FIELD_HEIGHT; i++) {
            for (int t = 1; t <= Settings.get().GAME_FIELD_WIDTH; t++) {
                buildButton(x, y, t, i, z);
                z++;
                x += BUTTON_SIZE;
            }
            x = 0;
            y += BUTTON_SIZE;
        }
        LOGGER.info("Successfully built the field!");
    }

//====================================================================================================
//==																								==	
//=Click on field actions:															                ==
//==																								==	
//====================================================================================================		

    /**
     * Function that starts if a player clicks on a certain (idx related) button
     * (game field)
     *
     * @param idx identifies the button (game field) the player clicked on
     */
    private void clickOnField(int idx) {
        // save new position
        int newX = BasicGameFunctionsHelper.giveXY(idx).getKey();
        int newY = BasicGameFunctionsHelper.giveXY(idx).getValue();
        LOGGER.info("User [{}] clicks on Button [{}({}|{})]", getActivePlayer().getName(), idx, newX, newY);

        // no button selected --> user wants to select a field
        if (!buttonSelected()) {
            selectFigure(idx);
            return;
        }

        // save old position
        int oldX = BasicGameFunctionsHelper.giveXY(selectedButton[0]).getKey();
        int oldY = BasicGameFunctionsHelper.giveXY(selectedButton[0]).getValue();


        LOGGER.info("User [{}] wants to move his selected figure from [{}|{}] (val={}) to [{}|{}] (val={})",
                getActivePlayer().getName(), oldX, oldY, getVal(oldX, oldY), newX, newY, getVal(newX, newY));

        // field already selected, player tries to make a move
        if (!tryMove(oldX, oldY, newX, newY, getActivePlayer())) {
            // show information
            infoUser("Can not move player!\nInvalid move!");

            LOGGER.warn("Cannot perform move!");

            // unselect button
            if (!getActivePlayer().isDoubleJumpMode())
                unselectButton();
            return;
        }

        // move seems to be valid --> make the move and if it is a double jump switch
        // the mode
        if (getActivePlayer().isDoubleJumpMode()) {
            getActivePlayer().setDoubleJumpMode(false);
        }

        makeMove(oldX, oldY, newX, newY, getActivePlayer());

        // unselect button
        unselectButton();

        // check if the game has ended
        if (checkEnd())
            return;

        // check for double jump
        if ((getActivePlayer().isDoubleJumpMode()) && lookForDouble(newX, newY, getActivePlayer())) {
            LOGGER.info("Player [{}] can double jump!", getActivePlayer().getName());
            selectFigure(BasicGameFunctionsHelper.giveIndex(newX, newY));
            return;
        } else {
            getActivePlayer().setDoubleJumpMode(false);
        }

        // end the move --> switch player
        switchPlayer();
    }

    /**
     * Selects the field of a figure.</br>
     * -visually (setStyle)</br>
     * -internally (@selectedButton)</br>
     *
     * @param idx Index of the button the user clicked on to select.
     */
    private void selectFigure(int idx) {
        LOGGER.info("{} wants to select field [{}]", getActivePlayer().getName(), idx);
        // correct button clicked?
        int x = BasicGameFunctionsHelper.giveXY(idx).getKey();
        int y = BasicGameFunctionsHelper.giveXY(idx).getValue();

        if (BasicGameFunctionsHelper.isPlayerField(x, y, game_field, getActivePlayer().getId())) {
            // visually display the selection
            buttons[idx].setStyle(getActivePlayer().getSelection());

        } else if (getVal(x, y) <= 0) {
            // nothing, player wanted to select empty field
            LOGGER.warn("No figure on field [{}] with field value={}.", idx, getVal(x, y));
            return;
        } else {
            // user wanted to select enemy
            LOGGER.warn("Enemy figure on field [{}] with field value={}.", idx, getVal(x, y));
            infoUser("Player " + getActivePlayer().getName() + " is active!\nMake your move!");
            return;
        }

        // set (save) the selected button
        selectedButton[0] = idx;
        selectedButton[1] = getActivePlayer().getId();
        LOGGER.info("Field selected!");
    }

    /**
     * Click event for right mouse button on game field
     *
     * @param idx identifies the button (game field) the player clicked on
     */
    private void removeClickOnField(int idx) {
        if (selectedButton[0] != idx)
            return;

        unselectButton();
    }

    /**
     * Unselects the currently selected button (globally specified).</br>
     * -visually through button style</br>
     * -internally through global variable</br>
     * -Function will instantly return if no button is selected!
     */
    private void unselectButton() {
        if (selectedButton[0] == 0)
            return;

        LOGGER.info("Removed field selection on [{}].", selectedButton[0]);
        buttons[selectedButton[0]].setStyle(Player.getNonSelection());
        selectedButton[0] = 0;
        selectedButton[1] = 0;
    }

//====================================================================================================
//==																								==	
//==Timer related functions:	                											        ==
//==																								==	
//====================================================================================================	

    /**
     * Starts the timer
     */
    public void startTimerThread() {
        ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor();
        timerCounter[0] = timer + 1;
        exec.scheduleAtFixedRate(() -> {
            if (timerCounter[0] >= 1) {
                if (!gameActive)
                    return;

                timerCounter[0]--;
                Platform.runLater(() -> timerLabel.setText("" + timerCounter[0]));
            } else {
                // end the game
                Platform.runLater(() -> endGame(getOppositePlayer(getActivePlayer())));
                exec.shutdown();
            }
        }, 0, 1, TimeUnit.SECONDS);
        LOGGER.info("Starting timer... with {} seconds.", String.valueOf(timer));
    }

    /**
     * Restarts the timer
     */
    private void restartTimer() {
        if (this.timer > 1) {
            timerCounter[0] = this.timer;
            LOGGER.info("Restarting timer... (with {} seconds)", String.valueOf(this.timer));
        }
    }

//====================================================================================================
//==																								==	
//==Click on game relevant button functions:												        ==
//==																								==	
//====================================================================================================		

    /**
     * User clicks on start button to either start or restart the game.
     */
    public void startButtonClick() {
        if (gameActive) {
            LOGGER.info("{} clicked on reset. Ending the game!", getActivePlayer().getName());
            startButton.setText(Settings.BUTTON_START_TEXT);
            gameActive = false;
            infoLabel.setText("PRESS START");
            player1.setActive(false);
            player2.setActive(false);
            setPlayers();
            updateActiveLabel();
        } else {
            resetGlobalVars();
            setRandomPlayerActive();
            startGame();
        }
    }

    public void startGame() {
        LOGGER.info("Starting the game...");
        startButton.setText(Settings.BUTTON_RESTART_TEXT);
        infoLabel.setText("LET'S PLAY");
        gameActive = true;
        setPlayers();
        // activity label
        updateActiveLabel();
        // start timer
        if (timer > 1)
            startTimerThread();
        LOGGER.info("The game has started with players 1=[{}], 2=[{}] - {} starts!", player1.getName(),
                player2.getName(), getActivePlayer().getId());
    }

    /**
     * Button to surrender the game
     */
    public void surrenderButtonClick() {
        if (!gameActive) {
            infoUser("Start the game!");
            return;
        }

        endGame(getOppositePlayer(getActivePlayer()));
    }

    /**
     * Button to manually switch the active player.
     */
    public void switchPlayerButtonClick() {
        if (!gameActive) {
            infoUser("Start the game!");
            return;
        }

        LOGGER.info("Manually switching the active player!");
        player1.setDoubleJumpMode(false);
        player2.setDoubleJumpMode(false);
        unselectButton();
        switchPlayer();
    }

    /**
     * Manually activates the timer and sets a value.
     */
    public void timerButtonClick() {
        // confirmation
        if (gameActive) {
            PopUpProvider decision = PopUpProvider.createDecisionPopUp("Editing/ enabling the timer will restart the current game.\nContinue?\nInfo: 0 will turn the timer off!");
            if (decision.showPopUp())
                startButtonClick();
        }

        // ask for time
        PopUpProvider inputSet = PopUpProvider.createInputPopUp(new LinkedList<>(List.of(
                new Pair<>("Set timer to:", ""),
                new Pair<>("Seconds", null))));
        List<String> input = inputSet.showInputPopUp(1);
        String s = input.get(0) == null ? ("60") : input.get(0);
        try {
            this.timer = Integer.parseInt(s);
            if (timer == 0) {
                timer = -1;
                infoUser("Timer turned off.");
                return;
            }
            if (timer > 999 || timer < 2)
                throw new NumberFormatException("Value out of range!");

            infoUser("Timer set to " + timer + " seconds!");
        } catch (NumberFormatException e) {
            this.timer = 60;
            infoUser("Wrong or out of range input!\nTimer set to 60 seconds.");
        }

    }

    /**
     * Button to export the gamefield to a file
     */
    public void exportButtonClick() {
        String response = BasicGameFunctionsHelper.tryExport(game_field, getActivePlayer());
        if (!response.isBlank())
            infoUser(response);
    }

    /**
     * Button to import a gamefield to game.</br>
     * This will restart the game!
     */
    public void importButtonClick() {
        // ask user for restart
        if (gameActive) {
            PopUpProvider decision = PopUpProvider.createDecisionPopUp("This will restart the current game.\nContinue?");
            if (decision.showPopUp())
                startButtonClick();
        }

        LOGGER.info("User wants to import a gamefield...");

        // create dialog
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select your gamefield file!");
        chooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Gamefield", "*.field"));

        // show dialog, get file to open
        File gameFile = chooser.showOpenDialog(null);
        if (gameFile == null) {
            // not able to create file
            infoUser("Error on opening file!");
            LOGGER.error("Error on opening a file!");
            return;
        }

        // read from file
        try (BufferedReader buffR = Files.newBufferedReader(gameFile.toPath(), StandardCharsets.UTF_8)) {
            String lineStr;
            int y = 0;
            while ((lineStr = buffR.readLine()) != null) {
                if (y >= Settings.get().GAME_FIELD_HEIGHT) { // >= because we start on 0
                    setPlayerActive(Integer.parseInt(lineStr.trim()));
                    continue;
                }
                String[] parts = lineStr.split(" ");
                for (int i = 0; i < parts.length; i++) {
                    try {
                        game_field[i][y] = Integer.parseInt(parts[i]);
                    } catch (NumberFormatException e) {
                        LOGGER.error("Error on parsing gamefile: {}, tried to convert: {}.", gameFile.getName(),
                                parts[i]);
                        infoUser("Error on parsing gamefile: " + gameFile.getName() + ".");
                        resetGlobalVars();
                        setRandomPlayerActive();
                        startGame();
                        return;
                    }
                }
                y++;
            }
            if (!BasicGameFunctionsHelper.checkGamefieldValidity(game_field)) {
                LOGGER.warn("Invalid import of gamefield file! Building standard gamefield...");
                infoUser("Import was not successful.\nTried to import invalid gamefield!");
                resetGlobalVars();
                return;
            }
            // visually update the gamefield
            LOGGER.info("Successfully parsed gamefile and updated figure locations!");
            startGame();
        } catch (IOException e) {
            LOGGER.warn("Buffered Reader Error! = {}", e.getMessage());
        }
    }

//====================================================================================================
//==                                                                                                ==
//==Game intervening functions:                                                                     ==
//==                                                                                                ==
//====================================================================================================

    /**
     * Internally makes the move on the gamefield.</br>
     * Removes possibly killed enemies.</br>
     * Visually updates the players figure positions.</br>
     * Saves the last move.</br>
     *
     * @param oldX   x position of the old field
     * @param oldY   y position of the old field
     * @param newX   x position of the new field
     * @param newY   y position of the new field
     * @param player the player that wants to make
     */
    private void makeMove(int oldX, int oldY, int newX, int newY, Player player) {
        // set variables to indicate the last move
        lastMove[0] = oldX;
        lastMove[1] = oldY;
        lastMove[2] = newX;
        lastMove[3] = newY;

        game_field[newX][newY] = getVal(oldX, oldY);
        game_field[oldX][oldY] = 0;

        // remove enemy if jump over and activate double jump mode
        removeEnemyOnMove(oldX, oldY, newX, newY, player);

        // check if the player gets a queen
        if (newY == player.getQueenLine() && game_field[newX][newY] < 3) {
            game_field[newX][newY] = player.getId() + 2;
            // deactivate because this is the last line
            player.setDoubleJumpMode(false);
        }

        // set back timer
        restartTimer();

        // update visually
        setPlayers();
        LOGGER.info("Valid move, [x:{},y:{}] is now val=0 and [x:{},y:{}] is now val={}", oldX, oldY, newX, newY,
                getVal(newX, newY));
    }

    /**
     * Removes an enemy figure from the gamefield from the evidence of a player
     * move.</br>
     * This should only be called when the move is actually made!
     *
     * @param oldX   x position of the old field
     * @param oldY   y position of the old field
     * @param newX   x position of the new field
     * @param newY   y position of the new field
     * @param player The player that makes the move.
     */
    private void removeEnemyOnMove(int oldX, int oldY, int newX, int newY, Player player) {
        // distances to new position
        int xDist = newX - oldX;
        int yDist = newY - oldY;

        // moving directions
        int xDir = xDist / abs(xDist);
        int yDir = yDist / abs(yDist);

        int dist = abs(xDist); // doesn't matter if x or yDist as they have to be the same

        // distance of 1 jumps not over enemy
        if (dist == 1)
            return;

        // go through all the fields within the distance and kill the enemy
        // note that there can only be one enemy in the way (otherwise move would be
        // invalid) so kill the first and continue
        int x = oldX;
        int y = oldY;
        while (dist > 0) {
            dist--;
            x += xDir;
            y += yDir;
            if (isPlayerField(x, y, getOppositePlayer(player))) {
                game_field[x][y] = 0;
                getOppositePlayer(player).removeFigure();
                player.setDoubleJumpMode(true);
                LOGGER.info("Removed enemy figure on x: {}, y: {}", x, y);
                return;
            }
        }
    }

    /**
     * Visually updates active status and figures left (with name).
     */
    private void updateActiveLabel() {
        // update name and figures left visually
        player1LeftLabel.setText(player1.getShortName() + " has left: " + player1.getFiguresLeft());
        player2LeftLabel.setText(player2.getShortName() + " has left: " + player2.getFiguresLeft());

        // update active status visually
        active1Label.setBackground(player1.getStatusBackground());
        active2Label.setBackground(player2.getStatusBackground());
    }

    /**
     * Ends the game:</br>
     * -updates activity</br>
     * -informs the players
     *
     * @param winner the player who won the game
     */
    private void endGame(Player winner) {
        LOGGER.info("Player [{}] won the game! Stopping...", winner.getName());
        gameActive = false;
        player1.setActive(false);
        player2.setActive(false);
        updateActiveLabel();

        PopUpProvider.createPopUp("Game Over!", "Congratulations!\nPlayer \"" + winner.getName() + "\" won the game!\nHave a nice day :)").showPopUp();
    }

    /**
     * Switches the active player and the visualization of that
     */
    private void switchPlayer() {
        LOGGER.info("Switching active player from {} to {}", getActivePlayer().getName(),
                getOppositePlayer(getActivePlayer()).getName());
        player1.switchStatus();
        player2.switchStatus();
        updateActiveLabel();
    }

    /**
     * Sets the players on the game field (arranges the rights colors to the right
     * buttons)
     */
    private void setPlayers() {
        int p1Figures = 0;
        int p2Figures = 0;

        int z = 1;
        for (int y = 1; y <= Settings.get().GAME_FIELD_HEIGHT; y++) {
            for (int x = 1; x <= Settings.get().GAME_FIELD_WIDTH; x++) {
                setBackgrounds(x, y, z);

                buttons[z].setStyle(Player.getNonSelection());
                buttons[z].setGraphic(null);

                // 3 should do the same as 1
                switch (game_field[x][y]) {
                    case 3:
                        buttons[z].setBackground(player1.getQueenBackground());
                    case 1:
                        buttons[z].setGraphic(new ImageView(ImageProvider.getPlayer1IMG()));
                        p1Figures++;
                        break;

                    case 4:
                        buttons[z].setBackground(player2.getQueenBackground());
                    case 2:
                        buttons[z].setGraphic(new ImageView(ImageProvider.getPlayer2IMG()));
                        p2Figures++;
                        break;

                    default:
                        break;
                }
                z++;
            }
        }
        player1.setFiguresLeft(p1Figures);
        player2.setFiguresLeft(p2Figures);
    }

    /**
     * Sets the backgrounds on the game field (arranges the rights colors to the
     * right buttons)
     *
     * @param x Position x in gamefield
     * @param y Position y in gamefield
     * @param z Button Index
     */
    private void setBackgrounds(int x, int y, int z) {
        buttons[z].setBackground((y % 2 == 0) ? ((x % 2 == 0) ? Settings.WHITE : Settings.BLACK) : ((x % 2 == 0) ? Settings.BLACK : Settings.WHITE));
    }

    /**
     * Resets all the global values and creates a fresh new gamefield in order to
     * restart the game
     */
    private void resetGlobalVars() {
        selectedButton[0] = 0;
        selectedButton[1] = 0;
        lastMove[0] = 0;
        lastMove[1] = 0;
        lastMove[2] = 0;
        lastMove[3] = 0;
        player1.resetFiguresLeft();
        player2.resetFiguresLeft();
        game_field = BasicGameFunctionsHelper.createGamefield();
        LOGGER.info("Reset global variables, created new gamefield!");
    }

    /**
     * Pops up a window that asks for player name input
     */
    private void askForPlayers() {
        LOGGER.info("Asking for players...");
        if (gameActive) {
            infoUser("Game is already active!\nEnd the game!");
            return;
        }

        PopUpProvider playerSet = PopUpProvider.createInputPopUp(new LinkedList<>(List.of(
                new Pair<>("Enter Name:", Settings.PLAYER_1_DEFAULT),
                new Pair<>("Enter Name:", Settings.PLAYER_2_DEFAULT))));
        List<String> players = playerSet.showInputPopUp(2);
        player1 = new Player(Settings.PLAYER_1_ID, players.get(0) != null ? players.get(0) : (Settings.PLAYER_1_DEFAULT));
        player2 = new Player(Settings.PLAYER_2_ID, players.get(1) != null ? players.get(1) : (Settings.PLAYER_2_DEFAULT));

        updateActiveLabel();
    }

    /**
     * Sets one of the two players active
     */
    private void setRandomPlayerActive() {
        SecureRandom rnd = new SecureRandom();
        int result = rnd.nextInt(2) + 1;

        setPlayerActive(result == 1 ? Settings.PLAYER_1_ID : Settings.PLAYER_2_ID);
    }

    private void setPlayerActive(int id) {
        if (id == Settings.PLAYER_1_ID) {
            player1.setActive(true);
            player2.setActive(false);
        } else if (id == Settings.PLAYER_2_ID) {
            player1.setActive(false);
            player2.setActive(true);
        } else {
            LOGGER.error("Could not set new active Player! ID {} neither fits to Player-1-ID ({}) nor to Player-2-ID ({})!", id, Settings.PLAYER_1_ID, Settings.PLAYER_2_ID);
        }
    }

    /**
     * Shows an information pop up
     *
     * @param msg the Message to be shown
     */
    private void infoUser(String msg) {
        PopUpProvider.createInfoPopUp(msg).showPopUp();
    }

//====================================================================================================
//==																								==	
//==Game helper functions:        															        ==
//==																								==	
//====================================================================================================		

    /**
     * Checks if the move to the new field is valid (does check the field, actually
     * moves nothing)
     *
     * @param oldX figures old x position
     * @param oldY figures old y position
     * @param newX figures new x position
     * @param newY figures new y position
     * @return true or false, depending on if the move is valid or not (depends not
     * on if the position is blocked)
     */
    private boolean tryMove(int oldX, int oldY, int newX, int newY, Player player) {
        return BasicGameFunctionsHelper.tryMove(oldX, oldY, newX, newY, game_field, player);
    }

    /**
     * Returns the absolute value of z.
     *
     * @param z non-absolute value
     */
    public int abs(int z) {
        return BasicGameFunctionsHelper.abs(z);
    }

    /**
     * Function to indicate whether this is the referred players field or not.
     *
     * @param x      the position x to be checked
     * @param y      the position y to be checked
     * @param player the corresponding player to be checked
     * @return true if it is, false if it isn't
     */
    private boolean isPlayerField(int x, int y, Player player) {
        return BasicGameFunctionsHelper.isPlayerField(x, y, game_field, player.getId());
    }

    /**
     * Looks for a double jump opportunity of the referenced player.
     *
     * @param posX   the position x value to check
     * @param posY   the position y value to check (where the player makes the
     *               double jump from, the second position)
     * @param player that should be checked
     * @return true or false, depending on if the player has an available double
     * jump opportunity
     */
    private boolean lookForDouble(int posX, int posY, Player player) {
        return BasicGameFunctionsHelper.lookForDouble(posX, posY, game_field, player);
    }

    /**
     * Checks if the game should end.</br>
     * Therefore, checks if the are figures of each player left. </br>
     * </br>
     * Also pops up a window to display a message.
     *
     * @return true if the game should end, false if not
     */
    public boolean checkEnd() {
        Player winner = null;

        if (player1.getFiguresLeft() == 0)
            winner = player1;

        if (player2.getFiguresLeft() == 0)
            winner = player2;

        if (winner != null) {
            endGame(winner);
            return true;
        }

        return false;
    }

    /**
     * Returns the opposite player
     *
     * @param player the player you want the opposite from
     * @return Player-Object
     */
    public Player getOppositePlayer(Player player) {
        return player == player1 ? player2 : player1;
    }

    /**
     * Returns the currently active player
     *
     * @return currently inactive player object instance
     */
    public Player getActivePlayer() {
        if (player1.isActive())
            return player1;
        if (player2.isActive())
            return player2;
        throw new RuntimeException("No active player!");
    }

    /**
     * Function to return the field value of a game-field
     *
     * @param x position x in gamefield array
     * @param y position y in gamefield array
     * @return -1 if out of bound, or gamefield[x][y] value
     */
    private int getVal(int x, int y) {
        return (x < 1 || x > 8 || y < 1 || y > 8) ? -1 : game_field[x][y];
    }

    /**
     * Checks if there is any button selected or not
     *
     * @return true if the button is selected
     */
    public boolean buttonSelected() {
        return (selectedButton[0] != 0 && selectedButton[1] != 0);
    }

//====================================================================================================
//==																								==	
//==Top Bar functions:           															        ==
//==																								==	
//====================================================================================================			

    public void fullscreenButtonClick() {
        Stage tempStage = (Stage) basePane.getScene().getWindow();
        tempStage.setFullScreen(!tempStage.isFullScreen());
        alignTopBar(tempStage.getWidth());
        mainPane.setLayoutX(tempStage.getWidth() / 2 - ((double) Settings.get().WINDOW_WIDTH / 2));
        mainPane.setLayoutY(tempStage.getHeight() / 2 - ((double) Settings.get().WINDOW_HEIGHT / 2));
    }

    /**
     * Click on minimize button
     */
    public void minButtonClick() {
        Stage tempStage = (Stage) basePane.getScene().getWindow();
        tempStage.setIconified(true);
    }

    /**
     * Button to close the application
     */
    public void closeButtonClick() {
        Stage temp = (Stage) basePane.getScene().getWindow();

        if (temp != null) {
            LOGGER.warn("Someone closed the application on exit button.");
            LOGGER.info("==============================================");
            LOGGER.info("=====================END======================");
            LOGGER.info("==============================================");

            temp.close();
            System.exit(0);
        } else
            LOGGER.error("Could not close application on by exit button!");
    }
}
