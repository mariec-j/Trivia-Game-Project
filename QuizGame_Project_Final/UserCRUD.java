package QuizGame_Project_Final;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class UserCRUD {

    private final Connection connection;

    public UserCRUD(Connection connection) {
        this.connection = connection;
    }

    // READ: Find a user by username.
    public User getUser(String username)
            throws SQLException {

        String sql =
                "SELECT username, score " +
                        "FROM users WHERE username = ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, username);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    return new User(
                            resultSet.getString("username"),
                            resultSet.getInt("score")
                    );
                }
            }
        }

        return null;
    }

    // CREATE: Add a new user.
    public User addUser(
            String username,
            String password
    )
            throws SQLException {

        String sql =
                "INSERT INTO users(username, score, password) " +
                        "VALUES(?, 0, ?)";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();
        }

        return new User(username, 0);
    }

    // READ or CREATE: Find the user or create the user.
    public User getOrCreateUser(
            String username,
            String password
    )
            throws SQLException {

        User user = getUser(username);

        if (user == null) {
            return addUser(username, password);
        }

        return passwordMatches(username, password)
                ? user
                : null;
    }

    // READ: Check the password for an existing user.
    private boolean passwordMatches(
            String username,
            String password
    ) throws SQLException {

        String sql =
                "SELECT password FROM users " +
                        "WHERE username = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                return resultSet.next()
                        && password.equals(
                                resultSet.getString("password")
                        );
            }
        }
    }

    // UPDATE: Save the score only if it is a new high score.
    public User updateHighScore(
            String username,
            int score
    ) throws SQLException {

        String sql =
                "UPDATE users SET score = ? " +
                        "WHERE username = ? AND score < ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, score);
            preparedStatement.setString(2, username);
            preparedStatement.setInt(3, score);

            preparedStatement.executeUpdate();
        }

        return getUser(username);
    }

    // READ: Get the highest scores for the leaderboard.
    public List<User> getLeaderboard()
            throws SQLException {

        String sql =
                "SELECT username, score FROM users " +
                        "ORDER BY score DESC, username ASC " +
                        "LIMIT 10";

        List<User> leaderboard =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                leaderboard.add(
                        new User(
                                resultSet.getString("username"),
                                resultSet.getInt("score")
                        )
                );
            }
        }

        return leaderboard;
    }

    // READ: Display all users in the database.
    public void listUsers() throws SQLException {
        String sql =
                "SELECT id, username, score FROM users";

        try (Statement statement =
                     connection.createStatement();
             ResultSet resultSet =
                     statement.executeQuery(sql)) {

            while (resultSet.next()) {
                System.out.println(
                        resultSet.getInt("id")
                                + " | "
                                + resultSet.getString("username")
                                + " | Score: "
                                + resultSet.getInt("score")
                );
            }
        }
    }
}
