// Area: HLT - stops and starts the local MySQL service for the database outage case
package com.group36.qatraining.support.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.users_dashboard_health.UsersDashboardHealthApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.Assumptions;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public final class DatabaseService {
    private static final long RECOVERY_TIMEOUT_MS = 90_000;

    private DatabaseService() {
    }

    // Skips the scenario unless both commands are set (system property, environment variable or .env).
    public static void requireControl() {
        Assumptions.assumeTrue(
                command("DB_STOP_COMMAND") != null && command("DB_START_COMMAND") != null,
                "Skipped: set DB_STOP_COMMAND and DB_START_COMMAND to run the database outage case"
        );
        Config.requireWrites();
    }

    public static void stop() {
        run(command("DB_STOP_COMMAND"));
    }

    public static void start() {
        run(command("DB_START_COMMAND"));
    }

    // The service needs a moment to accept connections again, so poll the health endpoint.
    public static ApiResult<JsonNode> waitUntilUp(TestContext ctx) {
        long deadline = System.currentTimeMillis() + RECOVERY_TIMEOUT_MS;
        ApiResult<JsonNode> r = UsersDashboardHealthApi.health(ResponseHeaders.recordingApi(ctx));
        while (r.status() != 200 && System.currentTimeMillis() < deadline) {
            pause();
            r = UsersDashboardHealthApi.health(ResponseHeaders.recordingApi(ctx));
        }
        return r;
    }

    private static String command(String key) {
        String value = System.getProperty(key, System.getenv(key));
        if (value == null || value.isBlank()) {
            value = Dotenv.configure().ignoreIfMissing().load().get(key);
        }
        return value == null || value.isBlank() ? null : value;
    }

    private static void run(String command) {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        ProcessBuilder builder = windows
                ? new ProcessBuilder("cmd.exe", "/c", command)
                : new ProcessBuilder("sh", "-c", command);
        try {
            Process process = builder
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            if (!process.waitFor(60, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new IllegalStateException("Command failed (administrator terminal needed?): " + command);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot run: " + command, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted: " + command, e);
        }
    }

    private static void pause() {
        try {
            TimeUnit.SECONDS.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the database", e);
        }
    }
}
