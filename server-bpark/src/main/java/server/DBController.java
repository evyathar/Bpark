package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.LinkedList;
import java.util.Queue;

/**
 * ||in SERVER||
 *
 * DBController manages a pool of database connections using the Singleton
 * pattern. It provides thread-safe methods for acquiring and releasing
 * connections.
 */
public class DBController {

    private static DBController instance = null;
    private final Queue<Connection> connectionPool = new LinkedList<>();
    private final int POOL_SIZE = 6;
    private final int successFlag;

    private DBController(DbConfig cfg) {
        int flag = 0;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = buildJdbcUrl(cfg);
            for (int i = 0; i < POOL_SIZE; i++) {
                Connection conn = DriverManager.getConnection(url, cfg.user, cfg.password);
                connectionPool.add(conn);
            }

            System.out.println("Database connection established.");
            System.out.println("Initialized DB connection pool with " + connectionPool.size() + " connections.");
            System.out.println("DB config: " + cfg.toMaskedString());

            flag = 1;
        } catch (Exception e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
        }

        this.successFlag = flag;
    }

    private DBController(String dbName, String password) {
        this(DbConfig.of(dbName, "root", password, "localhost", 3306));
    }

    public static synchronized void initializeConnection(DbConfig cfg) {
        if (instance == null) {
            instance = new DBController(cfg);
        }
    }

    public static synchronized void initializeConnection(String dbName, String password) {
        if (instance == null) {
            instance = new DBController(dbName, password);
        }
    }

    public static DBController getInstance() {
        if (instance == null) {
            throw new IllegalStateException("DBController not initialized. Call initializeConnection() first.");
        }
        return instance;
    }

    public synchronized Connection getConnection() {
        long startTime = System.currentTimeMillis();
        int waitCounter = 0;

        while (connectionPool.isEmpty()) {
            if (System.currentTimeMillis() - startTime > 5000) {
                throw new RuntimeException("Timeout: No available DB connections.");
            }
            if (waitCounter % 10 == 0) {
                System.out.println("Waiting for available DB connection...");
            }
            try {
                wait(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            waitCounter++;
        }

        Connection conn = connectionPool.remove();
        System.out.println("Connection taken. Remaining in pool: " + connectionPool.size());
        return conn;
    }

    public synchronized void releaseConnection(Connection conn) {
        if (conn != null) {
            connectionPool.add(conn);
            System.out.println("Connection returned. Now available in pool: " + connectionPool.size());
            notifyAll();
        }
    }

    public int getSuccessFlag() {
        return successFlag;
    }

    private static String buildJdbcUrl(DbConfig cfg) {
        String host = cfg.host == null ? "localhost" : cfg.host.trim();
        int port = cfg.port <= 0 ? 3306 : cfg.port;
        String dbName = cfg.name == null ? "" : cfg.name.trim();

        return "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?serverTimezone=Asia/Jerusalem&useSSL=false&allowPublicKeyRetrieval=true";
    }
}
