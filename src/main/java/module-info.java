module SimpleDraughts {
	exports de.ifdgmbh.mad.SimpleDraughts.main;
	exports de.ifdgmbh.mad.SimpleDraughts.controller;
	

	requires transitive javafx.graphics;
	requires javafx.base;
	requires transitive javafx.controls;
	requires javafx.fxml;
	requires java.desktop;
	
	opens de.ifdgmbh.mad.SimpleDraughts.controller;
}