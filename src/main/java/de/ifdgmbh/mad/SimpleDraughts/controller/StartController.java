/*
 * Copyright (c) 2021 iFD GmbH Chemnitz http://www.ifd-gmbh.com
 */
package de.ifdgmbh.mad.SimpleDraughts.controller;

import de.ifdgmbh.mad.SimpleDraughts.helper.DraughtsLogger;
import de.ifdgmbh.mad.SimpleDraughts.helper.FileProvider;
import de.ifdgmbh.mad.SimpleDraughts.helper.FxmlOpener;
import de.ifdgmbh.mad.SimpleDraughts.helper.PopUpProvider;
import de.ifdgmbh.mad.SimpleDraughts.interfaces.IController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Class for starting form of simple draughts game.
 *
 * @author MAD
 */
public class StartController implements IController {
    /**
     * Container for all elements
     */
    @FXML
    private AnchorPane mainPane;
    /**
     * close button
     */
    @FXML
    private Button closeButton;
    /**
     * button to start the game/ open the game
     */
    @FXML
    private Button startButton;
    /**
     * button to display the help message
     */
    @FXML
    private Button helpButton;
    /**
     * minimize button
     */
    @FXML
    private Button minButton;
    /**
     * text field to get the timer seconds
     */
    @FXML
    private TextField timerField;
    /**
     * activates the switch player button
     */
    @FXML
    private RadioButton switchPlayerSelect;
    /**
     * activates the timer
     */
    @FXML
    private RadioButton timerSelect;
    /**
     * Label that plays the role of a title bar
     */
    @FXML
    private Label topBar;
    /**
     * title of the menu
     */
    @FXML
    private Label titleLabel;
    /**
     * player1 coin on menu
     */
    @FXML
    private ImageView image1;
    /**
     * player2 coin on menu
     */
    @FXML
    private ImageView image2;

    /**
     * indicates if the animation should play
     */
    private boolean animate = false;

    /**
     * color stops for title animation
     */
    private static final Stop[] STOPS = new Stop[]{new Stop(0, Color.ORANGE), new Stop(0.5, Color.GOLD),
            new Stop(1, Color.YELLOW)};

    private static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(StartController.class);

    @Override
    public void initVariable(String value) {
        // nothing
    }

    @Override
    public void initialize() {
        animate = true;
        startAnimation();
    }

    public void startButtonClick() {
        LOGGER.info("Trying to start the game...");
        try {
            FxmlOpener newFXML = new FxmlOpener(FileProvider.getGameFileURL(), 0, null,
                    Objects.requireNonNull(FileProvider.getGameStyleFileURL()).toString());

            if (timerSelect.isSelected() && !isValidTimer()) {
                PopUpProvider decision = PopUpProvider.createDecisionPopUp("Invalid time input. Please stay within 2 to 999!\nTimer is now set to 60 seconds.\nContinue?");
                if (!decision.showPopUp()) {
                    LOGGER.info("Stopping the starting process, due to user decision!");
                    return;
                }
            }

            newFXML.setInitialValue(buildInitString());

            // open
            if (!newFXML.open())
                LOGGER.error("Error on opening file!");
            else {
                LOGGER.info("Success... closing start window...");
                animate = false;
                Stage current = (Stage) mainPane.getScene().getWindow();
                current.close();
            }
        } catch (Exception e) {
            LOGGER.error("Exception: {} -> {}", e.getClass().getName(), e.getMessage());
            infoUser("A problem occurred!\nCannot start game.");
        }

    }

    /**
     * Format: |00|00|000|</br>
     * 01 - true</br>
     * 00 - false</br>
     * --> |switch|timer|time|
     *
     * @return initialization string
     */
    private String buildInitString() {
        StringBuilder initialString = new StringBuilder();
        if (switchPlayerSelect.isSelected()) {
            initialString.append("01");
            LOGGER.info("Enabling switch player button...");
        } else {
            initialString.append("00");
            LOGGER.info("Disabling switch player button...");
        }
        if (timerSelect.isSelected()) {
            initialString.append("01");
            LOGGER.info("Enabling timer...");
        } else {
            initialString.append("00");
            LOGGER.info("No timer set.");
        }

        initialString.append(getValidTimer());
        LOGGER.info("Timer set to {} seconds.", initialString.substring(4));

        return initialString.toString();
    }

