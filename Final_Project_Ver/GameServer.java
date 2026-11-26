package Final_Project_Ver;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.net.ServerSocket;
import java.net.Socket;

import java.sql.Connection;
import java.sql.SQLException;

public class GameServer {

    private static final int PORT = 8081;
    private static final int QUEUE_LENGTH = 20;

    public static void main(String[] args) {
        System.out.println("Game server started.");

        try (Connection connection =
                     DBConnection.getConnection();
             ServerSocket serverSocket =
                     new ServerSocket(PORT, QUEUE_LENGTH)) {

            UserCRUD userCRUD =
                    new UserCRUD(connection);

            System.out.println(
                    "Server listening on port: " + PORT
            );

            while (true) {
                try (Socket socket =
                             serverSocket.accept()) {

                    System.out.println(
                            "Client connected: " + socket
                    );

                    handleClient(socket, userCRUD);
                }
            }

        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(
            Socket socket,
            UserCRUD userCRUD
    ) throws IOException {

        try (ObjectOutputStream outputStream =
                     new ObjectOutputStream(
                             socket.getOutputStream()
                     )) {

            outputStream.flush();

            try (ObjectInputStream inputStream =
                         new ObjectInputStream(
                                 socket.getInputStream()
                         )) {

                String action =
                        (String) inputStream.readObject();

                String username =
                        (String) inputStream.readObject();

                User user;

                if (action.equals("LOGIN")) {
                    String password =
                            (String) inputStream.readObject();

                    user = userCRUD.getOrCreateUser(username, password);

                } else if (action.equals("SCORE")) {
                    int score =
                            (Integer) inputStream.readObject();

                    user = userCRUD.updateHighScore(
                            username,
                            score
                    );

                } else {
                    user = new User(username, 0);
                }

                outputStream.writeObject(user);
                outputStream.flush();
            }

        } catch (ClassNotFoundException | SQLException e) {
            throw new IOException(
                    "Could not process client request.",
                    e
            );
        }
    }
}
