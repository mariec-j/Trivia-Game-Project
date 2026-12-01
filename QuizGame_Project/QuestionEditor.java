package QuizGame_Project_Final;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import java.io.File;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import java.util.ArrayList;
import java.util.List;

public class QuestionEditor extends JFrame {

    private JTextArea questionArea;
    private JTextField[] answerFields =
            new JTextField[4];

    private JRadioButton[] correctButtons =
            new JRadioButton[4];

    private ButtonGroup correctButtonGroup;

    private DefaultListModel<QuestionData> questionModel =
            new DefaultListModel<>();

    private JList<QuestionData> questionList =
            new JList<>(questionModel);

    private int selectedQuestionIndex = -1;

    private final Color BACKGROUND_COLOR =
            new Color(235, 240, 245);

    private final Color BUTTON_COLOR =
            new Color(60, 120, 200);

    public QuestionEditor() {
        setTitle("Question Editor");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        createEditorPanel();
    }

    private void createEditorPanel() {
        JPanel mainPanel =
                new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        10,
                        10,
                        10,
                        10
                )
        );

        mainPanel.setBackground(BACKGROUND_COLOR);

        JPanel leftPanel =
                new JPanel(new BorderLayout(5, 5));

        leftPanel.setBackground(BACKGROUND_COLOR);

        JLabel listLabel =
                new JLabel(
                        "Questions in this file",
                        SwingConstants.CENTER
                );

        questionList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        questionList.addListSelectionListener(
                event -> loadSelectedQuestion()
        );

        leftPanel.add(
                listLabel,
                BorderLayout.NORTH
        );

        leftPanel.add(
                new JScrollPane(questionList),
                BorderLayout.CENTER
        );

        JPanel editorPanel =
                new JPanel(new BorderLayout(5, 5));

        editorPanel.setBackground(BACKGROUND_COLOR);

        JPanel questionPanel =
                new JPanel(new BorderLayout(5, 5));

        questionPanel.setBackground(BACKGROUND_COLOR);

        questionPanel.add(
                new JLabel("Question:"),
                BorderLayout.NORTH
        );

        questionArea =
                new JTextArea(4, 40);

        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);

        questionPanel.add(
                new JScrollPane(questionArea),
                BorderLayout.CENTER
        );

        editorPanel.add(
                questionPanel,
                BorderLayout.NORTH
        );

        JPanel answersPanel =
                new JPanel(new GridLayout(4, 1, 5, 5));

        answersPanel.setBackground(BACKGROUND_COLOR);

        correctButtonGroup =
                new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            JPanel answerPanel =
                    new JPanel(new BorderLayout(5, 5));

            answerPanel.setBackground(
                    BACKGROUND_COLOR
            );

            correctButtons[i] =
                    new JRadioButton(
                            "Correct " + (i + 1)
                    );

            correctButtons[i].setBackground(
                    BACKGROUND_COLOR
            );

            correctButtonGroup.add(
                    correctButtons[i]
            );

            answerFields[i] =
                    new JTextField();

            answerPanel.add(
                    correctButtons[i],
                    BorderLayout.WEST
            );

            answerPanel.add(
                    answerFields[i],
                    BorderLayout.CENTER
            );

            answersPanel.add(answerPanel);
        }

        editorPanel.add(
                answersPanel,
                BorderLayout.CENTER
        );

        JPanel editorButtons =
                new JPanel(new FlowLayout());

        editorButtons.setBackground(
                BACKGROUND_COLOR
        );

        JButton newButton =
                new JButton("New Question");

        JButton addButton =
                new JButton("Add / Update");

        JButton deleteButton =
                new JButton("Delete");

        JButton clearButton =
                new JButton("Clear");

        styleButton(newButton);
        styleButton(addButton);
        styleButton(deleteButton);
        styleButton(clearButton);

        newButton.addActionListener(
                event -> clearEditor()
        );

        addButton.addActionListener(
                event -> addOrUpdateQuestion()
        );

        deleteButton.addActionListener(
                event -> deleteQuestion()
        );

        clearButton.addActionListener(
                event -> clearEditor()
        );

        editorButtons.add(newButton);
        editorButtons.add(addButton);
        editorButtons.add(deleteButton);
        editorButtons.add(clearButton);

        editorPanel.add(
                editorButtons,
                BorderLayout.SOUTH
        );

        JPanel fileButtons =
                new JPanel(new FlowLayout());

        fileButtons.setBackground(BACKGROUND_COLOR);

        JButton importButton =
                new JButton("Import Text File");

        JButton exportButton =
                new JButton("Export / Save Text File");

        styleButton(importButton);
        styleButton(exportButton);

        importButton.addActionListener(
                event -> importFile()
        );

        exportButton.addActionListener(
                event -> exportFile()
        );

        fileButtons.add(importButton);
        fileButtons.add(exportButton);

        mainPanel.add(
                leftPanel,
                BorderLayout.WEST
        );

        mainPanel.add(
                editorPanel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                fileButtons,
                BorderLayout.SOUTH
        );

        add(mainPanel);
    }

    private void styleButton(JButton button) {
        button.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        14
                )
        );

        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private void addOrUpdateQuestion() {
        String question =
                questionArea.getText().trim();

        if (question.isEmpty()) {
            showMessage(
                    "Please enter a question."
            );

            return;
        }

        String[] answers =
                new String[4];

        for (int i = 0; i < 4; i++) {
            answers[i] =
                    answerFields[i].getText().trim();

            if (answers[i].isEmpty()) {
                showMessage(
                        "Please enter all four answers."
                );

                return;
            }
        }

        int correctAnswer =
                getCorrectAnswerIndex();

        if (correctAnswer == -1) {
            showMessage(
                    "Please select the correct answer."
            );

            return;
        }

        QuestionData questionData =
                new QuestionData(
                        question,
                        answers,
                        correctAnswer
                );

        if (selectedQuestionIndex == -1) {
            questionModel.addElement(questionData);

        } else {
            questionModel.set(
                    selectedQuestionIndex,
                    questionData
            );
        }

        clearEditor();
    }

    private int getCorrectAnswerIndex() {
        for (int i = 0; i < 4; i++) {
            if (correctButtons[i].isSelected()) {
                return i;
            }
        }

        return -1;
    }

    private void loadSelectedQuestion() {
        selectedQuestionIndex =
                questionList.getSelectedIndex();

        if (selectedQuestionIndex == -1) {
            return;
        }

        QuestionData questionData =
                questionModel.getElementAt(
                        selectedQuestionIndex
                );

        questionArea.setText(
                questionData.question
        );

        correctButtonGroup.clearSelection();

        for (int i = 0; i < 4; i++) {
            answerFields[i].setText(
                    questionData.answers[i]
            );

            if (i == questionData.correctAnswer) {
                correctButtons[i].setSelected(true);
            }
        }
    }

    private void deleteQuestion() {
        if (selectedQuestionIndex == -1) {
            showMessage(
                    "Select a question to delete."
            );

            return;
        }

        questionModel.remove(
                selectedQuestionIndex
        );

        clearEditor();
    }

    private void clearEditor() {
        selectedQuestionIndex = -1;
        questionList.clearSelection();
        questionArea.setText("");
        correctButtonGroup.clearSelection();

        for (JTextField answerField : answerFields) {
            answerField.setText("");
        }
    }

    private void importFile() {
        JFileChooser fileChooser =
                new JFileChooser(
                        "src/QuizGame_Project/QUESTION_FOLDER"
                );

        int result =
                fileChooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file =
                fileChooser.getSelectedFile();

        try {
            List<String> allLines =
                    Files.readAllLines(
                            file.toPath(),
                            StandardCharsets.UTF_8
                    );

            List<String> lines =
                    new ArrayList<>();

            for (String line : allLines) {
                line = line.trim();

                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }

            if (lines.size() % 5 != 0) {
                showMessage(
                        "The file must contain five lines per question."
                );

                return;
            }

            DefaultListModel<QuestionData> importedModel =
                    new DefaultListModel<>();

            for (int i = 0; i < lines.size(); i += 5) {
                String question = lines.get(i);
                String[] answers = new String[4];
                int correctAnswer = -1;

                for (int answerNumber = 0;
                     answerNumber < 4;
                     answerNumber++) {

                    String answer =
                            lines.get(i + answerNumber + 1);

                    if (answer.startsWith("*")) {
                        if (correctAnswer != -1) {
                            showMessage(
                                    "A question has more than one correct answer."
                            );

                            return;
                        }

                        correctAnswer = answerNumber;
                        answer = answer.substring(1).trim();
                    }

                    answers[answerNumber] = answer;
                }

                if (correctAnswer == -1) {
                    showMessage(
                            "Every question needs a correct answer marked with *."
                    );

                    return;
                }

                importedModel.addElement(
                        new QuestionData(
                                question,
                                answers,
                                correctAnswer
                        )
                );
            }

            questionModel.clear();

            for (int i = 0;
                 i < importedModel.size();
                 i++) {

                questionModel.addElement(
                        importedModel.getElementAt(i)
                );
            }

            clearEditor();

            showMessage(
                    "Questions imported successfully."
            );

        } catch (IOException exception) {
            showMessage(
                    "Could not import the file."
            );
        }
    }

    private void exportFile() {
        if (questionModel.isEmpty()) {
            showMessage(
                    "Add or import at least one question first."
            );

            return;
        }

        JFileChooser fileChooser =
                new JFileChooser();

        int result =
                fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file =
                fileChooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(
                    file.getAbsolutePath() + ".txt"
            );
        }

        StringBuilder output =
                new StringBuilder();

        for (int i = 0;
             i < questionModel.size();
             i++) {

            QuestionData questionData =
                    questionModel.getElementAt(i);

            output.append(
                    questionData.question
            ).append("\n");

            for (int answerNumber = 0;
                 answerNumber < 4;
                 answerNumber++) {

                if (answerNumber ==
                        questionData.correctAnswer) {

                    output.append("*");
                }

                output.append(
                        questionData.answers[answerNumber]
                ).append("\n");
            }

            output.append("\n");
        }

        try {
            Files.write(
                    file.toPath(),
                    output.toString().getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            showMessage(
                    "Questions exported successfully."
            );

        } catch (IOException exception) {
            showMessage(
                    "Could not export the file."
            );
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message
        );
    }

    private static class QuestionData {

        private String question;
        private String[] answers;
        private int correctAnswer;

        private QuestionData(
                String question,
                String[] answers,
                int correctAnswer
        ) {
            this.question = question;
            this.answers = answers;
            this.correctAnswer = correctAnswer;
        }

        @Override
        public String toString() {
            return question;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QuestionEditor editor =
                    new QuestionEditor();

            editor.setVisible(true);
        });
    }
}
