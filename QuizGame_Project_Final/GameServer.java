package QuizGame_Project_Final;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.net.ServerSocket;
import java.net.Socket;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameServer {

    private static final int PORT = 8081;
    private static final int QUEUE_LENGTH = 20;
    private static final int THREAD_COUNT = 4;

    public static void main(String[] args) {
        System.out.println("Game server started.");
        ExecutorService executor =
                Executors.newFixedThreadPool(THREAD_COUNT);

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT, QUEUE_LENGTH)) {

            System.out.println(
                    "Server listening on port: " + PORT
            );

            while (true) {
                Socket socket =
                        serverSocket.accept();

                System.out.println(
                        "Client connected: " + socket
                );

                executor.execute(
                        () -> handleClient(socket)
                );
            }

        } catch (IOException e) {
            e.printStackTrace();

        } finally {
            executor.shutdown();
        }
    }

    private static void handleClient(Socket socket) {
        try (socket;
             Connection connection =
                     DBConnection.getConnection();
             ObjectOutputStream outputStream =
                     new ObjectOutputStream(
                             socket.getOutputStream()
                     )) {

            outputStream.flush();

            try (ObjectInputStream inputStream =
                         new ObjectInputStream(
                                 socket.getInputStream()
                         )) {

                UserCRUD userCRUD =
                        new UserCRUD(connection);

                String action =
                        (String) inputStream.readObject();

                String username =
                        (String) inputStream.readObject();

                if (action.equals("LEADERBOARD")) {
                    List<User> leaderboard =
                            userCRUD.getLeaderboard();

                    outputStream.writeObject(leaderboard);
                    outputStream.flush();

                    return;
                }

                User user;

                if (action.equals("LOGIN")) {
                    String password =
                            (String) inputStream.readObject();

                    user = userCRUD.getOrCreateUser(
                            username,
                            password
                    );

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

        } catch (IOException |
                 ClassNotFoundException |
                 SQLException e) {

            System.out.println(
                    "Could not process client request."
            );

            e.printStackTrace();
        }
    }
}
