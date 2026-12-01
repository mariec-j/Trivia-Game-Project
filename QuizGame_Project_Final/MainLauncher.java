package QuizGame_Project_Final;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainLauncher {

    public static void main(String[] args) {
        System.out.println("Starting GameServer\n\n");

        Thread serverThread = new Thread(() ->
                GameServer.main(new String[]{}));

        serverThread.start();

        MainMenuFrame mainMenu =
                new MainMenuFrame();

        mainMenu.setVisible(true);
    }

    private static class MainMenuFrame extends JFrame {

        private JPanel mainMenuPanel;
        private JButton gameButton;
        private JButton questionEditorButton;

        private final Color BACKGROUND_COLOR =
                new Color(235, 240, 245);

        private final Color BUTTON_COLOR =
                new Color(60, 120, 200);

        private final Color BUTTON_TEXT_COLOR =
                Color.WHITE;

        protected MainMenuFrame() {
            mainMenuPanel =
                    new JPanel(new BorderLayout());

            mainMenuPanel.setBackground(
                    BACKGROUND_COLOR
            );

            JLabel title =
                    new JLabel(
                            "Trivia Launcher Menu",
                            SwingConstants.CENTER
                    );

            title.setFont(
                    new Font(
                            "Arial",
                            Font.BOLD,
                            50
                    )
            );

            mainMenuPanel.add(
                    title,
                    BorderLayout.NORTH
            );

            Container buttonContainer =
                    new Container();

            JPanel buttonPanel =
                    new JPanel();

            buttonPanel.setLayout(
                    new BoxLayout(
                            buttonPanel,
                            BoxLayout.Y_AXIS
                    )
            );

            buttonPanel.setBackground(
                    BACKGROUND_COLOR
            );

            gameButton =
                    new JButton("Add Player to Quiz Game");

            styleButton(gameButton);
            gameButton.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            questionEditorButton =
                    new JButton("Question Editor");

            styleButton(questionEditorButton);
            questionEditorButton.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            buttonPanel.add(Box.createVerticalGlue());
            buttonPanel.add(gameButton);
            buttonPanel.add(
                    Box.createRigidArea(
                            new Dimension(0, 20)
                    )
            );
            buttonPanel.add(questionEditorButton);
            buttonPanel.add(Box.createVerticalGlue());
            buttonPanel.setAlignmentX(
                    SwingConstants.CENTER
            );

            mainMenuPanel.add(
                    buttonPanel,
                    BorderLayout.CENTER
            );

            add(mainMenuPanel);

            ButtonHandler handler =
                    new ButtonHandler();

            gameButton.addActionListener(handler);
            questionEditorButton.addActionListener(handler);

            setTitle("Main Menu");
            setSize(800, 600);
            setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );
            setLocationRelativeTo(null);
        }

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

        private class ButtonHandler
                implements ActionListener {

            @Override
            public void actionPerformed(
                    ActionEvent event
            ) {
                if (event.getSource() == gameButton) {
                    Thread gameButtonThread =
                            new Thread(() ->
                                    CardLayoutFrame.main(
                                            new String[]{}
                                    )
                            );

                    gameButtonThread.start();

                } else if (
                        event.getSource() ==
                                questionEditorButton
                ) {
                    Thread editorThread =
                            new Thread(() ->
                                    QuestionEditor.main(
                                            new String[]{}
                                    )
                            );

                    editorThread.start();
                }
            }
        }
    }
}
