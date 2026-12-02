package QuizGame_Project_Final;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.IOException;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.LinkedHashMap;
import java.util.Map;

public class CardLayoutFrame extends JFrame {

    private JPanel cardPanel;
    private JButton startButton;
    private JButton usernameButton;
    private JButton playButton;
    private JButton nextButton;
    private JButton replayButton;
    private JButton leaderboardButton;
    private JButton leaderboardReplayButton;
    private JButton backToResultsButton;

    private JPanel welcomePanel;
    private JPanel usernamePanel;
    private JPanel gamePanel;
    private JPanel resultPanel;
    private JPanel leaderboardPanel;

    private CardLayout cardLayout;

    private JTextField inputField;
    private JPasswordField passField;
    private JComboBox<String> categoryBox;

    private String username = "";

    private JLabel questionLabel;
    private JLabel timerLabel;
    private JLabel resultLabel;
    private JTextArea leaderboardTextArea;

    private JButton[] optionButtons =
            new JButton[4];

    private int currentQuestionIdx;
    private int score;

    // Multiplayer
    private GameClient client;
    private boolean inMatch = false;
    private boolean joinAfterLogin = false;
    private JButton startMatchButton;
    private JButton leaveLobbyButton;
    private JLabel lobbyLabel;
    private JLabel statusLabel;

    // Count failed password attempts.
    private int passAttempt = 0;

    private Map<String, Path> categoryFiles =
            new LinkedHashMap<>();

    // Instantiate the audio player.
    private AudioPlayer audioPlayer =
            new AudioPlayer();

    // Audio files must be in AUDIO folder... or else.....
    private final String GAME_MUSIC_FILE =
            "src/QuizGame_Project_Final/AUDIO/game_music.wav";

    private final String BUTTON_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/button.wav";

    private final String DAMAGE_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/damage.wav";

    private final String VICTORY_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/victory.wav";

    // Declaring String for Text Files
    private final String QUESTION_FOLDER =
            "src/QuizGame_Project_Final/QUESTION_FOLDER";

    // Setting Colors
    private final Color BACKGROUND_COLOR =
            new Color(235, 240, 245);

    private final Color BUTTON_COLOR =
            new Color(60, 120, 200);

    private final Color BUTTON_TEXT_COLOR =
            Color.WHITE;

    private final Color TIMER_COLOR =
            new Color(180, 40, 40);

    // Base Layout (Blank & Default)
    public CardLayoutFrame() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        //Welcoming Page
        createWelcomePanel();

        //Username Page
        createUsernamePanel();

        //Text Loader
        loadCategoryFiles();

        //Game page
        createGamePanel();

        //Results screen
        CreateResultsPanel();

        //Leaderboard screen
        createLeaderboardPanel();

        //Lobby screen
        createLobbyPanel();

        //Event handler registration
        ButtonHandler handler =
                new ButtonHandler();

        startButton.addActionListener(handler);
        nextButton.addActionListener(handler);
        replayButton.addActionListener(handler);
        leaderboardButton.addActionListener(handler);
        leaderboardReplayButton.addActionListener(handler);
        backToResultsButton.addActionListener(handler);
        playButton.addActionListener(handler);
        usernameButton.addActionListener(handler);
        startMatchButton.addActionListener(handler);
        leaveLobbyButton.addActionListener(handler);

        //add all panels to cardPanel
        add(cardPanel);

