package QuizGame_Project_Final;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.net.Socket;

import java.util.function.Consumer;

import javax.swing.SwingUtilities;

// One connection per window, kept open until the window closes.
public class GameClient {

    private static final String SERVER =
            "localhost";

    private static final int SERVER_PORT = 8081;

    private final Socket socket;
    private final BufferedReader bufferedReader;
    private final PrintWriter printWriter;
    private final Consumer<String[]> listener;
    private volatile boolean closed = false;

    public GameClient(Consumer<String[]> listener)
            throws IOException {

        this.listener = listener;
        socket = new Socket(SERVER, SERVER_PORT);

        bufferedReader =
                new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream()));
        printWriter =
                new PrintWriter(socket.getOutputStream(), true);

        // Listen in the background so the window never freezes.
        Thread reader = new Thread(this::listen);
        reader.setDaemon(true);
        reader.start();
    }

    // One message per line, with tabs between the parts.
    public void send(String... parts) {
        printWriter.println(String.join("\t", parts));
    }

    private void listen() {
        try {
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                deliver(line.split("\t", -1));
            }

        } catch (IOException e) {
            System.out.println("Connection lost: " + socket);

        } finally {
            deliver(new String[]{"DISCONNECTED"});
        }
    }

    private void deliver(String[] message) {
        SwingUtilities.invokeLater(() -> {
            if (!closed) {
                listener.accept(message);
            }
        });
    }

    public void close() {
        closed = true;
        send("bye");

        try {
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
