package sk.ukf.exam.support;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class TestConfig {
    public final String baseUrl;
    public final String email;
    public final String password;
    public final String displayName;
    public final String browser;
    public final boolean headless;
    public final Duration timeout;
    public final String driverPath;
    public final String browserBinary;

    public static TestConfig load() {
        return from(System.getProperties(), System.getenv(), loadProperties());
    }
    private static Properties loadProperties() {
        Properties local = new Properties();
        Path path = Path.of("config", "test.properties");
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException(
                    "Chýba config/test.properties. Skopírujte config/test.example.properties.");
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            local.load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Nepodarilo sa načítať " + path.toAbsolutePath(), e);
        }
        return local;
    }
    public static TestConfig from(Properties system, Map<String, String> environment, Properties local) {
        return new TestConfig(system, environment, local);
    }
    private TestConfig(Properties system, Map<String, String> env, Properties local) {
        baseUrl = normalizeBaseUrl(value(system, env, local, "base.url", "BASE_URL", ""));
        email = required(value(system, env, local, "test.email", "TEST_EMAIL", ""), "test.email / TEST_EMAIL").trim();
        password = required(value(system, env, local, "test.password", "TEST_PASSWORD", ""), "test.password / TEST_PASSWORD");
        displayName = required(
                value(system, env, local, "test.displayName", "TEST_DISPLAY_NAME", ""),
                "test.displayName / TEST_DISPLAY_NAME").trim();
        browser = value(system, env, local, "browser", "BROWSER", "chrome").trim().toLowerCase(Locale.ROOT);
        if (!Set.of("chrome", "edge", "firefox").contains(browser)) {
            throw new IllegalArgumentException("browser musí byť chrome, edge alebo firefox.");
        }
        headless = bool(value(system, env, local, "headless", "HEADLESS", "false"), "headless");
        int seconds;
        try {
            seconds = Integer.parseInt(value(system, env, local, "timeout.seconds", "TIMEOUT_SECONDS", "15").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("timeout.seconds musí byť celé číslo 1 až 120.", e);
        }
        if (seconds < 1 || seconds > 120) {
            throw new IllegalArgumentException("timeout.seconds musí byť 1 až 120.");
        }
        timeout = Duration.ofSeconds(seconds);
        driverPath = value(system, env, local, "driver.path", "DRIVER_PATH", "").trim();
        browserBinary = value(system, env, local, "browser.binary", "BROWSER_BINARY", "").trim();
    }
    private static String value(Properties system, Map<String, String> env, Properties local,
                                String key, String envKey, String fallback) {
        if (system.containsKey(key)) return system.getProperty(key);
        if (env.containsKey(envKey)) return env.get(envKey);
        return local.getProperty(key, fallback);
    }
    private static String required(String input, String name) {
        if (input == null || input.isBlank() || input.stripLeading().startsWith("SEM_")) {
            throw new IllegalArgumentException(
                    "Doplňte " + name + " v config/test.properties.");
        }
        return input;
    }
    private static boolean bool(String input, String key) {
        if ("true".equalsIgnoreCase(input.trim())) return true;
        if ("false".equalsIgnoreCase(input.trim())) return false;
        throw new IllegalArgumentException(key + " musí mať hodnotu true alebo false.");
    }
    public static String normalizeBaseUrl(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("base.url je prázdna");
        }
        String trimmed = input.trim();
        if (trimmed.contains("example.invalid") || trimmed.contains("SEM_")) {
            throw new IllegalArgumentException(
                    "Nastavte base.url");
        }
        URI uri;
        try {
            uri = URI.create(trimmed);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Neplatná base.url.", e);
        }
        String scheme = uri.getScheme();
        if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                || uri.getHost() == null
                || uri.getUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null) {
            throw new IllegalArgumentException(
                    "base.url musí byť HTTP(S) adresa");
        }
        String result = uri.toASCIIString();
        String path = uri.getPath() == null ? "" : uri.getPath();
        boolean looksLikeFile = path.matches(".*\\.[A-Za-z0-9]+$");
        if (!looksLikeFile && !result.endsWith("/")) {
            result = result + "/";
        }
        return result;
    }
}
