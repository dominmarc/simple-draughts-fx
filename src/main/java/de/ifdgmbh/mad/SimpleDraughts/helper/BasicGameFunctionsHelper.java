/* 
 * Copyright (c) 2021 iFD  Chemnitz http://www.ifd-.com
 */
package de.ifdgmbh.mad.SimpleDraughts.helper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.ifdgmbh.mad.SimpleDraughts.players.Player;

/**
 * Helper Class for draughts game by MAD
 * 
 * @author MAD
 * @author iFD
 */
public class BasicGameFunctionsHelper {

	private static final Logger LOGGER = LoggerFactory.getLogger(BasicGameFunctionsHelper.class);

	private static final String BAR = "==============================================";

	/**
	 * Constructor
	 */
	private BasicGameFunctionsHelper() {
		// we don't need to construct objects of this class
	}

	/**
	 * Checks if the new position is free to move to (just this field)
	 * 
	 * @param x         figures new x position
	 * @param y         figures new y position
	 * @param gamefield 2d-int array representing the current gamefield situation
	 * @param player    object to identify the related player
	 * @return true if the field is blocked, false if it is not blocked
	 */
	public static boolean checkIfFieldBlocked(int x, int y, int[][] gamefield, Player player) {
		if (x > 9 || y > 9 || x < 0 || y < 0)
			return true;

		return (gamefield[x][y] != 0);
	}

	/**
	 * Just checks for up and down permission.</br>
	 * Player 1 should only move down.</br>
	 * Player 2 should only move up.</br>
	 * Both can go up and down with their queens.
	 * 
	 * @param oldX     x position of the old field
	 * @param oldY     y position of the old field
	 * @param newX     x position of the new field
	 * @param newY     y position of the new field
	 * @param fieldVal the value of the old field
	 * @param player   the player that wants to move
	 * 
	 * @return true if the direction is correct, false if not
	 */
	public static boolean isValidDirection(int oldX, int oldY, int newX, int newY, int fieldVal, Player player) {
		// queen movement is valid in both up and down direction
		if (fieldVal == 3 || fieldVal == 4)
			return true;

		if (player.getId() == 1) {
			return (oldY < newY);

		} else if (player.getId() == 2) {
			return (oldY > newY);

		} else {
			return false;
		}
	}

	/**
	 * Checks if the distance is valid.</br>
	 * Checks if the move is diagonal (distance of x' and y' should be the
	 * same).</br>
	 * 
	 * @param oldX      x position of the old field
	 * @param oldY      y position of the old field
	 * @param newX      x position of the new field
	 * @param newY      y position of the new field
	 * @param gamefield 2d int array that represents the gamefield and its values
	 * @param player    the player that wants to move
	 * 
	 * @return true or false
	 */
	public static boolean isValidDistance(int oldX, int oldY, int newX, int newY, int[][] gamefield, Player player) {
		int xDist = newX - oldX;
		int yDist = newY - oldY;

		// get abs value
		if (xDist < 0)
			xDist *= (-1);

		if (yDist < 0)
			yDist *= (-1);

		// only diagonal moves require the same distance to x and y
		if (xDist != yDist)
			return false;

		// queen movement is valid in both up and down direction
		if (gamefield[oldX][oldY] == 3 || gamefield[oldX][oldY] == 4)
			return true;

		// biggest distance is 2 (1 jump over enemy)
		if (xDist > 2)
			return false;

		// normal move
		if (xDist == 1)
			return true;

		// jump over (distance = 2), is there someone to jump over?
		xDist = newX - oldX;
		yDist = newY - oldY;

		return (isPlayerField((oldX + (xDist / 2)), (oldY + (yDist / 2)), gamefield, getOpponentID(player)));
	}

	/**
	 * This is just relevant for queen jumps so any other figure will pass this
	 * immediately.</br>
	 * Checks whether the jump is valid or not.</br>
	 * Therefore looks if there are too many enemies to jump over.</br>
	 * 
	 * @param oldX      x position of the old field
	 * @param oldY      y position of the old field
	 * @param newX      x position of the new field
	 * @param newY      y position of the new field
	 * @param gamefield 2d int array that represents the gamefield and its values
	 * @param player    the player that wants to move
	 * 
	 * @return true if it is valid, false if not
	 */
	public static boolean isValidJump(int oldX, int oldY, int newX, int newY, int[][] gamefield, Player player) {
		if (gamefield[oldX][oldY] < 3)
			return true;

		// distances to new position
		int xDist = newX - oldX;
		int yDist = newY - oldY;

		// moving directions
		int xDir = xDist / abs(xDist);
		int yDir = yDist / abs(yDist);

		int dist = abs(xDist); // doesn't matter if x or yDist as they have to be the same

		// distance of 1 jumps not over enemy
		if (dist == 1)
			return true;

		int enemyCounter = 0;

		// go through all the fields within the distance and kill the enemy
		// note that there can only be one enemy in the way (otherwise move would be
		// invalid) so kill the first and continue
		while (dist >= 0) {
			dist--;
			int x = oldX + xDir;
			int y = oldY + yDir;
			if (isPlayerField(x, y, gamefield, getOpponentID(player))) {
				enemyCounter++;
				if (enemyCounter > 1)
					return false;
			}
		}

		return true;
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
	public static int[][] createGamefield() {
		int[][] gamefield = new int[10][10];

		for (int y = 1; y < 9; y++) {
			for (int x = 1; x < 9; x++) {
				if (y % 2 == 0) {
					if (x % 2 == 0) {
						gamefield[x][y] = 0;
					} else {
						if (y < 4) {
							gamefield[x][y] = 1;
						} else if (y > 5) {
							gamefield[x][y] = 2;
						}
					}
				} else {
					if (x % 2 == 0) {
						if (y < 4) {
							gamefield[x][y] = 1;
						} else if (y > 5) {
							gamefield[x][y] = 2;
						}
					} else {
						gamefield[x][y] = 0;
					}
				}
			}
		}

		// print field && initialize the frame with -1 (0, 9)
		for (int g = 0; g < 10; g++) {
			for (int h = 0; h < 10; h++) {
				if (g == 0 || g == 9) {
					gamefield[h][g] = -1;
				}
				if (h == 0 || h == 9) {
					gamefield[h][g] = -1;
				}
			}
		}

		return gamefield;
	}

	/**
	 * Returns the absolute value of z.
	 * 
	 * @param z
	 */
	public static int abs(int z) {
		if (z < 0)
			z = z * (-1);

		return z;
	}

	private static int getOpponentID(Player player) {
		if (player.getId() == 1)
			return 2;
		else
			return 1;
	}

	/**
	 * Function to indicate whether this is the referred players field or not.
	 * 
	 * @param posX      the position x to be checked
	 * @param posY      the position y to be checked
	 * @param gamefield 2d-int array representing the current gamefield situation
	 * @param player    the id of the corresponding player to be checked
	 * @return true if this is a field of the referred player, false if not
	 */
	public static boolean isPlayerField(int x, int y, int[][] gamefield, int player) {
		int fieldVal = 0;
		if (x > 8 || x < 0 || y > 8 || y < 0)
			return false;

		if (player == 0)
			return false;

		fieldVal = gamefield[x][y];

		return (((fieldVal == 1 || fieldVal == 3) && player == 1) || ((fieldVal == 2 || fieldVal == 4) && player == 2));

	}

	/**
	 * Function to return the index of a button with given game_field coordinates
	 * 
	 * @param x
	 * @param y
	 * @return
	 */
	public static int giveIndex(int x, int y) {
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
	public static int[] giveXY(int idx) {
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

	public static String getPrintBar() {
		return BAR;
	}
}