    /**
     * Checks for correct user input for timer.
     *
     * @return the user input or 60 (if bad input or out of range)
     */
    private String getValidTimer() {
        String timer = "";
        if (timerSelect.isSelected())
            try {
                int time = Integer.parseInt(timerField.getText());
                if (time <= 1 || time > 999)
                    throw new NumberFormatException("Out of valid range!");

                timer = "" + time;
            } catch (NumberFormatException e) {
                LOGGER.info("Setting timer to 60 seconds.");
                return "060";
            }

        while (timer.length() < 3) {
            timer = "0" + timer;
        }

        return timer;
    }

    /**
     * Checks for correct user input for timer.
     *
     * @return true or false, depending on the validity of user input
     */
    private boolean isValidTimer() {
        try {
            int time = Integer.parseInt(timerField.getText());
            if (time <= 0 || time > 999)
                throw new NumberFormatException("Out of valid range!");
        } catch (NumberFormatException e) {
            LOGGER.info("Invalid input [{}] for timer.", timerField.getText());
            return false;
        }
        return true;
    }

    /**
     * Starts the animation of title and figure pictures
     */
    private void startAnimation() {
        Thread animation = new Thread(() -> {
            int[] dir = {1};
            boolean left = false;

            while (animate) {
                if (dir[0] >= 292)
                    left = true;
                if (dir[0] <= 0)
                    left = false;

                if (left)
                    dir[0] -= 1;
                else
                    dir[0] += 1;

                final boolean right = !left;
                Platform.runLater(() -> {
                    image1.setRotate(dir[0]);
                    image2.setRotate(dir[0]);
                    image1.setX(dir[0]);
                    image2.setX(dir[0]);
                    updateTimerLabel(dir[0], right);
                });

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    LOGGER.error("Timer Thread interrupted! - {}", e.getMessage());
                }
            }
            LOGGER.warn("Stopped animation!");
        });
        animation.start();
        LOGGER.info("Started animation");
    }

    /**
     * Changes the style of the title based on z.
     *
     * @param z Variable that refers to a certain look of the title.
     */
    private void updateTimerLabel(int z, boolean right) {
        // max of proportional gradient / max of counter (z)
        double var = 0.00342465753;

        LinearGradient gradient;
        if (right)
            gradient = new LinearGradient(0, 0, 1 - var * z, 1 - var * z, true, CycleMethod.REFLECT, STOPS);
        else
            gradient = new LinearGradient(var * z, var * z, 0, 0, true, CycleMethod.REFLECT, STOPS);

        titleLabel.setTextFill(gradient);
    }

    public void helpButtonClick() {
        String helpString = "- Help -\n" + "- Welcome to Simple Draughts -\n\n" +
                "Switch player: enables a button to switch the player manually\n" +
                "Timer: enables the timer\n" +
                "Valid time: 2 to 999 seconds\n\n" +
                "Note:\n\n" +
                "-you can skip a double jump by switching player\n" +
                "-you can always enable or disable the timer, therefore click on timer in game\n" +
                "-you can import and export a gamefield, this might restart the game\n ";

        infoUser(helpString);
    }

    /**
     * Shows an information pop up
     *
     * @param msg the Message to be shown
     */
    private void infoUser(String msg) {
        PopUpProvider.createInfoPopUp(msg).showPopUp();
    }

    /**
     * Click on minimize button
     */
    public void minButtonClick() {
        Stage tempStage = (Stage) mainPane.getScene().getWindow();
        tempStage.setIconified(true);
    }

    /**
     * Button to close the application
     */
    public void closeButtonClick() {
        Stage temp = (Stage) mainPane.getScene().getWindow();

        animate = false;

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

    public void settingsButtonClick() {
        LOGGER.info("Trying to start the settings menu...");
        try {
            FxmlOpener newFXML = new FxmlOpener(FileProvider.getSettingsFileURL(), 0, null,
                    Objects.requireNonNull(FileProvider.getSettingsStyleURL()).toString());

            // open
            if (!newFXML.open())
                LOGGER.error("Error on opening file!");
            else {
                LOGGER.info("Success... closing start window...");
                animate = false;
                Stage current = (Stage) mainPane.getScene().getWindow();
                current.close();
            }
        } catch (Exception e) {
            LOGGER.error("Exception: {} -> {}", e.getClass().getName(), e.getMessage());
            infoUser("A problem occured!\nCannot start game.");
        }
    }
}
