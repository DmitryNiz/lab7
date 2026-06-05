package server.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DBManager {

    private static final Logger log = LoggerFactory.getLogger(DBManager.class);
    private static DBManager instance;
    private static String DB_URL;
    private static String DB_USER;
    private static String DB_PASSWORD;
    private static String DB_NAME;

    private static HikariDataSource dataSource;

    public DBManager() {
        connectDB();
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Пул соединений не инициализирован");
        }
        return dataSource.getConnection();
    }

    public static synchronized DBManager getInstance() {
        if (instance == null) {
            instance = new DBManager();
        }
        return instance;
    }

    public void connectDB() {
        try {
            loadConfig();
            initPoolDB();
            createTableDB();
        } catch (SQLException e) {
            log.error("База данных не инициализирована: {}", e.getMessage());
        } catch (RuntimeException e) {
            log.error("Ошибка инициализации БД {}", e.getMessage());
        }
    }

    private void loadConfig() {
        try {
            InputStream input = DBManager.class.getResourceAsStream("/properties");

            Properties properties = new Properties();

            properties.load(input);

            DB_URL = properties.getProperty("url", "jdbc:postgresql://localhost:5432/studs");
            DB_NAME = properties.getProperty("name", "studs");
            DB_USER = properties.getProperty("user", "postgres");
            DB_PASSWORD = properties.getProperty("password", "1234567890");

        } catch (IOException e) {
            DB_URL = "jdbc:postgresql://db:5432/studs";
            DB_NAME = "dataBase";
            DB_USER = "postgres";
            DB_PASSWORD = "1234567890";
        }
    }

    private void initPoolDB() throws SQLException {

        try (Connection testConn = java.sql.DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            log.info("БД существует, настраиваем пул...");
        } catch (SQLException e) {
            if ("3D000".equals(e.getSQLState())) {
                log.info("Базы данных не существует. Создаем...");
                createDB();
            } else {
                throw e;
            }
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DB_URL);
        config.setUsername(DB_USER);
        config.setPassword(DB_PASSWORD);

        config.setConnectionTimeout(3000);

        dataSource = new HikariDataSource(config);
        log.info("Пул подключений успешно инициализирован");
    }

    private void createDB() throws SQLException {
        String url = DB_URL.replace(DB_NAME, "");
        try (Connection conn = java.sql.DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
             Statement s = conn.createStatement()) {
            s.execute("CREATE DATABASE " + DB_NAME);
            log.info("База данных {} создана", DB_NAME);
        }
    }

    private void createTableDB() throws SQLException {
        String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id SERIAL PRIMARY KEY,
                    login VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(300) NOT NULL,
                    salt VARCHAR(64) NOT NULL
                );
                """;

        String createGroupTable = """
                CREATE TABLE IF NOT EXISTS groups (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    coordinates_x FLOAT ,
                    coordinates_y BIGINT ,
                    average_mark FLOAT ,
                    students_count INT ,
                    creationDate TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    semester VARCHAR(50),
                    form_of_education VARCHAR(50),
                    person_id INT UNIQUE REFERENCES person(id) ON DELETE CASCADE,
                    author_id INT REFERENCES users(id) NOT NULL
                );
                """;

        String createPersonTable = """
                CREATE TABLE IF NOT EXISTS person (
                    id SERIAL PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    height FLOAT,
                    weight BIGINT ,
                    passId VARCHAR(28) UNIQUE,
                    loc_name VARCHAR(50),
                    loc_x FLOAT,
                    loc_y INT
                );
                """;

        try (Connection connection = dataSource.getConnection();
             Statement s = connection.createStatement()) {

            s.execute(createUsersTable);
            log.info("Таблица users инициализирована");

            s.execute(createPersonTable);
            log.info("Таблица person инициализирована");

            s.execute(createGroupTable);
            log.info("Таблица groups инициализирована");
        }
    }

}
