package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuración de conexión a PostgreSQL.
 * Lee las propiedades desde db.properties (classpath o src/resources) o variables de entorno.
 */
public class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/control_partidos";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "postgres";

    private String url;
    private String user;
    private String password;

    public DatabaseConfig() {
        Properties props = new Properties();
        // 1) Primero archivo en proyecto (si existe), para usar siempre la versión actual
        Path projectFile = Paths.get("src", "resources", "db.properties");
        if (Files.isRegularFile(projectFile)) {
            try (InputStream is = new FileInputStream(projectFile.toFile())) {
                props.load(is);
            } catch (IOException ignored) {
            }
        }
        // 2) Si no, classpath (target/classes/db.properties)
        if (props.isEmpty()) {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
                if (is != null) {
                    props.load(is);
                }
            } catch (IOException ignored) {
            }
        }

        this.url = props.getProperty("db.url", System.getenv().getOrDefault("DB_URL", DEFAULT_URL));
        this.user = props.getProperty("db.user", System.getenv().getOrDefault("DB_USER", DEFAULT_USER));
        this.password = props.getProperty("db.password", System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD));
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
