package de.ifdgmbh.mad.SimpleDraughts.interfaces;

/**
 * Interface for all the fxml controllers.</br>
 * This ensures all the controller can accept a value from the previous
 * controller (@initVariable).
 * 
 * @author MAD
 *
 */
public interface IController {

	void initVariable(String value);

	void initialize();
}
