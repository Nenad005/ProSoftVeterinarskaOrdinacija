/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.server.configuration;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 *
 * @author nenad
 */
public final class DBConfiguration {
    private String DATABASE_HOST = "localhost";
    private String DATABASE_PORT = "3306";
    private String DATABASE_NAME = "veterinarska_ordinacija";
    private String DATABASE_USER = "root";
    private String DATABASE_PASSWORD = "";

    private static final Path CONFIG_FILE = Path.of("db.properties");

    private static DBConfiguration INSTANCE;
    
    private DBConfiguration() { }

    public DBConfiguration setConfiguration(String DATABASE_HOST, String DATABASE_PORT, String DATABASE_NAME, String DATABASE_USER, String DATABASE_PASSWORD) {
        System.out.println("Pozvan set");
        this.DATABASE_HOST = DATABASE_HOST;
        this.DATABASE_PORT = DATABASE_PORT;
        this.DATABASE_NAME = DATABASE_NAME;
        this.DATABASE_USER = DATABASE_USER;
        this.DATABASE_PASSWORD = DATABASE_PASSWORD;
        
        return this;
    }

    private void load() throws IOException {
        System.out.println("Pozvna load");
        if (Files.notExists(CONFIG_FILE)) {
            return; // Keep defaults on first startup
        }

        Properties properties = new Properties();

        try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
            properties.load(in);
        }

        setConfiguration(
            properties.getProperty("db.host", DATABASE_HOST),
            properties.getProperty("db.port", DATABASE_PORT),
            properties.getProperty("db.name", DATABASE_NAME),
            properties.getProperty("db.user", DATABASE_USER),
            properties.getProperty("db.password", DATABASE_PASSWORD)
        );
        System.out.println("Zavrsion load");
    }

    public void save() throws IOException {
        System.out.println("Pozvan save");
        Properties properties = new Properties();

        properties.setProperty("db.host", DATABASE_HOST);
        properties.setProperty("db.port", DATABASE_PORT);
        properties.setProperty("db.name", DATABASE_NAME);
        properties.setProperty("db.user", DATABASE_USER);
        properties.setProperty("db.password", DATABASE_PASSWORD);

        try (OutputStream out = Files.newOutputStream(CONFIG_FILE)) {
            properties.store(out, "Database configuration");
        }
        
        System.out.println("Zavrsen save");
    }

    public static synchronized DBConfiguration getInstance() throws IOException {
        if (INSTANCE == null) {
            System.out.println("Nova instanca");
            DBConfiguration configuration = new DBConfiguration();
            configuration.load();
            
            INSTANCE = configuration;
        } else System.out.println("Stara instanca");
        return INSTANCE;
    }

    public String getHost() {
        return DATABASE_HOST;
    }

    public String getPort() {
        return DATABASE_PORT;
    }

    public String getName() {
        return DATABASE_NAME;
    }

    public String getUser() {
        return DATABASE_USER;
    }

    public String getPassword() {
        return DATABASE_PASSWORD;
    }
}
