package de.ifdgmbh.mad.SimpleDraughts.helper;

import de.ifdgmbh.mad.SimpleDraughts.exceptions.SettingsCreateException;
import de.ifdgmbh.mad.SimpleDraughts.main.Settings;
import javafx.scene.paint.Color;

public class SettingsHelper {
    private static final DraughtsLogger LOGGER = DraughtsLogger.createLogger(SettingsHelper.class);

    public static int extractWidthFields(String fieldSize) throws SettingsCreateException {
        if (fieldSize.length() < 3)
            return 8;

        try {
            return Integer.parseInt(removeEmpty(fieldSize).toUpperCase().split("X")[0]);
        } catch (Exception e) {
            LOGGER.warn("Error parsing custom number of fields in width ({})! {}", fieldSize, e);
            throw new SettingsCreateException("Failed parsing custom number of fields for width!");
        }
    }

    public static int extractHeightFields(String fieldSize) throws SettingsCreateException {
        if (fieldSize.length() < 3)
            return 8;

        try {
            return Integer.parseInt(removeEmpty(fieldSize).toUpperCase().split("X")[1]);
        } catch (Exception e) {
            LOGGER.warn("Error parsing custom number of fields in height ({})! {}", fieldSize, e);
            throw new SettingsCreateException("Failed parsing custom number of fields for height!");
        }
    }

    public static String removeEmpty(String str) {
        return str.replaceAll(" ", "");
    }

    public static int extractTime(String time) throws SettingsCreateException {
        try {
            return Integer.parseInt(time);
        } catch (NumberFormatException e) {
            LOGGER.warn("Error parsing time: " + time + " {}", e);
            throw new SettingsCreateException("Failed parsing custom round time!");
        }
    }

    public static ScreenResolution getByName(final String name) {
        return Settings.RESOLUTIONS.stream().filter(res -> res.getName().equals(name)).findFirst().orElse(null);
    }

    public static ScreenResolution getByRes(final String res) {
        return Settings.RESOLUTIONS.stream().filter(r -> r.getResolution().equals(res)).findFirst().orElse(null);
    }

    private static String format(double val) {
        String in = Integer.toHexString((int) Math.round(val * 255));
        return in.length() == 1 ? "0" + in : in;
    }

    public static String toHexString(Color value) {
        return "#" + (format(value.getRed()) + format(value.getGreen()) + format(value.getBlue()) + format(value.getOpacity()))
                .toUpperCase();
    }

}
