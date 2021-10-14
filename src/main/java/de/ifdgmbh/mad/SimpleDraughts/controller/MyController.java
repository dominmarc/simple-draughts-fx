/* 
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.controller;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import de.ifdgmbh.mad.SimpleDraughts.helper.BasicGameFunctionsHelper;
import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import de.ifdgmbh.mad.SimpleDraughts.interfaces.IController;
import de.ifdgmbh.mad.SimpleDraughts.main.ImageProvider;
import de.ifdgmbh.mad.SimpleDraughts.main.PopUp;
import de.ifdgmbh.mad.SimpleDraughts.players.Player;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

/**
 * Controller class for simple draughts local multiplayer mode
 * 
 * @author MAD
 */
public class MyController implements IController {
	@FXML
	AnchorPane mainPane;
	@FXML
	AnchorPane buttonPane;
	/** Button array to save all the game fields */
	@FXML
	Button[] buttons;
	/** minimize button */
	@FXML
	Button minButton;
	/** minimize button */
	@FXML
	Button closeButton;
	/** start button */
	@FXML
	Button startButton;
	/** double button */
	@FXML
	Button doubleButton;
	/** Label that shows the player1 name and his figures left */
	@FXML
	Label player1LeftLabel;
	/** Label that shows the player2 name and his figures left */
	@FXML
	Label player2LeftLabel;
	/** Label that shows the player 1's active status */
	@FXML
	Label active1Label;
	/** Label that shows the player 2's active status */
	@FXML
	Label active2Label;
	/** Label that plays the role of a title bar */
	@FXML
	Label topBar;
	/** shows some game status information */
	@FXML
	Label infoLabel;

	static final DraughtsLogger LOGGER = DraughtsLogger.getLogger(MyController.class);

	static final Background BLACK = new Background(new BackgroundFill(Color.BLACK, null, new Insets(0)));
	static final Background WHITE = new Background(new BackgroundFill(Color.WHITE, null, new Insets(0)));

	int[][] gamefield;

	/**
	 * [0]=ButtonIndex (1...64) </br>
	 * [1]=PlayerInfo (1,2) </br>
	 * zeroes mean no selected button
	 */
	int[] selectedButton = { 0, 0 };

	/**
	 * 0 = oldX, 1 = oldY, 2 = newX, 3 = newY</br>
	 * old = former position, new = current position
	 */
	int[] lastMove = { 0, 0, 0, 0 };

	boolean gameActive = false;

	// Player objects
	Player player1;
	Player player2;

	// string constants
	static final String BUTTON_START_TEXT = "START GAME";

	@Override
	public void initVariable(String value) {
		// maybe later
	}

