package rs.fon.veterinarska.server.db;
import java.io.IOException;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.fon.veterinarska.server.configuration.DBConfiguration;
/**
 *
 * @author nenad
 */
public class DBConnectionFactory {
    private static final Logger LOGGER = Logger.getLogger(DBConnectionFactory.class.getName());
    private final DBConfiguration config;

    public DBConnectionFactory() throws IOException {
        config = DBConfiguration.getInstance();
    }
    
    public static String getConnectionString(String host, String port, String name) {
        StringBuilder sb = new StringBuilder();
        //jdbc:mysql://192.168.1.106:3306/veterinarska_ordinacija
        sb.append("jdbc:mysql://");
        sb.append(host);
        sb.append(":");
        sb.append(port);
        sb.append("/");
        sb.append(name);
        return sb.toString();
    }
    
    public static boolean testConnection(String DATABASE_HOST, String DATABASE_PORT, String DATABASE_NAME, String DATABASE_USER, String DATABASE_PASSWORD) {
        try (Connection connection = DriverManager.getConnection(
                getConnectionString(DATABASE_HOST, DATABASE_PORT, DATABASE_NAME),
                DATABASE_USER, DATABASE_PASSWORD)) {
            return true;
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Test konekcije sa bazom nije uspeo.", ex);
            return false;
        }
    }
    
    public Connection openConnection() throws SQLException {
        try{
            Connection connection = DriverManager.getConnection(
                getConnectionString(config.getHost(), config.getPort(), config.getName()),
                config.getUser(),
                config.getPassword()
            );
            try {
                connection.setAutoCommit(false);
            } catch (SQLException ex) {
                try {
                    connection.close();
                } catch (SQLException closeEx) {
                    ex.addSuppressed(closeEx);
                }
                throw ex;
            }
            
            return connection;
        } catch (SQLException ex) {
            throw ex;
        }
    }
}
