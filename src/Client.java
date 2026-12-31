import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client implements Runnable {
    public static void main(String[] args) {
        Thread task = new Thread(new Client(), "console");
        task.start();
    }

    public void run() {
        try (Scanner keyboard = new Scanner(System.in)) {
            while (true) {
                System.out.print("License number: ");
                if (!keyboard.hasNextLine()) return;
                String license = Protocol.clean(keyboard.nextLine());
                System.out.print("Violation code: ");
                if (!keyboard.hasNextLine()) return;
                String code = Protocol.clean(keyboard.nextLine());
                String error = Protocol.error(license, code);
                if (!error.isEmpty()) {
                    System.out.println(error);
                    continue; // Retry locally before opening a socket.
                }
                System.out.println(request(license, code));
                return;
            }
        } catch (IOException e) {
            System.err.println("Connection failed. Check server: " + e.getMessage());
        }
    }

    static String request(String license, String code) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(),
                    Protocol.PORT), 3000);
            socket.setSoTimeout(10000);
            var out = new DataOutputStream(socket.getOutputStream());
            var in = new DataInputStream(socket.getInputStream());
            out.writeUTF(license);
            out.writeUTF(code);
            out.flush();
            return in.readUTF(); // Read a complete multi-line response.
        }
    }
}
