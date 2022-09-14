package de.ifdgmbh.mad.SimpleDraughts.main;

import de.ifdgmbh.mad.SimpleDraughts.exceptions.SettingsCreateException;
import de.ifdgmbh.mad.SimpleDraughts.helper.ScreenResolution;
import de.ifdgmbh.mad.SimpleDraughts.helper.SettingsHelper;
import javafx.geometry.Insets;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;

import java.util.LinkedList;
import java.util.List;

public class Settings {

    public static final ScreenResolution STANDARD_RES = new ScreenResolution("STANDARD", 510, 500);

    public static final LinkedList<ScreenResolution> RESOLUTIONS = new LinkedList<>(List.of(
            STANDARD_RES,
            new ScreenResolution("PAL1", 768, 576),
            new ScreenResolution("SVGA", 800, 600),
            new ScreenResolution("SVGA2", 1024, 576),
            new ScreenResolution("XGA", 1024, 768),
            new ScreenResolution("HD", 1280, 720),
            new ScreenResolution("WXGA", 1280, 768),
            new ScreenResolution("WXGA", 1280, 800),
            new ScreenResolution("SXGA", 1280, 1024),
            new ScreenResolution(1366, 768),
            new ScreenResolution("SXGA+", 1400, 1050),
            new ScreenResolution(1440, 900),
            new ScreenResolution("HD+", 1600, 900),
            new ScreenResolution("UXGA", 1600, 1200),
            new ScreenResolution("WXGA+", 1680, 1050),
            new ScreenResolution("Full HD", 1920, 1080)
    ));

    public static int PLAYER_1_ID = 1;
    public static int PLAYER_2_ID = 2;

    public static int PLAYER_1_QUEEN = PLAYER_1_ID + 2;
    public static int PLAYER_2_QUEEN = PLAYER_2_ID + 2;

    public static String PLAYER_1_DEFAULT = "Player " + PLAYER_1_ID;
    public static String PLAYER_2_DEFAULT = "Player " + PLAYER_2_ID;

    public static int STANDARD_GAMEFIELD_SIZE = 8;

    public static final int STANDARD_BUTTON_SIZE = 45;

    public static String SELECTION_BORDER_WIDTH = "-fx-border-width: 4px;";

    public static final String BUTTON_START_TEXT = "START GAME";
    public static final String BUTTON_RESTART_TEXT = "RE" + BUTTON_START_TEXT;

    public static final Background BLACK = new Background(new BackgroundFill(Color.BLACK, null, new Insets(0)));
    public static final Background WHITE = new Background(new BackgroundFill(Color.WHITE, null, new Insets(0)));

    /**
     * insets for all buttons with pictures
     */
    public static final Insets BUTTON_INSETS_PICTURE = new Insets(0);

    public static final Color STANDARD_COLOR_1 = Color.AQUA;
    public static final Color STANDARD_COLOR_2 = Color.FIREBRICK;

    private static final Settings STANDARD = new Settings(STANDARD_RES, STANDARD_COLOR_1, STANDARD_COLOR_2, 0, false, false, 8, 8);

    private static Settings CUSTOM;

    private static Settings create(final ScreenResolution res, final Color player1, final Color player2, final int timer, final boolean manualSwitch, final boolean adjustFiguresToSize, final int width, final int height) throws SettingsCreateException {
        if (width % 2 != 0) {
            throw new SettingsCreateException("Width has to be dividable by zero!");
        }
        if (height % 2 != 0) {
            throw new SettingsCreateException("Height has to be dividable by zero!");
        }
        return new Settings(res, player1, player2, timer, manualSwitch, adjustFiguresToSize, width, height);
    }

    private Settings(final ScreenResolution res, final Color player1, final Color player2, final int timer, final boolean manualSwitch, final boolean adjustFiguresToSize, final int fieldWidth, final int fieldHeight) {
        this.WINDOW_WIDTH = res.getWidth();
        this.WINDOW_HEIGHT = res.getHeight();
        this.PLAYER_1_SELECTION_COLOR = String.format("-fx-border-color: %s;", SettingsHelper.toHexString(player1));
        this.PLAYER_2_SELECTION_COLOR = String.format("-fx-border-color: %s;", SettingsHelper.toHexString(player2));
        this.GAME_FIELD_WIDTH = fieldWidth;
        this.GAME_FIELD_HEIGHT = fieldHeight;
        this.TIMER = timer;
        this.MANUAL_SWITCH = manualSwitch;
        this.START_FIGURES = ((adjustFiguresToSize ? this.GAME_FIELD_HEIGHT : STANDARD_GAMEFIELD_SIZE) - 2) / 2 * ((adjustFiguresToSize ? this.GAME_FIELD_WIDTH : STANDARD_GAMEFIELD_SIZE) / 2);
    }

    public static Settings get() {
        return CUSTOM == null ? STANDARD : CUSTOM;
    }

    public static Settings getStandard() {
        return STANDARD;
    }

    public static String setSettings(final ScreenResolution res, final Color player1, final Color player2, final String timer, final boolean manualSwitch, final boolean adjustFiguresToSize, final String fieldSize) {
        try {
            int width = SettingsHelper.extractWidthFields(fieldSize);
            int height = SettingsHelper.extractHeightFields(fieldSize);
            int time = SettingsHelper.extractTime(timer);
            CUSTOM = Settings.create(res, player1, player2, time, manualSwitch, adjustFiguresToSize, width, height);
        } catch (SettingsCreateException e) {
            return e.getMessage();
        }
        return "Settings successfully applied.";
    }

    public final Color PLAYER_1_QUEEN_COLOR = Color.SKYBLUE;
    public final Color PLAYER_2_QUEEN_COLOR = Color.INDIANRED;

    public final String PLAYER_1_SELECTION_COLOR;
    public final String PLAYER_2_SELECTION_COLOR;

    public final int START_FIGURES;

    /**
     * Number of fields in X direction
     */
    public final int GAME_FIELD_WIDTH;
    /**
     * Number of fields in Y direction
     */
    public final int GAME_FIELD_HEIGHT;

    public final int WINDOW_WIDTH;

    public final int WINDOW_HEIGHT;

    public final int TIMER;

    public final boolean MANUAL_SWITCH;
}
