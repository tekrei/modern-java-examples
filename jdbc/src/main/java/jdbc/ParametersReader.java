package jdbc;

import java.io.InputStream;
import java.util.Properties;

/**
 * This class will read database parameters
 * 
 * @author tekrei
 * 
 */
public class ParametersReader {

	/**
	 * This method returns the database parameters from parameters file
	 * 
	 * @return Database parameters
	 */
	public static Parameters readParameters() {
		// We need Properties class
		Properties defaultProps = new Properties();
		try {
			try (InputStream input = ParametersReader.class.getResourceAsStream("/vt.properties")) {
				if (input == null) {
					throw new IllegalStateException("Missing JDBC resource: vt.properties");
				}
				defaultProps.load(input);
			}
		} catch (Exception e) {
			System.err.println("Error: " + e.getMessage());
		}
		// Let's create an object from parameters read from file
		return new Parameters(
				defaultProps.getProperty("jdbc.driver"),
				defaultProps.getProperty("jdbc.url"),
				defaultProps.getProperty("jdbc.user"),
				defaultProps.getProperty("jdbc.password"));
	}
}
