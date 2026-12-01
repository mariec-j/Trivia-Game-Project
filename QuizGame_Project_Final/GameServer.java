package QuizGame_Project_Final;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.net.ServerSocket;
import java.net.Socket;

import java.sql.Connection;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameServer {

    private static final int PORT = 8081;
    private static final int QUEUE_LENGTH = 20;

    private static final int MIN_PLAYERS = 1;
    private static final int MAX_PLAYERS = 4;
    private static final int QUESTION_TIME = 15;
    private static final int REVEAL_MILLIS = 3000;

    private static final String QUESTION_FOLDER =
            "src/QuizGame_Project_Final/QUESTION_FOLDER";

    // Shared match state. Only touch these while holding LOCK.
    private static final Object LOCK = new Object();
    // The lobby: like clientWriters in a chat, but ordered and capped.
    private static final List<ClientHandler> players = new ArrayList<>();
    private static final List<List<String>> questions = new ArrayList<>();
    private static final List<Integer> correctAnswers = new ArrayList<>();
    private static String category = "";
    private static boolean matchRunning = false;
    private static boolean acceptingAnswers = false;
    private static int questionIndex = 0;

    public static void main(String[] args) {
        System.out.println("Game server running on port: " + PORT);
        ExecutorService pool =
                Executors.newFixedThreadPool(20);

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket);
                pool.execute(new ClientHandler(socket));
            }

        } catch (IOException e) {
            e.printStackTrace();

        } finally {
            pool.shutdown();
        }
    }

    // Returns null on success, or the reason the player cannot join.
    private static String addPlayer(
            ClientHandler player,
            String requested
    ) {
        synchronized (LOCK) {
            if (players.contains(player)) {
                return null;
            }

            if (matchRunning) {
                return "A match is already in progress.";
            }

            if (players.size() >= MAX_PLAYERS) {
                return "The game is full.";
            }

            for (ClientHandler other : players) {
                if (other.username.equalsIgnoreCase(player.username)) {
                    return "That user is already in the lobby.";
                }
            }

            // The first player in the lobby chooses the category.
            if (players.isEmpty() && !loadQuestions(requested)) {
                return "Could not load that category. "
                        + "Each question needs 4 answers and one marked *.";
            }

            player.score = 0;
            players.add(player);
            broadcastLobby();

            if (players.size() == MAX_PLAYERS) {
                startMatch();
            }

            return null;
        }
    }

    private static boolean loadQuestions(String name) {
        if (name == null || name.contains("/") || name.contains("\\")) {
            return false;
        }

        QuestionsLoader loader = new QuestionsLoader();
        loader.readFile(QUESTION_FOLDER + "/" + name + ".txt");

        questions.clear();
        correctAnswers.clear();
        category = name;

        for (int n = 1; loader.getMap().containsKey(n); n++) {
            List<String> question = loader.getMap().get(n);
            Integer answer = loader.getCorrectAnswers().get(n);

            if (question.size() != 5 || answer == null || answer < 0) {
                return false;
            }

            questions.add(new ArrayList<>(question));
            correctAnswers.add(answer);
        }

        return !questions.isEmpty();
    }

    private static void removePlayer(ClientHandler player) {
        synchronized (LOCK) {
            if (players.remove(player)) {
                if (!matchRunning) {
                    broadcastLobby();
                }

                LOCK.notifyAll();
            }
        }
    }

    private static void broadcastLobby() {
        StringBuilder names = new StringBuilder();

        for (ClientHandler player : players) {
            names.append(player.username).append("<br>");
        }

        for (int i = 0; i < players.size(); i++) {
            boolean isHost = i == 0;

            players.get(i).send(
                    "LOBBY",
                    names.toString(),
                    String.valueOf(isHost),
                    String.valueOf(isHost && players.size() >= MIN_PLAYERS),
                    category,
                    players.size() + "/" + MAX_PLAYERS
            );
        }
    }

    // Caller must hold LOCK.
    private static void startMatch() {
        matchRunning = true;
        new Thread(GameServer::runMatch).start();
    }

    // One thread drives the match, so every player stays in step.
    private static void runMatch() {
        try {
            for (int i = 0; i < questions.size(); i++) {
                synchronized (LOCK) {
                    if (players.isEmpty()) {
                        break;
                    }

                    askQuestion(i);
                }

                // Short pause so players can see the result.
                Thread.sleep(REVEAL_MILLIS);
            }

            synchronized (LOCK) {
                finishMatch();
                resetMatch();
            }

        } catch (InterruptedException e) {
            synchronized (LOCK) {
                resetMatch();
            }

            Thread.currentThread().interrupt();
        }
    }

    // Caller must hold LOCK.
    private static void resetMatch() {
        players.clear();
        acceptingAnswers = false;
        matchRunning = false;
    }

    // Caller must hold LOCK. wait() releases it so answers can arrive.
    private static void askQuestion(int index)
            throws InterruptedException {

        questionIndex = index;
        List<String> question = questions.get(index);

        for (ClientHandler player : players) {
            player.answer = -1;
        }

        acceptingAnswers = true;

        broadcast(
                "QUESTION",
                String.valueOf(index),
                String.valueOf(questions.size()),
                question.get(0),
                question.get(1),
                question.get(2),
                question.get(3),
                question.get(4),
                scoreboard()
        );

        long deadline =
                System.currentTimeMillis() + QUESTION_TIME * 1000L;
        long remaining = QUESTION_TIME * 1000L;

        // Ends when time runs out or everyone has answered.
        while (remaining > 0 && !everyoneAnswered()) {
            broadcast("TIME", String.valueOf((remaining + 999) / 1000));
            LOCK.wait((remaining - 1) % 1000 + 1);
            remaining = deadline - System.currentTimeMillis();
        }

        acceptingAnswers = false;

        int correct = correctAnswers.get(index);

        for (ClientHandler player : players) {
            if (player.answer == correct) {
                player.score++;
            }
        }

        String board = scoreboard();

        for (ClientHandler player : players) {
            String feedback =
                    player.answer == correct ? "Correct!"
                            : player.answer == -1 ? "Time is up!"
                            : "Incorrect!";

            player.send("REVEAL", feedback, board);
        }
    }

    private static boolean everyoneAnswered() {
        return players.stream().allMatch(p -> p.answer != -1);
    }

    private static String scoreboard() {
        List<String> entries = new ArrayList<>();

        for (ClientHandler player : players) {
            entries.add(player.username + ": " + player.score);
        }

        return String.join("   |   ", entries);
    }

    // Caller must hold LOCK.
    private static void finishMatch() {
        try (Connection connection = DBConnection.getConnection()) {
            UserCRUD userCRUD = new UserCRUD(connection);

            for (ClientHandler player : players) {
                userCRUD.updateHighScore(player.username, player.score);
            }

        } catch (SQLException e) {
            System.out.println("Could not save the scores.");
            e.printStackTrace();
        }

        List<ClientHandler> ranked = new ArrayList<>(players);
        ranked.sort((a, b) -> b.score - a.score);

        StringBuilder standings = new StringBuilder();
        int rank = 0;

        for (int i = 0; i < ranked.size(); i++) {
            // Tied players share a rank.
            if (i == 0 || ranked.get(i).score < ranked.get(i - 1).score) {
                rank = i + 1;
            }

            standings.append(rank)
                    .append(". ")
                    .append(ranked.get(i).username)
                    .append(" - ")
                    .append(ranked.get(i).score)
                    .append("<br>");
        }

        for (ClientHandler player : players) {
            player.send(
                    "END",
                    standings.toString(),
                    String.valueOf(player.score),
                    String.valueOf(questions.size())
            );
        }
    }

    private static void broadcast(String... message) {
        for (ClientHandler player : players) {
            player.send(message);
        }
    }

    // One handler per connected window.
    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter printWriter;
        private BufferedReader bufferedReader;

        private String username;
        private int score = 0;
        private int answer = -1;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                bufferedReader =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()));
                printWriter =
                        new PrintWriter(socket.getOutputStream(), true);

                String message;
                while ((message = bufferedReader.readLine()) != null) {
                    if (message.equalsIgnoreCase("bye")) {
                        break;
                    }

                    handleMessage(message.split("\t", -1));
                }

            } catch (IOException e) {
                System.out.println("Connection lost: " + socket);

            } finally {
                removePlayer(this);

                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                System.out.println("Client disconnected: " + socket);
            }
        }

        private void handleMessage(String[] parts) {
            try {
                switch (parts[0]) {
                    case "LOGIN":
                        login(parts[1], parts[2]);
                        break;

                    case "JOIN":
                        join(parts[1]);
                        break;

                    case "START":
                        start();
                        break;

                    case "ANSWER":
                        receiveAnswer(
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2])
                        );
                        break;

                    case "LEAVE":
                        removePlayer(this);
                        break;

                    case "LEADERBOARD":
                        sendLeaderboard();
                        break;

                    default:
                        System.out.println("Unknown message: " + parts[0]);
                }

            } catch (SQLException e) {
                e.printStackTrace();
                send("ERROR", "Database error.");
            }
        }

        // The database connection is only held while it is needed.
        private void login(String name, String password)
                throws SQLException {

            removePlayer(this);

            try (Connection connection = DBConnection.getConnection()) {
                User user =
                        new UserCRUD(connection)
                                .getOrCreateUser(name, password);

                if (user == null) {
                    username = null;
                    send("LOGIN_FAIL");

                } else {
                    username = user.getUsername();
                    send("LOGIN_OK", username);
                }
            }
        }

        private void join(String requested) {
            String error =
                    username == null
                            ? "Please log in first."
                            : addPlayer(this, requested);

            if (error != null) {
                send("ERROR", error);
            }
        }

        // Only the host (first in the lobby) can start.
        private void start() {
            synchronized (LOCK) {
                if (!matchRunning
                        && players.indexOf(this) == 0
                        && players.size() >= MIN_PLAYERS) {
                    startMatch();
                }
            }
        }

        private void receiveAnswer(int index, int choice) {
            synchronized (LOCK) {
                // Ignore late answers and second answers.
                if (players.contains(this)
                        && acceptingAnswers
                        && answer == -1
                        && index == questionIndex) {

                    answer = choice;
                    LOCK.notifyAll();
                }
            }
        }

        private void sendLeaderboard() throws SQLException {
            try (Connection connection = DBConnection.getConnection()) {
                StringBuilder reply =
                        new StringBuilder("LEADERBOARD");

                for (User user :
                        new UserCRUD(connection).getLeaderboard()) {

                    reply.append('\t')
                            .append(user.getUsername())
                            .append('\t')
                            .append(user.getScore());
                }

                printWriter.println(reply);
            }
        }

        // One message per line, with tabs between the parts.
        private void send(String... parts) {
            String[] clean = new String[parts.length];

            for (int i = 0; i < parts.length; i++) {
                clean[i] = parts[i].replace('\t', ' ');
            }

            printWriter.println(String.join("\t", clean));
        }
    }
}
