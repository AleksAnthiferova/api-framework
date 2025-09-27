package restfulPetStore.api.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public final class Config {

	private static final String ENV = System.getProperty("env", "dev"); // default = dev
	private static final Properties PROPS = loadProperties();

	private static Properties loadProperties() {
		Properties props = new Properties();
		try {
			props.load(new FileInputStream("src/test/resources/environments/" + ENV + ".properties"));
		} catch (IOException e) {
			throw new RuntimeException("Failed to load config for environment: " + ENV, e);
		}
		return props;
	}

	/** Returns property value by key */
	public static String get(String key) {
		return PROPS.getProperty(key);
	}

	/** Base URL from environment properties */
	public static String baseUrl() {
		return PROPS.getProperty("baseUrl");
	}

	/** Username for basic auth (if needed) */
	public static String username() {
		return PROPS.getProperty("username");
	}

	/** Password for basic auth (if needed) */
	public static String password() {
		return PROPS.getProperty("password");
	}

	/** Request timeout in ms (default: 10000) */
	public static int timeoutMs() {
		return Integer.parseInt(PROPS.getProperty("requestTimeoutMs", "10000"));
	}

	/**
	 * If -Dmock=true is set, returns WireMock URL.
	 * Otherwise returns environment baseUrl.
	 */
	public static String effectiveBaseUrl() {
		String mockFlag = System.getProperty("mock", "false");
		if (Boolean.parseBoolean(mockFlag)) {
			return "http://localhost:8089";
		}
		return baseUrl();
	}
}
