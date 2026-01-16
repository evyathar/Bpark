package server;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class DbConfig {

    // Keep both names for compatibility with existing code
    public final String dbName;
    public final String name;

    public final String user;
    public final String password;
    public final String host;
    public final int port;

    public final boolean loadedFromFile;

    private DbConfig(String dbName, String user, String password, String host, int port, boolean loadedFromFile) {
        this.dbName = dbName == null ? "" : dbName.trim();
        this.name = this.dbName;

        this.user = user == null ? "" : user.trim();
        this.password = password == null ? "" : password.trim();
        this.host = (host == null || host.trim().isEmpty()) ? "localhost" : host.trim();
        this.port = port <= 0 ? 3306 : port;

        this.loadedFromFile = loadedFromFile;
    }

    // Factory used by existing code: DbConfig.of(...)
    public static DbConfig of(String dbName, String user, String password, String host, int port) {
        return new DbConfig(dbName, user, password, host, port, false);
    }

    // Optional helpers (sometimes used in other classes)
    public String getDbName() { return dbName; }
    public String getName() { return name; }
    public String getUser() { return user; }
    public String getPassword() { return password; }
    public String getHost() { return host; }
    public int getPort() { return port; }

    public boolean isValidForConnection() {
        return !name.isEmpty() && !user.isEmpty() && !password.isEmpty() && !host.isEmpty() && port > 0;
    }

    public String toMaskedString() {
        return "DbConfig{name='" + name + "', user='" + user + "', password='***', host='" + host + "', port=" + port
                + ", loadedFromFile=" + loadedFromFile + "}";
    }

    /**
     * Loads db.properties if present (classpath or filesystem). Otherwise returns defaults.
     * Expected keys:
     *  db.name, db.user, db.password, db.host, db.port
     */
    public static DbConfig loadOrDefault(
            String defaultDbName,
            String defaultUser,
            String defaultPassword,
            String defaultHost,
            int defaultPort
    ) {
        return loadOrDefault("db.properties", defaultDbName, defaultUser, defaultPassword, defaultHost, defaultPort);
    }

    public static DbConfig loadOrDefault(
            String fileName,
            String defaultDbName,
            String defaultUser,
            String defaultPassword,
            String defaultHost,
            int defaultPort
    ) {
        Properties props = new Properties();

        boolean loaded = tryLoadFromClasspath(props, fileName);
        if (!loaded) {
            loaded = tryLoadFromFilesystem(props, fileName);
        }

        String dbName = getTrim(props, "db.name", defaultDbName);
        String user = getTrim(props, "db.user", defaultUser);
        String password = getTrim(props, "db.password", defaultPassword);
        String host = getTrim(props, "db.host", defaultHost);

        int port = parseIntSafe(getTrim(props, "db.port", String.valueOf(defaultPort)), defaultPort);

        return new DbConfig(dbName, user, password, host, port, loaded);
    }

    private static boolean tryLoadFromClasspath(Properties props, String fileName) {
        String resourcePath = "/" + fileName;
        try (InputStream in = DbConfig.class.getResourceAsStream(resourcePath)) {
            if (in == null) return false;
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean tryLoadFromFilesystem(Properties props, String fileName) {
        Path[] candidates = new Path[] {
                Paths.get(fileName),
                Paths.get("resources", fileName),
                Paths.get("Server_BPark", "resources", fileName)
        };

        for (Path p : candidates) {
            try {
                if (Files.exists(p) && Files.isRegularFile(p)) {
                    try (InputStream in = Files.newInputStream(p)) {
                        props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                        return true;
                    }
                }
            } catch (Exception ignored) {
                // ignore and continue
            }
        }
        return false;
    }

    private static String getTrim(Properties props, String key, String fallback) {
        String v = props.getProperty(key);
        if (v == null) return fallback;
        v = v.trim();
        return v.isEmpty() ? fallback : v;
    }

    private static int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
