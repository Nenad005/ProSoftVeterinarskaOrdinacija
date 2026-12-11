package rs.fon.veterinarska.server.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import rs.fon.veterinarska.server.configuration.DBConfiguration;

public final class DatabaseSeeder {
    private static final String DEFAULT_SCHEMA = "veterinarska_ordinacija";

    private DatabaseSeeder() {
    }

    public static void main(String[] args) throws IOException, SQLException {
        DBConfiguration config = DBConfiguration.getInstance();
        if (args.length != 1 || !args[0].equals(config.getName())) {
            throw new IllegalArgumentException("Za potvrdu navedite naziv baze iz db.properties.");
        }
        resetAndSeed(config);
        System.out.println("Učitani su probni podaci u bazu: " + config.getName());
    }

    public static void resetAndSeed(DBConfiguration config) throws IOException, SQLException {
        String name = config.getName();
        if (!name.matches("[A-Za-z0-9_]{1,64}")
                || Set.of("mysql", "sys", "information_schema", "performance_schema")
                        .contains(name.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Neispravan naziv baze za ponovno kreiranje.");
        }
        String schema = "`" + name + "`";
        Path scripts = findScripts();
        List<String> tables = readScript(scripts.resolve("01_schema.sql"), schema);
        List<String> triggers = readScript(scripts.resolve("02_triggers.sql"), schema);
        List<String> seed = readScript(scripts.resolve("03_seed.sql"), schema);

        String url = DBConnectionFactory.getConnectionString(config.getHost(), config.getPort(), "");
        try (var connection = DriverManager.getConnection(url, config.getUser(), config.getPassword());
                var statement = connection.createStatement()) {
            statement.execute("DROP DATABASE IF EXISTS " + schema);
            execute(statement, tables);
            execute(statement, triggers);
            connection.setAutoCommit(false);
            try {
                execute(statement, seed);
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            }
        }
    }

    private static Path findScripts() throws IOException {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path scripts = dir.resolve("db");
            if (Files.isRegularFile(scripts.resolve("03_seed.sql"))) {
                return scripts;
            }
        }
        throw new IOException("Direktorijum db sa skriptom 03_seed.sql nije pronađen.");
    }

    private static List<String> readScript(Path file, String schema) throws IOException {
        List<String> statements = new ArrayList<>();
        StringBuilder statement = new StringBuilder();
        String delimiter = ";";
        for (String rawLine : Files.readAllLines(file)) {
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("--")) {
                continue;
            }
            if (line.startsWith("DELIMITER ")) {
                delimiter = line.substring("DELIMITER ".length()).strip();
                continue;
            }
            if (line.startsWith("CREATE DATABASE IF NOT EXISTS " + DEFAULT_SCHEMA)) {
                line = line.replace(DEFAULT_SCHEMA, schema);
            } else if (line.equals("USE " + DEFAULT_SCHEMA + ";")) {
                line = "USE " + schema + ";";
            }
            if (line.endsWith(delimiter)) {
                statement.append(line, 0, line.length() - delimiter.length());
                statements.add(statement.toString());
                statement.setLength(0);
            } else {
                statement.append(line).append('\n');
            }
        }
        if (!statement.isEmpty() || statements.isEmpty()) {
            throw new IOException("Neispravna ili prazna SQL skripta: " + file);
        }
        return statements;
    }

    private static void execute(Statement statement, List<String> commands) throws SQLException {
        for (String command : commands) {
            statement.execute(command);
        }
    }
}
