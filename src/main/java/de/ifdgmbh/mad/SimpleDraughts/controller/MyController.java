package de.ifdgmbh.mad.SimpleDraughts.controller;

import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyController {
	@FXML
	AnchorPane mypane, buttonPane;
	@FXML
	Button[] buttons;
	@FXML
	Button minButton, closeButton;
	@FXML
	Button startButton, doubleButton;
	@FXML
	Label player1LeftLabel, player2LeftLabel;
	@FXML
	Label active1Label, active2Label, topBar;
	@FXML
	Label infoLabel;

	Background black, white;
	Background player1D, player2D;
	Background red = new Background(new BackgroundFill(Color.RED, null, null));
	Background green = new Background(new BackgroundFill(Color.GREEN, null, null));

	int[][] game_field;

	/**
	 * [0]=ButtonIndex (1...64) </br>
	 * [1]=PlayerInfo (1,2) </br>
	 * zeroes mean no selected button
	 */
	int[] selectedButton = { 0, 0 };

	/**
	 * [0]=x </br>
	 * [1]=y
	 */
	int[] lastMove = { 0, 0 };

	// active player
	boolean player1_active = false;
	boolean player2_active = false;

	// figures left
	int p1Left = 12;
	int p2Left = 12;

	boolean game_active = false;

	// selectedButtonStyles
	String player1SelectedButton = "-fx-border-color: #2AB4FF; -fx-border-width: 4px;";
	String palyer2SelectedButton = "-fx-border-color: #FE2B2B; -fx-border-width: 4px;";
	String playerNonSelectedButton = "-fx-border-color: #000000; -fx-border-width: 0px;";
	
	String player1 = "Player 1";
	String player2 = "Player 2";
	
	public void initialize() {
		popUp(false, true, "");
		// activity label
		active1Label.setBackground(green);
		active2Label.setBackground(red);
		// set all Buttons
		doubleButton.setDisable(true);
		buttons = new Button[82];
		int x = 0;
		int y = 0;
		int z = 1;
		for (int i = 1; i < 9; i++) {
			for (int t = 1; t < 9; t++) {
				buttons[z] = new Button();
				buttonPane.getChildren().add(buttons[z]);
				buttons[z].setLayoutX(x);
				buttons[z].setLayoutY(y);
				buttons[z].setPrefWidth(45);
				buttons[z].setPrefHeight(45);
				buttons[z].setPadding(new Insets(0));
				white = new Background(new BackgroundFill(Color.WHITE, null, buttons[1].getInsets()));
				black = new Background(new BackgroundFill(Color.BLACK, null, buttons[1].getInsets()));
				if (i % 2 == 0) {
					if (t % 2 == 0) {
						buttons[z].setBackground(white);
					} else {
						buttons[z].setBackground(black);
					}
				} else {
					if (t % 2 == 0) {
						buttons[z].setBackground(black);
					} else {
						buttons[z].setBackground(white);
					}
				}
				buttons[z].setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
				final int var = z;
				buttons[z].setOnMouseClicked(new EventHandler<MouseEvent>() {
					@Override
					public void handle(MouseEvent event) {
						if (!game_active) {
							popUp(false, false, "Please start the game!");
							return;
						}
						if (buttonSelected()) {
							// player tries to make a move
							if (!movePlayer(var)) { // move invalid
								popUp(false, false, "Can not move player!");
								// deselect button
								selectedButton[0] = 0;
								selectedButton[1] = 0;
								return;
							}
							// move valid
							// safe last move
							lastMove[0] = giveXY(var)[0];
							lastMove[1] = giveXY(var)[1];
							// deselect button
							selectedButton[0] = 0;
							selectedButton[1] = 0;
							// end the move --> switch player
							switchPlayer();
							// check if the game has ended
							if (checkEnd()) {
								game_active = false;
								return;
							}
						} else if (!buttonSelected()) {
							// player wants to select a button to make a move later
							// correct button clicked?
							int tempx = giveXY(var)[0];
							int tempy = giveXY(var)[1];
							if ((game_field[tempx][tempy] == 1 || game_field[tempx][tempy] == 3)
									&& getActivePlayer() == 1) {
							} else if ((game_field[tempx][tempy] == 2 || game_field[tempx][tempy] == 4)
									&& getActivePlayer() == 2) {
							} else if (game_field[tempx][tempy] <= 0) {
								// nothing as player clicked on no player field
							} else {
								popUp(false, false, "Wrong button! (Player: " + getActivePlayer() + " is active!)");
								return;
							}

							selectedButton[0] = var;
							selectedButton[1] = getActivePlayer();
							// check for mistake
							if (selectedButton[1] == -1) {
								popUp(false, false, "No active player!");
								return;
							}
							// select button visually
							if (selectedButton[1] == 1)
								buttons[var].setStyle(player1SelectedButton);
							if (selectedButton[1] == 2)
								buttons[var].setStyle(palyer2SelectedButton);
						}
					}
				});
				z++;
				x += 45;
			}
			x = 0;
			y += 45;
		}
		// player 1 king
		player1D = new Background(new BackgroundFill(Color.DARKBLUE, null, buttons[1].getInsets()));
		// player 2 king
		player2D = new Background(new BackgroundFill(Color.DARKRED, null, buttons[1].getInsets()));
		// draw game field lines
		for (int l = 0; l <= 360; l += 45) {
			Line line = new Line(0, 0, 0, 360);
			line.setLayoutX(l);
			buttonPane.getChildren().add(line);
			Line line2 = new Line(0, 0, 360, 0);
			buttonPane.getChildren().add(line2);
			line2.setLayoutY(l);
		}
	}

	/**
	 * Switches the active player visually
	 */
	protected void updateActiveLabel() {
		if (active1Label.getBackground().equals(red)) {
			active1Label.setBackground(green);
			active2Label.setBackground(red);
		} else {
			active1Label.setBackground(red);
			active2Label.setBackground(green);
		}
	}

	public void startButtonClick() {
		if (game_active) {
			startButton.setText("START GAME");
			game_active = false;
			doubleButton.setDisable(true);
			active1Label.setBackground(red);
			infoLabel.setText("PRESS START");
			lastMove[0] = 0;
			lastMove[1] = 0;
			prepareGameField();
			setPlayers();
		} else {
			startButton.setText("RESTART GAME");
			infoLabel.setText("LET'S PLAY");
			game_active = true;
			doubleButton.setDisable(false);
			p1Left = 12;
			p2Left = 12;
			player1LeftLabel.setText(player1+" has left: " + p1Left);
			player2LeftLabel.setText(player2+" has left: " + p2Left);
			prepareGameField();
			setPlayers();
			player1_active = true;
			// activity label
			active1Label.setBackground(green);
			active2Label.setBackground(red);
		}
	}

	/**
	 * Tries to move the selected field to the field according to idx (ButtonIndex)
	 * 
	 * @param idx
	 * @return
	 */
	public boolean movePlayer(int idx) {
		boolean success = false;

		// current field position
		int button_pos_x = giveXY(selectedButton[0])[0];
		int button_pos_y = giveXY(selectedButton[0])[1];
		// position the player wants to move to
		int move_pos_x = giveXY(idx)[0];
		int move_pos_y = giveXY(idx)[1];

		// player1 can only move down (except king)
		// player2 can only move up (except king)
		// 3 different move cases
		if (game_field[button_pos_x][button_pos_y] == 1) {// player1
			// 4 possible cases --> down left & right + free or not
			if (move_pos_x == button_pos_x - 1 && move_pos_y == button_pos_y + 1) { // left down
				if (game_field[button_pos_x - 1][button_pos_y + 1] == 0) {// free?
					game_field[button_pos_x][button_pos_y] = 0;
					game_field[move_pos_x][move_pos_y] = 1;
					success = true;
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x + 1 && move_pos_y == button_pos_y + 1) { // right down
				if (game_field[button_pos_x + 1][button_pos_y + 1] == 0) {// free?
					game_field[button_pos_x][button_pos_y] = 0;
					game_field[move_pos_x][move_pos_y] = 1;
					success = true;
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x - 2 && move_pos_y == button_pos_y + 2) { // left down over enemy
				if (game_field[button_pos_x - 2][button_pos_y + 2] == 0) {// free?
					if (game_field[button_pos_x - 1][button_pos_y + 1] == 2
							|| game_field[button_pos_x - 1][button_pos_y + 1] == 4) {// enemy there to jump over?
						// kill enemy
						p2Left--;
						player2LeftLabel.setText(player2+" has left: " + p2Left);
						game_field[button_pos_x - 1][button_pos_y + 1] = 0;
						// move player
						game_field[button_pos_x][button_pos_y] = 0;
						game_field[move_pos_x][move_pos_y] = 1;
						success = true;
					} else {
						success = false;
					}
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x + 2 && move_pos_y == button_pos_y + 2) { // right down over enemy
				if (game_field[button_pos_x + 2][button_pos_y + 2] == 0) {// free?
					if (game_field[button_pos_x + 1][button_pos_y + 1] == 2
							|| game_field[button_pos_x + 1][button_pos_y + 1] == 4) {// enemy there to jump over?
						// kill enemy
						p2Left--;
						player2LeftLabel.setText(player2+" has left: " + p2Left);
						game_field[button_pos_x + 1][button_pos_y + 1] = 0;
						// move player
						game_field[button_pos_x][button_pos_y] = 0;
						game_field[move_pos_x][move_pos_y] = 1;
						success = true;
					} else {
						success = false;
					}
				} else {
					success = false;
				}
			}
			// player2
		} else if (game_field[button_pos_x][button_pos_y] == 2) {
			if (move_pos_x == button_pos_x - 1 && move_pos_y == button_pos_y - 1) { // left up
				if (game_field[button_pos_x - 1][button_pos_y - 1] == 0) {// free?
					game_field[button_pos_x][button_pos_y] = 0;
					game_field[button_pos_x - 1][button_pos_y - 1] = 2;
					success = true;
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x + 1 && move_pos_y == button_pos_y - 1) { // right up
				if (game_field[button_pos_x + 1][button_pos_y - 1] == 0) {// free?
					game_field[button_pos_x][button_pos_y] = 0;
					game_field[button_pos_x + 1][button_pos_y - 1] = 2;
					success = true;
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x - 2 && move_pos_y == button_pos_y - 2) { // left up over enemy
				if (game_field[button_pos_x - 2][button_pos_y - 2] == 0) {// free?
					if (game_field[button_pos_x - 1][button_pos_y - 1] == 1
							|| game_field[button_pos_x - 1][button_pos_y - 1] == 3) {// enemy there to jump over?
						// kill enemy
						p1Left--;
						player1LeftLabel.setText(player1+" has left: " + p1Left);
						game_field[button_pos_x - 1][button_pos_y - 1] = 0;
						// move player
						game_field[button_pos_x][button_pos_y] = 0;
						game_field[move_pos_x][move_pos_y] = 2;
						success = true;
					} else {
						success = false;
					}
				} else {
					success = false;
				}
			} else if (move_pos_x == button_pos_x + 2 && move_pos_y == button_pos_y - 2) { // right up over enemy
				if (game_field[button_pos_x + 2][button_pos_y - 2] == 0) {// free?
					if (game_field[button_pos_x + 1][button_pos_y - 1] == 1
							|| game_field[button_pos_x + 1][button_pos_y - 1] == 3) {// enemy there to jump over?
						// kill enemy
						p1Left--;
						player1LeftLabel.setText(player1+" has left: " + p1Left);
						game_field[button_pos_x + 1][button_pos_y - 1] = 0;
						// move player
						game_field[button_pos_x][button_pos_y] = 0;
						game_field[move_pos_x][move_pos_y] = 2;
						success = true;
					} else {
						success = false;
					}
				} else {
					success = false;
				}
			}
		} else if (game_field[button_pos_x][button_pos_y] == 3 || game_field[button_pos_x][button_pos_y] == 4) {// king
			if (move_pos_x > 8 || move_pos_x < 1 || move_pos_y > 8 || move_pos_y < 1) { // move within the game field?
				success = false;
			} else {
				// valid direction ?
				int tempx = button_pos_x - move_pos_x;
				if (tempx < 0)
					tempx = tempx * (-1);
				int tempy = button_pos_y - move_pos_y;
				if (tempy < 0)
					tempy = tempy * (-1);
				if (tempx == tempy) {// valid move direction
					if (game_field[move_pos_x][move_pos_y] == 0) {// is field free?
						// get if player moves left or right and up or down
						boolean right = false;
						boolean left = false;
						boolean up = false;
						boolean down = false;
						if (button_pos_y > move_pos_y) {
							up = true;
						} else {
							down = true;
						}
						if (button_pos_x > move_pos_x) {
							left = true;
						} else {
							right = true;
						}
						int enemies = 0;
						int team = 0;
						int enemy_x = 0, enemy_y = 0;
						for (int i = 1; i < tempx; i++) { // we'll check tempx-1 or tempy-1 fields
							// separate into player 1 and 2
							if (up && left) {
								if (game_field[button_pos_x - i][button_pos_y - i] == getActivePlayer()|| game_field[button_pos_x - i][button_pos_y - i] == getActivePlayer()+2) {
									team++;
								} else if (game_field[button_pos_x - i][button_pos_y - i] == getInActivePlayer()||game_field[button_pos_x - i][button_pos_y - i] == getInActivePlayer()+2 ) {
									enemies++;
									enemy_x = button_pos_x - i;
									enemy_y = button_pos_y - i;
								}
							} else if (up && right) {
								if (game_field[button_pos_x + i][button_pos_y - i] == getActivePlayer() || game_field[button_pos_x + i][button_pos_y - i] == getActivePlayer() +2) {
									team++;
								} else if (game_field[button_pos_x + i][button_pos_y - i] == getInActivePlayer() || game_field[button_pos_x + i][button_pos_y - i] == getInActivePlayer()+2) {
									enemies++;
									enemy_x = button_pos_x + i;
									enemy_y = button_pos_y - i;
								}
							} else if (down && right) {
								if (game_field[button_pos_x + i][button_pos_y + i] == getActivePlayer()||game_field[button_pos_x + i][button_pos_y + i] == getActivePlayer()+2) {
									team++;
								} else if (game_field[button_pos_x + i][button_pos_y + i] == getInActivePlayer()||game_field[button_pos_x + i][button_pos_y + i] == getInActivePlayer()+2) {
									enemies++;
									enemy_x = button_pos_x + i;
									enemy_y = button_pos_y + i;
								}
							} else if (down && left) {
								if (game_field[button_pos_x - i][button_pos_y + i] == getActivePlayer()||game_field[button_pos_x - i][button_pos_y + i] == getActivePlayer()+2) {
									team++;
								} else if (game_field[button_pos_x - i][button_pos_y + i] == getInActivePlayer()||game_field[button_pos_x - i][button_pos_y + i] == getInActivePlayer()+2) {
									enemies++;
									enemy_x = button_pos_x - i;
									enemy_y = button_pos_y + i;
								}
							}
						}
						if (team > 0 || enemies > 1) {
							// dont do the move
							success = false;
						} else {
							// do the move
							// kill enemy
							game_field[enemy_x][enemy_y] = 0;
							// move player
							game_field[button_pos_x][button_pos_y] = 0;
							game_field[move_pos_x][move_pos_y] = getActivePlayer() + 2;
							success = true;
						}
					} else {// field not free
						success = false;
					}
				} else {// invalid move direction
					success = false;
				}
			}
		}

		// player1 became king?
		if (move_pos_y == 8 && getActivePlayer() == 1 && success == true) {
			game_field[move_pos_x][move_pos_y] = 3;
		}
		// player2 became king?
		if (move_pos_y == 1 && getActivePlayer() == 2 && success == true) {
			game_field[move_pos_x][move_pos_y] = 4;
		}

		printField();
		setPlayers();

		if (success)
			return true;

		return false;
	}

	public boolean checkEnd() {
		int player1 = 0;
		int player2 = 0;
		for (int i = 1; i < 9; i++) {
			for (int k = 1; k < 9; k++) {
				if (game_field[k][i] == 1 || game_field[k][i] == 3) {
					player1++;
				} else if (game_field[k][i] == 2 || game_field[k][i] == 4) {
					player2++;
				}
			}
		}
		if (player1 == 0) {
			// player 2 won
			popUp(true, false, "2");
			return true;
		} else if (player2 == 0) {
			// player 1 won
			popUp(true, false, "1");
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Returns the currently inactive player
	 * 
	 * @return
	 */
	public int getInActivePlayer() {
		if (player1_active)
			return 2;
		if (player2_active)
			return 1;
		return -1;
	}

	/**
	 * Returns the currently active player
	 * 
	 * @return
	 */
	public int getActivePlayer() {
		if (player1_active)
			return 1;
		if (player2_active)
			return 2;
		return -1;
	}

	/**
	 * prints the current game field</br>
	 * 1,3 = Player 1</br>
	 * 2,4 = Player 2</br>
	 * -1 = Frame</br>
	 * 0 = No player
	 */
	public void printField() {
		for (int g = 0; g < 10; g++) {
			for (int h = 0; h < 10; h++) {
				System.out.print(game_field[h][g] + "\t");
			}
			System.out.println();
		}
	}

	/**
	 * Switches the active player state to the other player
	 */
	public void switchPlayer() {
		if (player1_active) {
			player1_active = false;
			player2_active = true;
		} else {
			player1_active = true;
			player2_active = false;
		}
		updateActiveLabel();
	}

	/**
	 * Checks if there is any button selected or not
	 * 
	 * @return
	 */
	public boolean buttonSelected() {
		if (selectedButton[0] == 0 && selectedButton[1] == 0) {
			return false;
		}
		return true;
	}

	/**
	 * Checks, based on given button index, whether a button is selected or not
	 * 
	 * @param idx
	 * @return
	 */
	public boolean buttonSelected(int idx) {
		if (selectedButton[0] == idx) {
			return true;
		}
		return false;
	}

	/**
	 * Function to return the index of a button with given game_field coordinates
	 * 
	 * @param x
	 * @param y
	 * @return
	 */
	public int giveIndex(int x, int y) {
		if (x % 8 == 0) {
			return (x * y);
		} else {
			y -= 1;
			return ((y * 8) + x);
		}
	}

	/**
	 * Function to return the coordinates from game_field, according to given button
	 * index </br>
	 * [0]= x value </br>
	 * [1]= y value </br>
	 * 
	 * @param idx
	 * @return int[2]
	 */
	public int[] giveXY(int idx) {
		int[] val = new int[2];
		if (idx % 8 == 0) {
			int y = idx / 8;
			int x = 8;
			val[0] = x;
			val[1] = y;
			return val;
		} else {
			int y = (idx / 8);
			int x = idx - (y * 8);
			y++;
			val[0] = x;
			val[1] = y;
			return val;
		}
	}

	/**
	 * Sets the players on the game field (arranges the rights colors to the right
	 * buttons)
	 */
	public void setPlayers() {
		int z = 1;
		for (int i = 1; i < 9; i++) {
			for (int k = 1; k < 9; k++) {
				if (i % 2 == 0) {
					if (k % 2 == 0) {
						buttons[z].setBackground(white);
					} else {
						buttons[z].setBackground(black);
					}
				} else {
					if (k % 2 == 0) {
						buttons[z].setBackground(black);
					} else {
						buttons[z].setBackground(white);
					}
				}
				buttons[z].setStyle(playerNonSelectedButton);
				buttons[z].setGraphic(null);
				if (game_field[k][i] == 1) {
					// buttons[z].setBackground(player1);
					buttons[z].setGraphic(new ImageView(new Image(
							getClass().getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player1.png").toString())));
				} else if (game_field[k][i] == 2) {
					// buttons[z].setBackground(player2);
					buttons[z].setGraphic(new ImageView(new Image(
							getClass().getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player2.png").toString())));
				} else if (game_field[k][i] == 3) {
					buttons[z].setBackground(player1D);
					buttons[z].setGraphic(new ImageView(new Image(
							getClass().getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player1.png").toString())));
				} else if (game_field[k][i] == 4) {
					buttons[z].setBackground(player2D);
					buttons[z].setGraphic(new ImageView(new Image(
							getClass().getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player2.png").toString())));
				}
				z++;
			}
		}
	}

	/**
	 * Pops up a new window with certain game information
	 */
	public void popUp(boolean win, boolean input, String info) {
		Stage popUp = new Stage();
		popUp.initModality(Modality.APPLICATION_MODAL);
		popUp.setMinHeight(200);
		popUp.setMinWidth(300);
		popUp.getIcons()
				.add(new Image(getClass().getResource("/de/ifdgmbh/mad/SimpleDraughts/images/player1.png").toString()));
		Label label = new Label();
		label.setFont(new Font("Berlin Sans FB", 20));
		label.setTextAlignment(TextAlignment.CENTER);
		label.setStyle("-fx-text-fill: linear-gradient(to top, #ffcc00, #fbff02);");
		VBox vBox = new VBox();
		if (win) {
			popUp.setTitle("Game Over!");
			if (player1_active)
				label.setText("Player " + player2 + " won!\nThank you for playing, have a nice day!");
			if (player2_active)
				label.setText("Player " + player1 + " won!\nThank you for playing, have a nice day!");
			vBox.getChildren().add(label);
		} else if (input) {
			label.setText("Enter Name:");
			TextField text1 = new TextField();
			text1.setPromptText("Player 1");
			text1.setFont(label.getFont());
			Label label2 = new Label("Enter Name:");
			label2.setStyle(label.getStyle());
			label2.setFont(label.getFont());
			TextField text2 = new TextField();
			text2.setPromptText("Player 2");
			text2.setFont(label.getFont());
			Button button = new Button("Proceed");
			button.setFont(label.getFont());
			button.setStyle(startButton.getStyle());
			button.setOnMouseClicked(new EventHandler<MouseEvent>() {
				@Override
				public void handle(MouseEvent event) {
					player1 = text1.getText().trim();
					player2 = text2.getText().trim();
					popUp.close();
				}
			});
			vBox.getChildren().addAll(label, text1, label2, text2, button);
		} else {
			vBox.getChildren().add(label);
			popUp.setTitle("Attention");
			label.setText("" + info);
		}

		vBox.setStyle(
				"-fx-background-color: radial-gradient(center 50.0% 50.0%, radius 100.0%, #242424, #434343, #898989);");
		vBox.setAlignment(Pos.CENTER);
		Scene scene = new Scene(vBox);
		popUp.setScene(scene);
		popUp.showAndWait();
	}

	/**
	 * Creates an int[][] array representing the game field </br>
	 * -1 represents the frame of the game field </br>
	 * 0 represents no player </br>
	 * 1 represents player 1 </br>
	 * 2 represents player 2 </br>
	 * 3 represents player 1, king </br>
	 * 4 represents player 2, king
	 */
	public void prepareGameField() {
		game_field = new int[10][10];

		for (int y = 1; y < 9; y++) {
			for (int x = 1; x < 9; x++) {
				if (y % 2 == 0) {
					if (x % 2 == 0) {
						game_field[x][y] = 0;
					} else {
						if (y < 4) {
							game_field[x][y] = 1;
						} else if (y > 5) {
							game_field[x][y] = 2;
						}
					}
				} else {
					if (x % 2 == 0) {
						if (y < 4) {
							game_field[x][y] = 1;
						} else if (y > 5) {
							game_field[x][y] = 2;
						}
					} else {
						game_field[x][y] = 0;
					}
				}
			}
		}

		// print field && initialize the frame with -1 (0, 9)
		for (int g = 0; g < 10; g++) {
			for (int h = 0; h < 10; h++) {
				if (g == 0 || g == 9) {
					game_field[h][g] = -1;
				}
				if (h == 0 || h == 9) {
					game_field[h][g] = -1;
				}
				System.out.print(game_field[h][g] + "\t");
			}
			System.out.println();
		}
	}

	/**
	 * Checks whether the last player is able to do a double jump or not</br>
	 * 
	 * @return Index of qualified (selected button)
	 */
	public int checkDoubleJump() {
		int x = lastMove[0];
		int y = lastMove[1];

		if (game_field[x][y]==3||game_field[x][y]==4) {
			popUp(false,false,"Kings shall not double jump!");
			return 0;
		}
		
		if (game_field[x][y] == getActivePlayer() || game_field[x][y] == getActivePlayer() + 2) {
			if (getActivePlayer() == 1) {
				if ((game_field[x + 1][y + 1] == 2 || game_field[x + 1][y + 1] == 4)
						|| (game_field[x - 1][y + 1] == 2 || game_field[x - 1][y + 1] == 4)) {
					return giveIndex(x, y);
				}
			} else {
				if ((game_field[x + 1][y - 1] == 1 || game_field[x + 1][y - 1] == 3)
						|| (game_field[x - 1][y - 1] == 1 || game_field[x - 1][y - 1] == 3)) {
					return giveIndex(x, y);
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
			selectedButton[1] = getActivePlayer();
			// visually
			if (selectedButton[1] == 1)
				buttons[var].setStyle(player1SelectedButton);
			if (selectedButton[1] == 2)
				buttons[var].setStyle(palyer2SelectedButton);
		} else {
			switchPlayer();
			popUp(false, false, "No double jump possible!");
			return;
		}
	}

	public void minButtonClick() {
		Stage tempStage = (Stage) mypane.getScene().getWindow();
		tempStage.setIconified(true);
	}

	public void closeButtonClick() {
		Stage temp = (Stage) mypane.getScene().getWindow();
		temp.close();
		System.exit(0);
	}
}
