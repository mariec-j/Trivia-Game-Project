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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
    private User currentUser;

    private JLabel questionLabel;
    private JLabel timerLabel;
    private JLabel resultLabel;
    private JTextArea leaderboardTextArea;

    private JButton[] optionButtons =
            new JButton[4];

    private int currentQuestionIdx;
    private int score;
    private boolean questionAnswered;
    private boolean scoreSubmitted;

    // Count failed password attempts.
    private int passAttempt = 0;

    private List<List<String>> questionPair;
    private List<Integer> correctAnswers;

    private Map<String, Path> categoryFiles =
            new LinkedHashMap<>();

    // Instantiate QuestionsLoader
    private QuestionsLoader questionsLoader =
            new QuestionsLoader();

    // Instantiate Timer
    private javax.swing.Timer timer;
    private int secondsRemaining;

    // Instantiate the audio player.
    private AudioPlayer audioPlayer =
            new AudioPlayer();

    // Audio files must be placed in this folder.
    private final String GAME_MUSIC_FILE =
            "src/QuizGame_Project_Final/AUDIO/game_music.wav";

    private final String BUTTON_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/button.wav";

    private final String DAMAGE_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/damage.wav";

    private final String VICTORY_SOUND_FILE =
            "src/QuizGame_Project_Final/AUDIO/victory.wav";
    // Initialize DEFAULT QUESTION TIME
    private final int QUESTION_TIME = 15;

    // Declaring String for Text Files
    private final String QUESTION_FOLDER =
            "src/QuizGame_Project/QUESTION_FOLDER";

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
        currentQuestionIdx = 0;
        score = 0;
        questionAnswered = false;
        scoreSubmitted = false;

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

        //add all panels to cardPanel
        add(cardPanel);

        setTitle("Game Show");
        setSize(800, 600);
        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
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
                        "Time: " + QUESTION_TIME,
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

        gamePanel.add(
                topPanel,
                BorderLayout.NORTH
        );

        nextButton =
                new JButton("Go to results");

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

    private boolean connectToServer() {
        try {
            currentUser =
                    GameClient.login(
                            username,
                            new String(passField.getPassword())
                    );

            if (currentUser == null) {
                if (passAttempt == 5) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Login failed too many times. Closing Game..."
                    );

                    passAttempt = 0;
                    System.exit(0);
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Login failed. Check your username and password."
                );

                passAttempt++;
                return false;
            }

            scoreSubmitted = false;
            passAttempt = 0;

            return true;

        } catch (IOException |
                 ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to the server."
                            + "\nStart GameServer first."
            );

            return false;
        }
    }

    private boolean importQuestions() {
        String selectedCategory =
                (String) categoryBox.getSelectedItem();

        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category."
            );

            return false;
        }

        Path selectedFile =
                categoryFiles.get(selectedCategory);

        questionsLoader.readFile(
                selectedFile.toString()
        );

        Map<Integer, List<String>> loadedQuestions =
                questionsLoader.getMap();

        Map<Integer, Integer> loadedAnswers =
                questionsLoader.getCorrectAnswers();

        questionPair =
                new ArrayList<>();

        correctAnswers =
                new ArrayList<>();

        int questionNumber = 1;

        while (loadedQuestions.containsKey(questionNumber)) {
            if (!loadedAnswers.containsKey(questionNumber)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Question "
                                + questionNumber
                                + " is missing a correct answer."
                                + "\nAdd * before the correct answer."
                );

                return false;
            }

            questionPair.add(
                    loadedQuestions.get(questionNumber)
            );

            correctAnswers.add(
                    loadedAnswers.get(questionNumber)
            );

            questionNumber++;
        }

        return !questionPair.isEmpty();
    }

    private void loadNextQuestions() {
        if (questionPair == null ||
                currentQuestionIdx >= questionPair.size()) {

            showResults();

            return;
        }

        if (currentQuestionIdx == 0) {
            audioPlayer.startBackgroundMusic(
                    GAME_MUSIC_FILE
            );
        }

        questionAnswered = false;

        List<String> currentQuestion =
                questionPair.get(currentQuestionIdx);

        questionLabel.setText(
                "<html><center>"
                        + currentQuestion.get(0)
                        + "</center></html>"
        );

        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(
                    formatButtonText(
                            currentQuestion.get(i + 1)
                    )
            );

            optionButtons[i].setEnabled(true);
        }

        startTimer();
    }

    // Creating Timer
    private void startTimer() {
        if (timer != null) {
            timer.stop();
        }

        secondsRemaining =
                QUESTION_TIME;

        timerLabel.setText(
                "Time: " + secondsRemaining
        );

        timer =
                new javax.swing.Timer(
                        1000,
                        new ActionListener() {
                            @Override
                            public void actionPerformed(
                                    ActionEvent event
                            ) {
                                secondsRemaining--;

                                timerLabel.setText(
                                        "Time: "
                                                + secondsRemaining
                                );

                                if (secondsRemaining <= 0) {
                                    answerQuestion(-1);
                                }
                            }
                        }
                );

        timer.start();
    }

    private void answerQuestion(
            int selectedAnswer
    ) {
        if (questionAnswered) {
            return;
        }

        questionAnswered = true;

        if (timer != null) {
            timer.stop();
            timer = null;
        }

        for (JButton button : optionButtons) {
            button.setEnabled(false);
        }

        if (selectedAnswer == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Time is up!"
            );

        } else if (
                selectedAnswer ==
                        correctAnswers.get(
                                currentQuestionIdx
                        )
        ) {
            score++;

            AudioPlayer.playSoundEffect(
                    VICTORY_SOUND_FILE
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Correct!"

            );

        } else {
            AudioPlayer.playSoundEffect(
                    DAMAGE_SOUND_FILE
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Incorrect!"

            );
        }

        currentQuestionIdx++;

        loadNextQuestions();
    }

    private void updateResultColor() {
        double percentage =
                (double) score / questionPair.size();

        int red =
                (int) (255 * (1 - percentage));

        int green =
                (int) (255 * percentage);

        resultPanel.setBackground(
                new Color(red, green, 200)
        );
    }

    private void saveScoreToServer() {
        if (scoreSubmitted || currentUser == null) {
            return;
        }

        try {
            currentUser =
                    GameClient.submitScore(
                            username,
                            score
                    );

            scoreSubmitted = true;

        } catch (IOException |
                 ClassNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "The score could not be saved."
                            + "\nThe local score will still be shown."
            );
        }
    }

    private void showResults() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }

        audioPlayer.stopBackgroundMusic();

        saveScoreToServer();
        updateResultColor();

        resultLabel.setText(
                "<html><center>"
                        + "Results - "
                        + username
                        + "<br><br>"
                        + "Score: "
                        + score
                        + " out of "
                        + questionPair.size()
                        + "</center></html>"
        );

        cardLayout.show(cardPanel, "R");
    }

    private void showLeaderboard() {
        try {
            List<User> leaderboard =
                    GameClient.getLeaderboard();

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

            for (User user : leaderboard) {
                leaderboardText.append(
                        String.format(
                                "%-8d %-20s %d%n",
                                rank,
                                user.getUsername(),
                                user.getScore()
                        )
                );

                rank++;
            }

            if (leaderboard.isEmpty()) {
                leaderboardText.append(
                        "No scores have been saved yet."
                );
            }

            leaderboardTextArea.setText(
                    leaderboardText.toString()
            );

            cardLayout.show(cardPanel, "L");

        } catch (IOException |
                 ClassNotFoundException exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "The leaderboard could not be loaded."
            );
        }
    }

    // Replay Method:
    private void replayGame() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }

        audioPlayer.stopBackgroundMusic();

        // Reset all User input and data:
        currentQuestionIdx = 0;
        score = 0;
        username = "";
        currentUser = null;
        questionAnswered = false;
        scoreSubmitted = false;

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
                if (readUsername() && connectToServer()) {
                    JOptionPane.showMessageDialog(
                            CardLayoutFrame.this,
                            "Welcome "
                                    + username
                                    + "!"
                    );
                }

            } else if (
                    event.getSource() == playButton
            ) {
                if (!readUsername()) {
                    return;
                }

                if (!connectToServer()) {
                    return;
                }

                if (importQuestions()) {
                    currentQuestionIdx = 0;
                    score = 0;

                    cardLayout.show(
                            cardPanel,
                            "G"
                    );

                    loadNextQuestions();
                }

            } else if (
                    event.getSource() == nextButton
            ) {
                showResults();

            } else if (
                    event.getSource() == replayButton
            ) {
                replayGame();

            } else if (
                    event.getSource() == leaderboardButton
            ) {
                showLeaderboard();

            } else if (
                    event.getSource() == leaderboardReplayButton
            ) {
                replayGame();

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
        SwingUtilities.invokeLater(() -> {
            CardLayoutFrame frame =
                    new CardLayoutFrame();

            frame.setVisible(true);
        });
    }
}
