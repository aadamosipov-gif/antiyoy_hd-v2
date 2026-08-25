package yio.tro.onliyoy;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Deterministic build metadata generated from the authoritative Gradle properties. */
public final class BuildInfo {

    public static final String VERSION;
    public static final String UPSTREAM_COMMIT;

    static {
        Properties properties = loadProperties();
        VERSION = require(properties, "version");
        UPSTREAM_COMMIT = require(properties, "upstreamCommit");
    }

    private BuildInfo() {
    }


    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = BuildInfo.class.getResourceAsStream("build-info.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing generated build-info.properties");
            }
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read generated build metadata", e);
        }
    }


    private static String require(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing build metadata property: " + key);
        }
        return value;
    }

    public static String getDisplayVersion() {
        return "Antiyoy HD " + VERSION + " (upstream " + UPSTREAM_COMMIT.substring(0, 7) + ")";
    }
}