        setTitle("Game Show");
        setSize(800, 600);
        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );
        setLocationRelativeTo(null);
    }

    // Method for quick Button Format
    private String formatButtonText(String text) {
        text = text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        return "<html><div style='text-align:center; width:230px;'>"
                + text
                + "</div></html>";
    }

    // Assigning styleButton to JButton button
    private void styleButton(JButton button) {
        button.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        16
                )
        );

        button.setBackground(BUTTON_COLOR);
        button.setForeground(BUTTON_TEXT_COLOR);
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        20,
                        10,
                        20
                )
        );
    }

    private void createWelcomePanel() {
        welcomePanel =
                new JPanel(new BorderLayout());

        welcomePanel.setBackground(
                BACKGROUND_COLOR
        );

        JLabel title =
                new JLabel(
                        "Welcome!",
                        SwingConstants.CENTER
                );

        title.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        50
                )
        );

        welcomePanel.add(
                title,
                BorderLayout.CENTER
        );

        startButton =
                new JButton("Start game!");

        styleButton(startButton);

        welcomePanel.add(
                startButton,
                BorderLayout.SOUTH
        );

        cardPanel.add(welcomePanel, "W");
    }

    private void createUsernamePanel() {
        //1. main panel creation
        usernamePanel =
                new JPanel(new BorderLayout());

        usernamePanel.setBackground(
                BACKGROUND_COLOR
        );

        //2. inner username input panel
        JPanel usernameButtonPanel =
                new JPanel(new FlowLayout());

        usernameButtonPanel.setBackground(
                BACKGROUND_COLOR
        );

        inputField =
                new JTextField(15);

        passField =
                new JPasswordField(15);

        usernameButton =
                new JButton("Ready!");

        styleButton(usernameButton);

        usernameButtonPanel.add(
                new JLabel("Username:")
        );

        usernameButtonPanel.add(inputField);

        usernameButtonPanel.add(
                new JLabel("Password:")
        );

        usernameButtonPanel.add(passField);
        usernameButtonPanel.add(usernameButton);

        usernamePanel.add(
                usernameButtonPanel,
                BorderLayout.NORTH
        );

        JPanel categoryPanel =
                new JPanel(new FlowLayout());

        categoryPanel.setBackground(
                BACKGROUND_COLOR
        );

        categoryPanel.add(
                new JLabel("Choose Category:")
        );

        categoryBox =
                new JComboBox<>();

        categoryPanel.add(categoryBox);

        usernamePanel.add(
                categoryPanel,
                BorderLayout.CENTER
        );

        //3. inner play button panel
        JPanel buttonPanel =
                new JPanel(new FlowLayout());

        buttonPanel.setBackground(
                BACKGROUND_COLOR
        );

        playButton =
                new JButton("Play!");

        styleButton(playButton);

        buttonPanel.add(playButton);

        usernamePanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        cardPanel.add(usernamePanel, "U");
    }

    private void CreateResultsPanel() {
        resultPanel =
                new JPanel(new BorderLayout());

        resultPanel.setBackground(
                BACKGROUND_COLOR
        );

        resultLabel =
                new JLabel(
                        "Results Screen",
                        SwingConstants.CENTER
                );

        resultLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        30
                )
        );

        leaderboardButton =
                new JButton("View Leaderboard");

        replayButton =
                new JButton("Replay");

        styleButton(leaderboardButton);
        styleButton(replayButton);

        resultPanel.add(
                resultLabel,
                BorderLayout.CENTER
        );

        JPanel resultButtonPanel =
                new JPanel(new FlowLayout());

        resultButtonPanel.setBackground(
                BACKGROUND_COLOR
        );

        resultButtonPanel.add(leaderboardButton);
        resultButtonPanel.add(replayButton);

        resultPanel.add(
                resultButtonPanel,
                BorderLayout.SOUTH
        );

        cardPanel.add(resultPanel, "R");
    }

    private void createLeaderboardPanel() {
        leaderboardPanel =
                new JPanel(new BorderLayout());

        leaderboardPanel.setBackground(
                BACKGROUND_COLOR
        );

        JLabel leaderboardTitle =
                new JLabel(
                        "Leaderboard - Top 10",
                        SwingConstants.CENTER
                );

        leaderboardTitle.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        30
                )
        );

        leaderboardTextArea =
                new JTextArea();

        leaderboardTextArea.setEditable(false);
        leaderboardTextArea.setFont(
                new Font(
                        "Monospaced",
                        Font.PLAIN,
                        18
                )
        );

        leaderboardPanel.add(
                leaderboardTitle,
                BorderLayout.NORTH
        );

        leaderboardPanel.add(
                new JScrollPane(leaderboardTextArea),
                BorderLayout.CENTER
        );

        leaderboardReplayButton =
                new JButton("Replay");

        backToResultsButton =
                new JButton("Back to Score");

        styleButton(leaderboardReplayButton);
        styleButton(backToResultsButton);

        JPanel leaderboardButtonPanel =
                new JPanel(new FlowLayout());

        leaderboardButtonPanel.setBackground(
                BACKGROUND_COLOR
        );

        leaderboardButtonPanel.add(
                backToResultsButton
        );

        leaderboardButtonPanel.add(
                leaderboardReplayButton
        );

        leaderboardPanel.add(
                leaderboardButtonPanel,
                BorderLayout.SOUTH
        );

        cardPanel.add(leaderboardPanel, "L");
    }

    private void createLobbyPanel() {
        JPanel lobbyPanel =
                new JPanel(new BorderLayout());

        lobbyPanel.setBackground(BACKGROUND_COLOR);

        lobbyLabel =
                new JLabel("Joining...", SwingConstants.CENTER);

        lobbyLabel.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        startMatchButton = new JButton("Start match");
        leaveLobbyButton = new JButton("Leave lobby");

        styleButton(startMatchButton);
        styleButton(leaveLobbyButton);

        JPanel lobbyButtonPanel =
                new JPanel(new FlowLayout());

        lobbyButtonPanel.setBackground(BACKGROUND_COLOR);
        lobbyButtonPanel.add(startMatchButton);
        lobbyButtonPanel.add(leaveLobbyButton);

        lobbyPanel.add(lobbyLabel, BorderLayout.CENTER);
        lobbyPanel.add(lobbyButtonPanel, BorderLayout.SOUTH);

        cardPanel.add(lobbyPanel, "Q");
    }

    private void createGamePanel() {
        gamePanel =
                new JPanel(new BorderLayout());

        gamePanel.setBackground(
                BACKGROUND_COLOR
        );

        JPanel topPanel =
                new JPanel(new BorderLayout());

        topPanel.setBackground(
                BACKGROUND_COLOR
        );

        timerLabel =
                new JLabel(
                        "Time:",
                        SwingConstants.CENTER
                );

        timerLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        22
                )
        );

        timerLabel.setForeground(
                TIMER_COLOR
        );

        questionLabel =
                new JLabel(
                        "Question #1",
                        SwingConstants.CENTER
                );

        questionLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        topPanel.add(
                timerLabel,
                BorderLayout.NORTH
        );

        topPanel.add(
                questionLabel,
                BorderLayout.CENTER
        );

        statusLabel =
                new JLabel(" ", SwingConstants.CENTER);

        topPanel.add(
                statusLabel,
                BorderLayout.SOUTH
        );

        gamePanel.add(
                topPanel,
                BorderLayout.NORTH
        );

        nextButton =
                new JButton("Leave game");

        styleButton(nextButton);

        gamePanel.add(
                nextButton,
                BorderLayout.SOUTH
        );

        JPanel buttonPanel =
                new JPanel(
                        new GridLayout(
                                2,
                                2,
                                10,
                                10
                        )
                );

        buttonPanel.setBackground(
                BACKGROUND_COLOR
        );

        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25,
                        25,
                        25,
                        25
                )
        );

        for (int i = 0; i < 4; i++) {
            optionButtons[i] =
                    new JButton(
                            "Option " + (i + 1)
                    );

            styleButton(optionButtons[i]);

            optionButtons[i].setPreferredSize(
                    new Dimension(300, 100)
            );

            optionButtons[i].addActionListener(
                    new OptionButtonHandler(i)
            );

            buttonPanel.add(optionButtons[i]);
        }

        gamePanel.add(
                buttonPanel,
                BorderLayout.CENTER
        );

        cardPanel.add(gamePanel, "G");
    }

    private void loadCategoryFiles() {
        Path folder =
                Paths.get(QUESTION_FOLDER);

        try {
            DirectoryStream<Path> files =
                    Files.newDirectoryStream(
                            folder,
                            "*.txt"
                    );

            for (Path file : files) {
                String fileName =
                        file.getFileName().toString();

                String categoryName =
                        fileName.substring(
                                0,
                                fileName.length() - 4
                        );

                categoryFiles.put(
                        categoryName,
                        file
                );

                categoryBox.addItem(categoryName);
            }

            files.close();

        } catch (IOException e) {
            System.out.println(
                    "Could not load category files."
            );
        }
    }

    private boolean readUsername() {
        username =
                inputField.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid username."
            );

            return false;
        }

        if (username.length() > 15) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username must be 15 characters or less."
            );

            return false;
        }

        String password =
                new String(passField.getPassword());

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password must be at least 6 characters."
            );

            return false;
        }

        return true;
    }

    // Opens the window and connects, like startClient() in class.
    public void startClient() {
        setVisible(true);
        connectToServer();
    }

    private boolean connectToServer() {
        if (client != null) {
            return true;
        }

        try {
            client = new GameClient(this::handleServerMessage);
            return true;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to the server."
                            + "\nStart GameServer first."
            );

            return false;
        }
    }

    // The answer arrives later as LOGIN_OK or LOGIN_FAIL.
    private void login(boolean thenJoin) {
        if (!readUsername() || !connectToServer()) {
            return;
        }

        joinAfterLogin = thenJoin;

        client.send(
                "LOGIN",
                username,
                new String(passField.getPassword())
        );
    }

    private void loginSucceeded() {
        passAttempt = 0;

        if (joinAfterLogin) {
            joinAfterLogin = false;
            joinMatch();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Welcome " + username + "!"
            );
        }
    }

    private void loginFailed() {
        if (passAttempt == 5) {
            JOptionPane.showMessageDialog(
                    this,
                    "Login failed too many times. Closing Game..."
            );

            dispose();
            return;
        }

        passAttempt++;

        JOptionPane.showMessageDialog(
                this,
                "Login failed. Check your username and password."
        );
    }

    private void joinMatch() {
        String category =
                (String) categoryBox.getSelectedItem();

        if (category == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category."
            );

            return;
        }

        lobbyLabel.setText("Joining...");
        startMatchButton.setVisible(false);
        cardLayout.show(cardPanel, "Q");

        inMatch = true;
        client.send("JOIN", category);
    }

    // The server decides what happens; the window only displays it.
    private void handleServerMessage(String[] message) {
        switch (message[0]) {
            case "LOGIN_OK":
                loginSucceeded();
                break;

            case "LOGIN_FAIL":
                loginFailed();
                break;

            case "LEADERBOARD":
                showLeaderboard(message);
                break;

            case "ERROR":
                returnToMenu(message[1]);
                break;

            case "DISCONNECTED":
                client.close();
                client = null;
                returnToMenu("Lost connection to the server.");
                break;

            default:
                handleMatchMessage(message);
        }
    }

    private void handleMatchMessage(String[] message) {
        // Ignore anything left over from a match we already left.
        if (!inMatch) {
            return;
        }

        switch (message[0]) {
            case "LOBBY":
                showLobby(message);
                break;

            case "QUESTION":
                showQuestion(message);
                break;

            case "TIME":
                timerLabel.setText("Time: " + message[1]);
                break;

            case "REVEAL":
                disableOptions();
                statusLabel.setText(
                        "<html><center>" + message[1]
                                + "<br>" + message[2]
                                + "</center></html>"
                );
                if(message[1].equals("Correct!")) {
                    AudioPlayer.playSoundEffect(
                            VICTORY_SOUND_FILE
                    );
                } else AudioPlayer.playSoundEffect(
                        DAMAGE_SOUND_FILE
                );
                break;

            case "END":
                showResults(message);
                break;

            default:
                System.out.println("Unknown message: " + message[0]);
        }
    }

    // LOBBY, names, isHost, canStart, category, player count
    private void showLobby(String[] message) {
        boolean isHost = Boolean.parseBoolean(message[2]);

        lobbyLabel.setText(
                "<html><center>"
                        + "Lobby (" + message[5] + ")<br>"
                        + "Category: " + message[4] + "<br><br>"
                        + message[1] + "<br>"
                        + (isHost
                                ? "You are the host."
                                : "Waiting for the host...")
                        + "</center></html>"
        );

        startMatchButton.setVisible(isHost);
        startMatchButton.setEnabled(
                Boolean.parseBoolean(message[3])
        );
    }

    // QUESTION, index, total, question, 4 answers, scores
    private void showQuestion(String[] message) {
        if (message[1].equals("0")) {
            audioPlayer.startBackgroundMusic(
                    GAME_MUSIC_FILE
            );
        }

        currentQuestionIdx = Integer.parseInt(message[1]);

        questionLabel.setText(
                "<html><center>"
                        + message[3]
                        + "</center></html>"
        );

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(
                    formatButtonText(message[i + 4])
            );

            optionButtons[i].setEnabled(true);
        }

        statusLabel.setText(
                "<html><center>Question "
                        + (currentQuestionIdx + 1)
                        + " of " + message[2]
                        + "<br>" + message[8]
                        + "</center></html>"
        );

        cardLayout.show(cardPanel, "G");
    }

    private void answerQuestion(int selectedAnswer) {
        disableOptions();

        statusLabel.setText(
                "Answer sent. Waiting for the other players..."
        );

        client.send(
                "ANSWER",
                String.valueOf(currentQuestionIdx),
                String.valueOf(selectedAnswer)
        );
    }

    private void startMatch() {
        startMatchButton.setEnabled(false);
        client.send("START");
    }

    private void disableOptions() {
        for (JButton button : optionButtons) {
            button.setEnabled(false);
        }
    }

    private void leaveMatch() {
        if (inMatch && client != null) {
            client.send("LEAVE");
        }

        inMatch = false;
        audioPlayer.stopBackgroundMusic();
    }

    private void returnToMenu(String reason) {
        leaveMatch();
        cardLayout.show(cardPanel, "U");
        JOptionPane.showMessageDialog(this, reason);
    }

    // Disconnect window is closed (the game one specifically)
    @Override
    public void dispose() {
        leaveMatch();

        if (client != null) {
            client.close();
            client = null;
        }

        super.dispose();
    }

    private void updateResultColor(int total) {
        float gradMulti = (float)score / (float)total;

        int r = gradMulti < 0.5?
                255 : (int)(310 - (110*gradMulti));

        int g = gradMulti < 0.5?
                (int)(200 + (110*gradMulti)) : 255;

        resultPanel.setBackground(new Color(r, g,200));
    }

    private void showResults(String[] message) {
        inMatch = false;
        audioPlayer.stopBackgroundMusic();

        score = Integer.parseInt(message[2]);
        int total = Integer.parseInt(message[3]);

        resultLabel.setText(
                "<html><center>"
                        + "Results - "
                        + username
                        + "<br><br>"
                        + "Score: "
                        + score
                        + " out of "
                        + total
                        + "<br><br>"
                        + message[1]
                        + "</center></html>"
        );

        updateResultColor(total);
        cardLayout.show(cardPanel, "R");
    }

    private void requestLeaderboard() {
        if (connectToServer()) {
            client.send("LEADERBOARD");
        }
    }

    // LEADERBOARD, name, score, name, score, ...
    private void showLeaderboard(String[] message) {
        StringBuilder leaderboardText =
                new StringBuilder();

        leaderboardText.append(
                String.format(
                        "%-8s %-20s %s%n%n",
                        "Rank",
                        "Username",
                        "Score"
                )
        );

        int rank = 1;

        for (int i = 1; i + 1 < message.length; i += 2) {
            leaderboardText.append(
                    String.format(
                            "%-8d %-20s %s%n",
                            rank,
                            message[i],
                            message[i + 1]
                    )
            );

            rank++;
        }

        if (rank == 1) {
            leaderboardText.append(
                    "No scores have been saved yet."
            );
        }

        leaderboardTextArea.setText(
                leaderboardText.toString()
        );

        cardLayout.show(cardPanel, "L");
    }

    // Replay Method:
    private void replayGame() {
        leaveMatch();

        // Reset all User input and data:
        currentQuestionIdx = 0;
        score = 0;
        username = "";

        inputField.setText("");
        passField.setText("");

        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }

        // Send User back to Username screen:
        cardLayout.show(cardPanel, "U");
    }

    // Button Handler to get username:
    private class ButtonHandler
            implements ActionListener {

        @Override
        public void actionPerformed(
                ActionEvent event
        ) {
            AudioPlayer.playSoundEffect(
                    BUTTON_SOUND_FILE
            );

            if (event.getSource() == startButton) {
                cardLayout.show(cardPanel, "U");

            } else if (
                    event.getSource() == usernameButton
            ) {
                login(false);

            } else if (
                    event.getSource() == playButton
            ) {
                login(true);

            } else if (
                    event.getSource() == nextButton
            ) {
                leaveMatch();
                cardLayout.show(cardPanel, "U");

            } else if (
                    event.getSource() == replayButton
            ) {
                replayGame();

            } else if (
                    event.getSource() == leaderboardButton
            ) {
                requestLeaderboard();

            } else if (
                    event.getSource() == leaderboardReplayButton
            ) {
                replayGame();

            } else if (
                    event.getSource() == startMatchButton
            ) {
                startMatch();

            } else if (
                    event.getSource() == leaveLobbyButton
            ) {
                leaveMatch();
                cardLayout.show(cardPanel, "U");

            } else if (
                    event.getSource() == backToResultsButton
            ) {
                cardLayout.show(cardPanel, "R");
            }
        }
    }

    private class OptionButtonHandler
            implements ActionListener {

        private int index;

        public OptionButtonHandler(int index) {
            this.index = index;
        }

        @Override
        public void actionPerformed(
                ActionEvent event
        ) {
            AudioPlayer.playSoundEffect(
                    BUTTON_SOUND_FILE
            );

            answerQuestion(index);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CardLayoutFrame().startClient();
            }
        });
    }
}
