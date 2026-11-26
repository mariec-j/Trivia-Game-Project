package Final_Project_Ver;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

public class UserCRUD {

    private static Connection connection;

    public UserCRUD(Connection connection) {
        this.connection = connection;
    }

    // READ: Find a user by username.
    public static User getUser(String username) throws NoSuchElementException {
        String sql = "SELECT * FROM userdb.users WHERE username = ?";
        try {
            PreparedStatement selectStmt = connection.prepareStatement(sql);
            selectStmt.setString(1, username);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                int score = rs.getInt("score");
                System.out.println("Welcome Back " + username + ". Highest Score = " + score);
                return new User(username, score);
            } else {
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        throw new NoSuchElementException("Uh oh, error with SQL database");
    }

    // CREATE: Add a new user.
    public static User addUser(String username, String password) {
        String sql = "INSERT INTO userdb.users(username, score, password) VALUES(?,?,?)";
        try {
            PreparedStatement preparedStatement =
                    connection.prepareStatement(sql);
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, "0");
            preparedStatement.setString(3, password);
            preparedStatement.executeUpdate();
            System.out.println("User added " + username);
            return new User(username, 0);

        } catch (SQLException e) {
            System.out.println("Error adding user: " + e.getMessage());
            e.printStackTrace();
        }
        return new User("CANNOT EXIST???", 0);
    }

    // READ or CREATE: Log in the user, or create a new account.
    public User getOrCreateUser(String username, String password)
            throws SQLException {

        User user = getUser(username);

        if (user == null) {
            return addUser(username, password);
        }

        return passwordMatches(username, password) ? user : null;
    }

    // READ: Check the password for an existing user.
    private boolean passwordMatches(String username, String password)
            throws SQLException {

        String sql = "SELECT password FROM userdb.users WHERE username = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        && password.equals(resultSet.getString("password"));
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
