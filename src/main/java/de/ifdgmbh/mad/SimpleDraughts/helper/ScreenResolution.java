package de.ifdgmbh.mad.SimpleDraughts.helper;

public class ScreenResolution {
    private final String name;
    private final String resolution;
    private final int width;
    private final int height;

    public ScreenResolution(final String name, final int width, final int height) {
        this.name = name;
        this.resolution = String.format("%sx%s", width, height);
        this.width = width;
        this.height = height;
    }

    public ScreenResolution(final int width, final int height) {
        this.resolution = String.format("%sx%s", width, height);
        this.name = this.resolution;
        this.width = width;
        this.height = height;
    }

    @Override
    public String toString() {
        return name.equals(resolution) ? name : String.format("%s (%s)", name, resolution);
    }

    public String getName() {
        return name;
    }

    public String getResolution() {
        return resolution;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
