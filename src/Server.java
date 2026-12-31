import java.io.*;
import java.net.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.concurrent.*;

public class Server implements Runnable {
    public static void main(String[] args) {
        Thread listener = new Thread(new Server(), "listener");
        listener.start();
    }

    public void run() {
        // Limit this classroom demonstration to the local machine.
        try (ServerSocket server = new ServerSocket(Protocol.PORT, 32,
                 InetAddress.getLoopbackAddress());
             ExecutorService pool = Executors.newFixedThreadPool(4)) {
            System.out.println("Listening on localhost:5050 | 4 workers");
            while (!server.isClosed()) {
                Socket client = server.accept();
                pool.execute(() -> handle(client));
            }
        } catch (IOException e) {
            System.err.println("Listener stopped: " + e.getMessage());
        }
    }

    static void handle(Socket client) {
        // Closing the socket closes both streams, including on a timeout.
        try (client) {
            client.setSoTimeout(10000);
            var in = new DataInputStream(client.getInputStream());
            var out = new DataOutputStream(client.getOutputStream());
            String license = Protocol.clean(in.readUTF());
            String code = Protocol.clean(in.readUTF());
            String reply;
            try {
                reply = process(license, code);
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getSQLState());
                reply = "ERROR: Database unavailable. Check setup.";
            }
            out.writeUTF(reply);
            out.flush();
            System.out.println(Thread.currentThread().getName() + " | "
                    + reply.lines().findFirst().orElse("Empty reply"));
        } catch (IOException e) {
            System.err.println("Client connection ended: " + e.getMessage());
        }
    }

    static String process(String license, String code) throws SQLException {
        String error = Protocol.error(license, code);
        if (!error.isEmpty()) return "ERROR: " + error;
        // A fresh connection per request prevents shared JDBC state.
        try (Connection db = DriverManager.getConnection(Database.URL + ";IFEXISTS=TRUE")) {
            String[] d = Database.lookup(db,
                    "SELECT driver_name, age, license_type, violation_count "
                    + "FROM Driver WHERE license_number = ?", license);
            if (d == null) return "ERROR: Driver not found.";
            String[] v = Database.lookup(db,
                    "SELECT description, base_fine, base_points "
                    + "FROM Violation WHERE violation_code = ?", code);
            if (v == null) return "ERROR: Violation not found.";
            var r = Rules.assess(Integer.parseInt(d[3]), Integer.parseInt(v[2]),
                    new BigDecimal(v[1]));
            // One framed reply includes every input, intermediate and decision.
            return """
                    Assessment | %s | %s
                    Driver: %s | Age: %s | License type: %s
                    Previous violations: %s
                    Violation: %s
                    Base fine: OMR %s
                    Base penalty points: %s
                    Additional penalty points: %d
                    Total penalty points: %d
                    Fine adjustment: OMR %s (%d%%)
                    Final fine amount: OMR %s
                    Driver safety status: %s
                    Recommendation: %s""".formatted(license, code, d[0], d[1],
                    d[2], d[3], v[0], v[1], v[2], r.extra(), r.total(),
                    r.adjustment(), r.percent(), r.amount(), r.status(), r.advice());
        }
    }
}
