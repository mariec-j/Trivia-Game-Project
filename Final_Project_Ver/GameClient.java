package Final_Project_Ver;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import java.net.Socket;

public class GameClient {

    private static final String SERVER =
            "localhost";

    private static final int SERVER_PORT = 8081;

    public static User login(String username)
            throws IOException, ClassNotFoundException {

        return sendRequest(
                "LOGIN",
                username,
                0
        );
    }

    public static User submitScore(
            String username,
            int score
    ) throws IOException, ClassNotFoundException {

        return sendRequest(
                "SCORE",
                username,
                score
        );
    }

    private static User sendRequest(
            String action,
            String username,
            int score
    ) throws IOException, ClassNotFoundException {

        try (Socket socket =
                     new Socket(SERVER, SERVER_PORT);
             ObjectOutputStream outputStream =
                     new ObjectOutputStream(
                             socket.getOutputStream()
                     )) {

            outputStream.flush();

            try (ObjectInputStream inputStream =
                         new ObjectInputStream(
                                 socket.getInputStream()
                         )) {

                outputStream.writeObject(action);
                outputStream.writeObject(username);

                if (action.equals("SCORE")) {
                    outputStream.writeObject(score);
                }

                outputStream.flush();

                return (User) inputStream.readObject();
            }
        }
    }
}