	@Override
	public void initialize() {
		LOGGER.info(BasicGameFunctionsHelper.getPrintBar());
		LOGGER.info("==============Local Multiplayer===============");
		LOGGER.info(BasicGameFunctionsHelper.getPrintBar());
		LOGGER.info("Starting initialization...");
		askForPlayers();

		// activity label
		updateActiveLabel();

		// set all Buttons
		doubleButton.setDisable(true);
		startButton.setText(BUTTON_START_TEXT);
		LOGGER.info("Building the gamefield...");
		buttons = new Button[82];
		int x = 0;
		int y = 0;
		int z = 1;
		for (int i = 1; i < 9; i++) {
			for (int t = 1; t < 9; t++) {
				buildButtons(x, y, t, i, z);
				z++;
				x += 45;
			}
			x = 0;
			y += 45;
		}
		LOGGER.info("Successfully built the field!");
		LOGGER.info("Drawing lines...");
		// draw game field lines
		for (int l = 0; l <= 360; l += 45) {
			Line line = new Line(0, 0, 0, 360);
			line.setLayoutX(l);
			buttonPane.getChildren().add(line);
			Line line2 = new Line(0, 0, 360, 0);
			buttonPane.getChildren().add(line2);
			line2.setLayoutY(l);
		}
		resetGlobalVars();
		LOGGER.info("Successfully drew lines!");
		LOGGER.info("Initialization finished!");
		LOGGER.info(BasicGameFunctionsHelper.getPrintBar());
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
	private void buildButtons(int x, int y, int t, int i, int z) {
		buttons[z] = new Button();
		buttonPane.getChildren().add(buttons[z]);
		buttons[z].setLayoutX(x);
		buttons[z].setLayoutY(y);
		buttons[z].setPrefWidth(45);
		buttons[z].setPrefHeight(45);
		buttons[z].setPadding(new Insets(0));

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

	/**
	 * Function that starts if a player clicks on a certain (idx related) button
	 * (game field)
	 * 
	 * @param idx identifies the button (game field) the player clicked on
	 */
	private void clickOnField(int idx) {
		LOGGER.info("User [{}] clicks on Button [{}]", getActivePlayer().getName(), idx);

		// no button selected --> user wants to select a field
		if (!buttonSelected()) {
			selectFigure(idx);
			return;
		}

		// save old and new position
		int oldX = BasicGameFunctionsHelper.giveXY(selectedButton[0])[0];
		int newX = BasicGameFunctionsHelper.giveXY(idx)[0];
		int oldY = BasicGameFunctionsHelper.giveXY(selectedButton[0])[1];
		int newY = BasicGameFunctionsHelper.giveXY(idx)[1];

		LOGGER.info("User [{}] wants to move his selected figure from [{}|{}] (val={}) to [{}|{}] (val={})",
				getActivePlayer().getName(), oldX, oldY, getVal(oldX, oldY), newX, newY, getVal(newX, newY));

		// field already selected, player tries to make a move
		if (!tryMove(oldX, oldY, newX, newY, getActivePlayer())) {
			// show information
			infoUser("Can not move player!\nInvalid move!");

			LOGGER.warn("Cannot perform move! Invalid action: field blocked or invalid movement.");

			// unselect button
			unselectButton();
			return;
		}

		// move seems to be valid --> make the move
		makeMove(oldX, oldY, newX, newY, getActivePlayer());

		// deselect button
		unselectButton();

		// check if the game has ended
		if (checkEnd()) {
			gameActive = false;
			return;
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
		int x = BasicGameFunctionsHelper.giveXY(idx)[0];
		int y = BasicGameFunctionsHelper.giveXY(idx)[1];

		if (BasicGameFunctionsHelper.isPlayerField(x, y, gamefield, getActivePlayer().getId())) {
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
	 */
	private void unselectButton() {
		LOGGER.info("Removed field selection on [{}].", selectedButton[0]);
		buttons[selectedButton[0]].setStyle(Player.getNonSelection());
		selectedButton[0] = 0;
		selectedButton[1] = 0;
	}

	/**
	 * Checks if the move to the new field is valid (does check the field, actually
	 * moves nothing)
	 * 
	 * @param oldX figures old x position
	 * @param oldY figures old y position
	 * @param newX figures new x position
	 * @param newY figures new y position
	 * @return true or false, depending on if the move is valid or not (depends not
	 *         on if the position is blocked)
	 */
	private boolean tryMove(int oldX, int oldY, int newX, int newY, Player player) {
		// check if the field to move to is blocked
		if (checkIfFieldBlocked(newX, newY, player))
			return false;

		// check for correct direction
		if (!BasicGameFunctionsHelper.isValidDirection(oldX, oldY, newX, newY, getVal(oldX, oldY), player))
			return false;

		// check for correct distance && surrounding enemy
		if (!BasicGameFunctionsHelper.isValidDistance(oldX, oldY, newX, newY, gamefield, player))
			return false;

		// check king jump
		return (BasicGameFunctionsHelper.isValidJump(oldX, oldY, newX, newY, gamefield, player));
	}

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

		gamefield[newX][newY] = getVal(oldX, oldY);
		gamefield[oldX][oldY] = 0;

		// check if the player gets a queen
		if (newY == player.getQueenLine() && gamefield[newX][newY] < 3)
			gamefield[newX][newY] = player.getId() + 2;

		// remove enemy if jump over
		removeEnemyOnMove(oldX, oldY, newX, newY, player);

		setPlayers();
		LOGGER.info("Valid move, [x:{},y:{}] is now val=0 and [x:{},y:{}] is now val={}", oldX, oldY, newX, newY,
				BasicGameFunctionsHelper.giveIndex(newX, newY));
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
		while (dist >= 0) {
			dist--;
			x += xDir;
			y += yDir;
			if (isPlayerField(x, y, getOppositePlayer(player))) {
				gamefield[x][y] = 0;
				getOppositePlayer(player).removeFigure();
				LOGGER.info("Removed enemy figure on x: {}, y: {}", x, y);
				return;
			}
		}

	}

	/**
	 * Returns the absolute value of z.
	 * 
	 * @param z
	 */
	public int abs(int z) {
		return BasicGameFunctionsHelper.abs(z);
	}

	/**
	 * Function to indicate whether this is the referred players field or not.
	 * 
	 * @param posX   the position x to be checked
	 * @param posY   the position y to be checked
	 * @param player the corresponding player to be checked
	 * 
	 * @return true if this is a field of the referred player, false if not
	 */
	private boolean checkIfFieldBlocked(int x, int y, Player player) {
		return BasicGameFunctionsHelper.checkIfFieldBlocked(x, y, gamefield, player);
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
		return BasicGameFunctionsHelper.isPlayerField(x, y, gamefield, player.getId());
	}

	/**
	 * Visually updates active status and figures left (with name).
	 */
	private void updateActiveLabel() {

		// update name and figures left visually
		player1LeftLabel.setText(player1.getName() + " has left: " + player1.getFiguresLeft());
		player2LeftLabel.setText(player2.getName() + " has left: " + player2.getFiguresLeft());

		// update active status visually
		active1Label.setBackground(player1.getStatusBackground());
		active2Label.setBackground(player2.getStatusBackground());

	}

	/**
	 * User clicks on start button to either start or restart the game.
	 */
	public void startButtonClick() {
		if (gameActive) {
			LOGGER.info("{} clicked on reset. Ending the game!", getActivePlayer().getName());
			startButton.setText(BUTTON_START_TEXT);
			gameActive = false;
			doubleButton.setDisable(true);
			infoLabel.setText("PRESS START");
			player1.setActive(false);
			player2.setActive(false);
			resetGlobalVars();
			updateActiveLabel();
			setPlayers();
		} else {
			LOGGER.info("Starting the game...");
			startButton.setText("RE" + BUTTON_START_TEXT);
			infoLabel.setText("LET'S PLAY");
			gameActive = true;
			doubleButton.setDisable(false);
			setPlayers();
			setRandomPlayerActive();
			// activity label
			updateActiveLabel();
			LOGGER.info("The game has started with players 1=[{}], 2=[{}] - {} starts!", player1.getName(),
					player2.getName(), getActivePlayer().getId());
		}
	}

	/**
	 * Checks if the game should end.</br>
	 * Therefore checks if the are figures of each player left. </br>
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
			PopUp popUp = new PopUp();
			popUp.createWinningPopUp("Player: " + winner.getName() + "won");
			popUp.showPopUp();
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
		if (player == player1)
			return player2;
		else
			return player1;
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
		return null;
	}

	/**
	 * Function to return the field value of a game-field
	 * 
	 * @param x position x in gamefield array
	 * @param y position y in gamefield array
	 * 
	 * @return -1 if out of bound, or gamefield[x][y] value
	 */
	private int getVal(int x, int y) {
		if (x < 1 || x > 8 || y < 1 || y > 8)
			return -1;
		else
			return gamefield[x][y];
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
	 * Checks if there is any button selected or not
	 * 
	 * @return
	 */
	public boolean buttonSelected() {
		return (selectedButton[0] != 0 && selectedButton[1] != 0);
	}

	/**
	 * Checks, based on given button index, whether a button is selected or not
	 * 
	 * @param idx
	 * @return
	 */
	public boolean buttonSelected(int idx) {
		return (selectedButton[0] == idx);
	}

	/**
	 * Sets the players on the game field (arranges the rights colors to the right
	 * buttons)
	 */
	private void setPlayers() {
		int z = 1;
		for (int y = 1; y < 9; y++) {
			for (int x = 1; x < 9; x++) {
				setBackgrounds(x, y, z);

				buttons[z].setStyle(Player.getNonSelection());
				buttons[z].setGraphic(null);

				// 3 should do the same like 1
				switch (gamefield[x][y]) {
				case 3:
					buttons[z].setBackground(player1.getQueenBackground());
				case 1:
					buttons[z].setGraphic(new ImageView(ImageProvider.getPlayer1IMG()));
					break;

				case 4:
					buttons[z].setBackground(player2.getQueenBackground());
				case 2:
					buttons[z].setGraphic(new ImageView(ImageProvider.getPlayer2IMG()));
					break;

				default:
					break;
				}
				z++;
			}
		}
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
		if (y % 2 == 0) {
			if (x % 2 == 0) {
				buttons[z].setBackground(WHITE);
			} else {
				buttons[z].setBackground(BLACK);
			}
		} else {
			if (x % 2 == 0) {
				buttons[z].setBackground(BLACK);
			} else {
				buttons[z].setBackground(WHITE);
			}
		}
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
		gamefield = BasicGameFunctionsHelper.createGamefield();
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
		PopUp playerSet = new PopUp();
		playerSet.createInputPopUp("Player1", "Player2");
		List<Optional<String>> players = playerSet.showInputPopUp();
		player1 = new Player(1, players.get(0));
		player2 = new Player(2, players.get(1));

		updateActiveLabel();
	}

	/**
	 * Sets one of the two players active
	 */
	private void setRandomPlayerActive() {
		SecureRandom rnd = new SecureRandom();
		if (rnd.nextInt(2) == 0) {
			player1.setActive(true);
			player2.setActive(false);
		} else {
			player1.setActive(false);
			player2.setActive(true);
		}

	}

	/**
	 * Shows an information pop up
	 * 
	 * @param msg the Message to be shown
	 */
	private void infoUser(String msg) {
		PopUp info = new PopUp();
		info.createInfoPopUp(msg);
		info.showPopUp();
	}

	/**
	 * Checks whether the last player is able to do a double jump or not</br>
	 * 
	 * @return Index of qualified (selected button)
	 */
	public int checkDoubleJump() {
		int x = lastMove[2];
		int y = lastMove[3];

		if (gamefield[x][y] == 3 || gamefield[x][y] == 4) {
			infoUser("Kings shall not double jump!");
			return 0;
		}

		if (gamefield[x][y] == getActivePlayer().getId() || gamefield[x][y] == getActivePlayer().getId() + 2) {
			if (getActivePlayer().getId() == 1) {
				if ((gamefield[x + 1][y + 1] == 2 || gamefield[x + 1][y + 1] == 4)
						|| (gamefield[x - 1][y + 1] == 2 || gamefield[x - 1][y + 1] == 4)) {
					return BasicGameFunctionsHelper.giveIndex(x, y);
				}
			} else {
				if ((gamefield[x + 1][y - 1] == 1 || gamefield[x + 1][y - 1] == 3)
						|| (gamefield[x - 1][y - 1] == 1 || gamefield[x - 1][y - 1] == 3)) {
					return BasicGameFunctionsHelper.giveIndex(x, y);
				}
			}
		}
		return 0;
	}

	public void doubleButtonClick() {
		switchPlayer();
		int var = checkDoubleJump();
		if (var > 0 && var < 82) {
			// selectButton
			selectedButton[0] = var;
			selectedButton[1] = getActivePlayer().getId();
			// visually
			if (selectedButton[1] == 1)
				buttons[var].setStyle(player1.getSelection());
			if (selectedButton[1] == 2)
				buttons[var].setStyle(player2.getSelection());
		} else {
			switchPlayer();
			infoUser("No double jump possible!");
			return;
		}
	}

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
