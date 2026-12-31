import java.nio.file.*;
import java.sql.*;

public class Database {
    // Relative file path keeps this demonstration inside the project.
    static final String URL = "jdbc:h2:./traffic";

    public static void main(String[] args) throws Exception {
        // Refuse to overwrite an existing database on a second setup.
        if (Files.exists(Path.of("traffic.mv.db"))) {
            System.out.println("Database exists. Setup skipped.");
            return;
        }
        try (Connection db = DriverManager.getConnection(URL);
             Statement st = db.createStatement()) {
            // The supplied script contains only simple statements.
            for (String sql : Files.readString(Path.of("setup.sql")).split(";")) {
                if (sql.isBlank()) continue;
                System.out.println(sql.strip() + ";");
                int rows = st.executeUpdate(sql);
                System.out.println("OK | " + rows + " rows affected");
            }
        }
    }

    // Bind one identifier per query. Only fixed SQL is passed by the server.
    static String[] lookup(Connection db, String sql, String key) throws SQLException {
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String[] row = new String[rs.getMetaData().getColumnCount()];
                for (int i = 0; i < row.length; i++)
                    row[i] = rs.getString(i + 1); // JDBC starts at 1.
                return row;
            }
        }
    }
}
