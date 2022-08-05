/*
 * Copyright (c) 2021 iFD  Chemnitz http://www.ifd-.com
 */
package de.ifdgmbh.mad.SimpleDraughts.helper;

import de.ifdgmbh.mad.SimpleDraughts.main.Settings;
import de.ifdgmbh.mad.SimpleDraughts.players.Player;
import javafx.stage.FileChooser;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Helper Class for draughts game by MAD
 *
 * @author MAD
 * @author iFD
 */
public class BasicGameFunctionsHelper {

    private static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(BasicGameFunctionsHelper.class);

    private static final String BAR = "==============================================";

    /**
     * Constructor
     */
    private BasicGameFunctionsHelper() {
        // we don't need to construct objects of this class
    }

    /**
     * Exports the current game field to a file
     *
     * @param game_field game field array
     * @return the result of saving the game field array to a file
     */
    public static String tryExport(final int[][] game_field, final Player player) {
        LOGGER.info("User wants to export the game_field...");

        // create dialog
        Path gameFile;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save your file!");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Gamefield", "*.field"));

        // open dialog
        File saveFile = fileChooser.showSaveDialog(null);
        // check if dialog returned something
        if (saveFile == null) {
            LOGGER.warn("User selected no file!");
            return "No file selected!";
        }
        // ensure existence
        gameFile = saveFile.toPath();
        if (!Files.exists(gameFile)) {
            try {
                Files.createFile(gameFile);
            } catch (IOException e) {
                LOGGER.error("Error saving file: [{}] = {}: {}", gameFile.getFileName(), e.getClass().getName(),
                        e.getMessage());
                return "Error on saving file!";
            }
        }
        // write to created file
        try (BufferedWriter buffW = Files.newBufferedWriter(gameFile, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            buffW.write(buildFieldString(game_field));
            buffW.write(player != null ? String.valueOf(player.getId()) : "1");
            LOGGER.info("Successfully saved file: {}", gameFile.getFileName());
            return ("Successfully saved file: " + gameFile.getFileName());
        } catch (IOException e) {
            // Buffered writer problem
            LOGGER.error("Error on writing to file: [{}] = {}: {}", gameFile, e.getClass().getName(), e.getMessage());
            return ("Error on writing to your specified file!\nYou might try a different location!");
        }
    }

    /**
     * @param game_field game field array
     * @return a String representing the game field array
     */
    public static String buildFieldString(int[][] game_field) {
        if (game_field == null)
            return "null";

        if (game_field.length == 0)
            return "0";

        StringBuilder field = new StringBuilder();
        for (int g = 0; g <= Settings.GAME_FIELD_HEIGHT + 1; g++) {
            for (int h = 0; h <= Settings.GAME_FIELD_WIDTH + 1; h++) {
                field.append(game_field[h][g]).append(" ");
            }
            field.append("\n");
        }
        return field.toString();
    }

    /**
     * Checks whether the game_field is valid or not.
     *
     * @param game_field the game_field to check
     * @return true or false, depending on the validity of the game_field
     */
    public static boolean checkGamefieldValidity(int[][] game_field) {
        int player1 = 0;
        int player2 = 0;

        // check for not possible fields and add figures to a list
        for (int y = 1; y <= Settings.GAME_FIELD_HEIGHT; y++) {
            for (int x = 1; x <= Settings.GAME_FIELD_WIDTH; x++) {
                // check correct field (only black fields)
                if (y % 2 == 0) {
                    // black - white - black - white ....
                    if (x % 2 == 0)
                        if (game_field[x][y] != 0)
                            return false;
                } else {
                    // white - black - white - black ....
                    if (x % 2 != 0)
                        if (game_field[x][y] != 0)
                            return false;
                }

                // count figures
                if (game_field[x][y] == 1 || game_field[x][y] == 3) {
                    player1++;
                } else if (game_field[x][y] == 2 || game_field[x][y] == 4) {
                    player2++;
                }
            }
        }

        // too much or no player
        return player1 <= 12 && player2 <= 12 && player1 != 0 && player2 != 0;
    }

    /**
     * Checks if the new position is free to move to (just this field)
     *
     * @param x          figures new x position
     * @param y          figures new y position
     * @param game_field 2d-int array representing the current game_field situation
     * @return true if the field is blocked, false if it is not blocked
     */
    public static boolean checkIfFieldBlocked(int x, int y, int[][] game_field) {
        if (x > Settings.GAME_FIELD_WIDTH || y > Settings.GAME_FIELD_HEIGHT || x < 0 || y < 0)
            return true;

        return (game_field[x][y] != 0);
    }

    /**
     * Checks if the move to the new field is valid (does check the field, actually
     * moves nothing)
     *
     * @param oldX       figures old x position
     * @param oldY       figures old y position
     * @param newX       figures new x position
     * @param newY       figures new y position
     * @param game_field the current game_field
     * @param player     the player that the move refers to
     * @return true or false, depending on if the move is valid or not (depends not
     * on if the position is blocked)
     */
    public static boolean tryMove(int oldX, int oldY, int newX, int newY, int[][] game_field, Player player) {
        // check if the field to move to is blocked
        if (checkIfFieldBlocked(newX, newY, game_field)) {
            LOGGER.info("Field [{}|{}] is blocked!", newX, newY);
            return false;
        }
        // check for correct direction
        if (!BasicGameFunctionsHelper.isValidDirection(oldX, oldY, newX, newY, game_field[oldX][oldY], player)) {
            LOGGER.info("Invalid moving direction!");
            return false;
        }

        // check for correct distance && surrounding enemy
        if (!BasicGameFunctionsHelper.isValidDistance(oldX, oldY, newX, newY, game_field, player)) {
            LOGGER.info("Invalid moving distance!");
            return false;
        }

        // check king jump
        if (!BasicGameFunctionsHelper.isValidJump(oldX, oldY, newX, newY, game_field, player)) {
            LOGGER.info("Too many enemies in the way!");
            return false;
        }

        // if player is in double jump mode, he needs to again jump over an enemy
        // this needs to be possible as GameController.lookForDouble() should have checked it
        if (player.isDoubleJumpMode() && !didPassEnemy(oldX, oldY, newX, newY, game_field, player)) {
            LOGGER.info("Player in double jump mode needs to pass an enemy!");
            return false;
        }

        return true;
    }

    /**
     * Looks for a double jump opportunity of the referenced player.
     *
     * @param posX       the position x value to check
     * @param posY       the position y value to check
     * @param game_field the current game_field
     * @param player     that should be checked
     * @return true or false, depending on if the player has an available double
     * jump opportunity
     */
    public static boolean lookForDouble(int posX, int posY, int[][] game_field, Player player) {

        // go through all fields
        for (int y = 1; y <= Settings.GAME_FIELD_HEIGHT; y++) {
            for (int x = 1; x <= Settings.GAME_FIELD_WIDTH; x++) {
                // try a move to that field
                if (tryMove(posX, posY, x, y, game_field, player)) {
                    // check if you passed an enemy (you can max. pass 1, as isValidJump() in
                    // tryMove() permits more than one)
                    if (didPassEnemy(posX, posY, x, y, game_field, player))
                        return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks if the player kills an enemy figure with his move.
     *
     * @param oldX       his old position
     * @param oldY       his old position
     * @param newX       his new position
     * @param newY       his new position
     * @param game_field the current game_field
     * @param player     the player that makes the move
     * @return true or false, depending on if he kills an enemy figure or not
     */
    private static boolean didPassEnemy(int oldX, int oldY, int newX, int newY, int[][] game_field, Player player) {
        // distances to new position
        int xDist = newX - oldX;
        int yDist = newY - oldY;

        // moving directions
        int xDir = xDist / abs(xDist);
        int yDir = yDist / abs(yDist);

        int dist = abs(xDist); // doesn't matter if x or yDist as they have to be the same

        // distance of 1 jumps not over enemy
        if (dist == 1)
            return false;

        // go through all the fields within the distance and kill the enemy
        // note that there can only be one enemy in the way (otherwise move would be
        // invalid) so kill the first and continue
        int x = oldX;
        int y = oldY;
        while (dist > 0) {
            dist--;
            x += xDir;
            y += yDir;
            if (isPlayerField(x, y, game_field, getOpponentID(player))) {
                LOGGER.info("Double-jumpable enemy figure on x: {}, y: {}; moving to x: {}, y: {}", x, y, newX, newY);
                return true;
            }
        }
        return false;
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
     * @return true if the direction is correct, false if not
     */
    public static boolean isValidDirection(int oldX, int oldY, int newX, int newY, int fieldVal, Player player) {
        // only diagonal moves require the same distance to x and y
        if (abs((newX - oldX)) != abs((newY - oldY)))
            return false;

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
     * @param oldX       x position of the old field
     * @param oldY       y position of the old field
     * @param newX       x position of the new field
     * @param newY       y position of the new field
     * @param game_field 2d int array that represents the game_field and its values
     * @param player     the player that wants to move
     * @return true or false
     */
    public static boolean isValidDistance(int oldX, int oldY, int newX, int newY, int[][] game_field, Player player) {
        // get absolute value of distance
        int xDist = abs((newX - oldX));
        int yDist = abs((newY - oldY));

        // only diagonal moves require the same distance to x and y
        if (xDist != yDist)
            return false;

        // queen movement is valid in both up and down direction
        if (game_field[oldX][oldY] == 3 || game_field[oldX][oldY] == 4)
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

        return (isPlayerField((oldX + (xDist / 2)), (oldY + (yDist / 2)), game_field, getOpponentID(player)));
    }

    /**
     * This is just relevant for queen jumps so any other figure will pass this
     * immediately.</br>
     * Checks whether the jump is valid or not.</br>
     * Therefore, looks if there are too many enemies to jump over.</br>
     *
     * @param oldX       x position of the old field
     * @param oldY       y position of the old field
     * @param newX       x position of the new field
     * @param newY       y position of the new field
     * @param game_field 2d int array that represents the game_field and its values
     * @param player     the player that wants to move
     * @return true if it is valid, false if not
     */
    public static boolean isValidJump(int oldX, int oldY, int newX, int newY, int[][] game_field, Player player) {
        if (game_field[oldX][oldY] < 3)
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
        int x = oldX;
        int y = oldY;
        while (dist > 0) {
            dist--;
            x += xDir;
            y += yDir;
            if (isPlayerField(x, y, game_field, getOpponentID(player))) {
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
        int[][] game_field = new int[Settings.GAME_FIELD_WIDTH + 2][Settings.GAME_FIELD_HEIGHT + 2];

        for (int y = 1; y <= Settings.GAME_FIELD_HEIGHT; y++) {
            for (int x = 1; x <= Settings.GAME_FIELD_WIDTH; x++) {
                if (y % 2 == 0) {
                    if (x % 2 == 0)
                        game_field[x][y] = 0;
                    else {
                        if (y < 4)
                            game_field[x][y] = 1;
                        else if (y > 5)
                            game_field[x][y] = 2;
                    }
                } else {
                    if (x % 2 == 0) {
                        if (y < 4)
                            game_field[x][y] = 1;
                        else if (y > 5)
                            game_field[x][y] = 2;
                    } else
                        game_field[x][y] = 0;
                }
            }
        }

        // print field && initialize the frame with -1 (0, 9)
        for (int g = 0; g <= Settings.GAME_FIELD_HEIGHT + 1; g++) {
            for (int h = 0; h <= Settings.GAME_FIELD_WIDTH + 1; h++) {
                if (g == 0 || g == Settings.GAME_FIELD_HEIGHT + 1) {
                    game_field[h][g] = -1;
                }
                if (h == 0 || h == Settings.GAME_FIELD_WIDTH + 1) {
                    game_field[h][g] = -1;
                }
            }
        }

        return game_field;
    }

    /**
     * Returns the absolute value of z.
     *
     * @param z non-absolute value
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
     * @param x          the position x to be checked
     * @param y          the position y to be checked
     * @param game_field 2d-int array representing the current game_field situation
     * @param player     the id of the corresponding player to be checked
     * @return true if this is a field of the referred player, false if not
     */
    public static boolean isPlayerField(int x, int y, int[][] game_field, int player) {
        if (x > 8 || x < 0 || y > 8 || y < 0)
            return false;

        if (player == 0)
            return false;

        int fieldVal = game_field[x][y];

        return (((fieldVal == 1 || fieldVal == 3) && player == 1) || ((fieldVal == 2 || fieldVal == 4) && player == 2));

    }

    /**
     * Function to return the index of a button with given game_field coordinates
     *
     * @param x coordinate
     * @param y coordinate
     * @return calculated Button-Index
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
     * @param idx Button-Index
     * @return int[2]
     */
    public static int[] giveXY(int idx) {
        int[] val = new int[2];
        int y;
        int x;
        if (idx % 8 == 0) {
            y = idx / 8;
            x = 8;
        } else {
            y = (idx / 8);
            x = idx - (y * 8);
            y++;
        }
        val[0] = x;
        val[1] = y;
        return val;
    }

    public static String getPrintBar() {
        return BAR;
    }
}
