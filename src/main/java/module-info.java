module SimpleDraughts {
	exports de.ifdgmbh.mad.SimpleDraughts.main;
	exports de.ifdgmbh.mad.SimpleDraughts.controller;
	exports de.ifdgmbh.mad.SimpleDraughts.players;

	requires transitive javafx.graphics;
	requires javafx.base;
	requires transitive javafx.controls;
	requires javafx.fxml;
	requires java.desktop;

	opens de.ifdgmbh.mad.SimpleDraughts.controller;
	opens de.ifdgmbh.mad.SimpleDraughts.main;
    exports de.ifdgmbh.mad.SimpleDraughts.helper;
    opens de.ifdgmbh.mad.SimpleDraughts.helper;
    exports de.ifdgmbh.mad.SimpleDraughts.exceptions;
    opens de.ifdgmbh.mad.SimpleDraughts.exceptions;
}