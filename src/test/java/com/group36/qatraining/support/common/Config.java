// Area: COMMON - environment settings
package com.group36.qatraining.support.common;

import io.github.cdimascio.dotenv.Dotenv;

import java.net.URI;
import java.util.Set;

public final class Config {
    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1");

    private Config() {
    }

    private static String get(String key, String defaultValue) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        String envVar = System.getenv(key);
        if (envVar != null && !envVar.isEmpty()) {
            return envVar;
        }
        String dotenvVal = DOTENV.get(key);
        if (dotenvVal != null && !dotenvVal.isEmpty()) {
            return dotenvVal;
        }
        return defaultValue;
    }

    public static String baseUrl() {
        return get("BASE_URL", "http://localhost:8080");
    }

    public static String adminUsername() {
        return get("ADMIN_USER", "admin");
    }

    public static String adminPassword() {
        return get("ADMIN_PASSWORD", "");
    }

    public static String clientUsername() {
        return get("CLIENT_USER", "user");
    }

    public static String clientPassword() {
        return get("CLIENT_PASSWORD", "");
    }

    public static boolean headless() {
        return !"false".equalsIgnoreCase(get("HEADLESS", "true"));
    }

    public static double slowMoMs() {
        String raw = get("SLOW_MO", "0").trim();
        try {
            double value = Double.parseDouble(raw);
            return value > 0 ? value : 0;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid SLOW_MO value (expected milliseconds >= 0): " + raw, e);
        }
    }

    public static boolean allowWrites() {
        return "true".equalsIgnoreCase(get("ALLOW_TEST_WRITES", "false"));
    }

    public static void requireWrites() {
        String host = URI.create(baseUrl()).getHost();
        if (!allowWrites() || host == null || !LOCAL_HOSTS.contains(host)) {
            throw new IllegalStateException(
                    "Use a dedicated local database; enable ALLOW_TEST_WRITES."
            );
        }
    }
}
