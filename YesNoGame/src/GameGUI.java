import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;

/**
 * Retro RPG-style Swing GUI for the Yes/No guessing game.
 */
public class GameGUI {

    private enum State {
        PLAYING,
        WON_ROUND,
        LEARN_ANSWER,
        LEARN_QUESTION,
        LEARN_YES_NO,
        MENU,
        LOAD_MENU,
        TREE_VIEW
    }

    private static final Font TITLE_FONT = new Font("Times New Roman", Font.PLAIN, 28);
    private static final Font BUTTON_FONT = new Font("Times New Roman", Font.PLAIN, 26);
    private static final Font INPUT_FONT = new Font("Times New Roman", Font.PLAIN, 24);
    private static final Font TREE_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 15);

    private static final Border DEFAULT_BTN_BORDER = BorderFactory.createLineBorder(Color.WHITE, 1);
    private static final Border HOVER_BTN_BORDER = BorderFactory.createLineBorder(new Color(180, 195, 220), 3);

    private final JFrame window;
    private final JLabel questionsCountLabel;
    private final JLabel modeLabel;
    private final JTextArea mainTextArea;
    private final JTextField inputField;
    private final JButton choice1;
    private final JButton choice2;
    private final JButton choice3;
    private final JButton choice4;
    private final JButton[] buttons;

    private Questions game;
    private State state;
    private String pendingAnswer = "";
    private String pendingQuestion = "";
    private String menuMessage = "Game Menu\nChoose an action below:";
    private String loadMessage = "Load Questions\nChoose a file to load:";

    public GameGUI() {
        game = new Questions();
        game.addFirstQuestion("Is it a mammal", "dog", "fish");
        game.startGame();

        window = new JFrame("Yes / No Game");
        window.setSize(800, 600);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.getContentPane().setBackground(Color.BLACK);
        window.setLayout(null);
        window.setResizable(false);

        JPanel topPanel = new JPanel(new GridLayout(1, 4));
        topPanel.setBounds(100, 15, 600, 50);
        topPanel.setBackground(Color.BLACK);

        JLabel questionsLabel = createHeaderLabel("Questions:");
        questionsCountLabel = createHeaderLabel("1");
        JLabel modeTitleLabel = createHeaderLabel("Mode:");
        modeLabel = createHeaderLabel("Playing");

        topPanel.add(questionsLabel);
        topPanel.add(questionsCountLabel);
        topPanel.add(modeTitleLabel);
        topPanel.add(modeLabel);
        window.add(topPanel);

        mainTextArea = new JTextArea();
        mainTextArea.setEditable(false);
        mainTextArea.setLineWrap(true);
        mainTextArea.setWrapStyleWord(true);
        mainTextArea.setBackground(Color.BLACK);
        mainTextArea.setForeground(Color.WHITE);
        mainTextArea.setFont(TITLE_FONT);
        mainTextArea.setFocusable(false);

        JScrollPane mainScrollPane = new JScrollPane(mainTextArea);
        mainScrollPane.setBounds(100, 100, 600, 215);
        mainScrollPane.setBackground(Color.BLACK);
        mainScrollPane.getViewport().setBackground(Color.BLACK);
        mainScrollPane.setBorder(BorderFactory.createEmptyBorder());
        window.add(mainScrollPane);

        inputField = new JTextField();
        inputField.setBounds(100, 325, 600, 45);
        inputField.setBackground(Color.BLACK);
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setFont(INPUT_FONT);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        inputField.setVisible(false);
        inputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChoice(1);
            }
        });
        window.add(inputField);

        JPanel choicePanel = new JPanel(new GridLayout(4, 1, 0, 0));
        choicePanel.setBounds(250, 390, 300, 150);
        choicePanel.setBackground(Color.BLACK);

        choice1 = createChoiceButton(1);
        choice2 = createChoiceButton(2);
        choice3 = createChoiceButton(3);
        choice4 = createChoiceButton(4);
        buttons = new JButton[] { choice1, choice2, choice3, choice4 };

        for (JButton button : buttons) {
            choicePanel.add(button);
        }
        window.add(choicePanel);

        installKeyboardShortcuts();

        setState(State.PLAYING);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(TITLE_FONT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private JButton createChoiceButton(final int index) {
        final JButton button = new JButton();
        button.setBackground(Color.BLACK);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(DEFAULT_BTN_BORDER);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!button.getText().isEmpty()) {
                    handleChoice(index);
                }
            }
        });
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!button.getText().isEmpty()) {
                    button.setBorder(HOVER_BTN_BORDER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBorder(DEFAULT_BTN_BORDER);
            }
        });
        return button;
    }

    private void installKeyboardShortcuts() {
        JComponent root = window.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('y'), "chooseYes");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('Y'), "chooseYes");
        root.getActionMap().put("chooseYes", createShortcutAction(1));

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('n'), "chooseNo");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('N'), "chooseNo");
        root.getActionMap().put("chooseNo", createShortcutAction(2));
    }

    private AbstractAction createShortcutAction(final int choiceIndex) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (state == State.PLAYING || state == State.LEARN_YES_NO) {
                    handleChoice(choiceIndex);
                }
            }
        };
    }

    private void setButtonLabels(String b1, String b2, String b3, String b4) {
        String[] labels = { b1, b2, b3, b4 };
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setText(labels[i]);
            buttons[i].setBorder(DEFAULT_BTN_BORDER);
        }
    }

    private void updateHeader(String mode) {
        questionsCountLabel.setText(String.valueOf(game.countQuestions()));
        modeLabel.setText(mode);
    }

    private void setState(State nextState) {
        state = nextState;
        mainTextArea.setFont(TITLE_FONT);
        mainTextArea.setLineWrap(true);
        inputField.setVisible(false);

        switch (state) {
            case PLAYING:
                Question current = game.getCurrentQuestion();
                if (current == null) {
                    game.startGame();
                    current = game.getCurrentQuestion();
                }
                if (current.isQuestion) {
                    updateHeader("Playing");
                    String q = game.ask();
                    mainTextArea.setText(q.endsWith("?") ? q : q + "?");
                } else {
                    updateHeader("Guessing");
                    mainTextArea.setText("Is it a " + current.question + "?");
                }
                setButtonLabels("Yes", "No", "Menu", "Exit");
                break;

            case WON_ROUND:
                updateHeader("Won");
                mainTextArea.setText("I know everything!!\n\nPlay again?");
                setButtonLabels("Play Again", "Menu", "", "Exit");
                break;

            case LEARN_ANSWER:
                updateHeader("Learning");
                mainTextArea.setText("I thought I knew everything!\nTell me what it was:");
                showInputField();
                setButtonLabels("Submit", "Cancel", "", "");
                break;

            case LEARN_QUESTION:
                updateHeader("Learning");
                mainTextArea.setText("What yes or no question would you ask for a " + pendingAnswer + "?");
                showInputField();
                setButtonLabels("Submit", "Cancel", "", "");
                break;

            case LEARN_YES_NO:
                updateHeader("Learning");
                mainTextArea.setText("For a " + pendingAnswer
                        + ", would your answer be Yes or No to:\n\"" + pendingQuestion + "\"?");
                setButtonLabels("Yes", "No", "Cancel", "");
                break;

            case MENU:
                updateHeader("Menu");
                mainTextArea.setText(menuMessage);
                setButtonLabels("Save Game", "Load Game", "Display Tree", "Back to Game");
                break;

            case LOAD_MENU:
                updateHeader("Load");
                mainTextArea.setText(loadMessage);
                setButtonLabels("Load Saved (game.ser)", "Load Animal (Animal.ser)", "Back", "");
                break;

            case TREE_VIEW:
                updateHeader("Tree");
                mainTextArea.setFont(TREE_FONT);
                mainTextArea.setLineWrap(false);
                mainTextArea.setText(Questions.treeToString(game.firstQuestion, 0));
                mainTextArea.setCaretPosition(0);
                setButtonLabels("Back to Menu", "Back to Game", "", "");
                break;
        }
    }

    private void showInputField() {
        inputField.setText("");
        inputField.setVisible(true);
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                inputField.requestFocusInWindow();
            }
        });
    }

    private void handleChoice(int index) {
        switch (state) {
            case PLAYING:
                handlePlayingChoice(index);
                break;
            case WON_ROUND:
                if (index == 1) {
                    game.startGame();
                    setState(State.PLAYING);
                } else if (index == 2) {
                    menuMessage = "Game Menu\nChoose an action below:";
                    setState(State.MENU);
                } else if (index == 4) {
                    System.exit(0);
                }
                break;
            case LEARN_ANSWER:
                handleLearnAnswerChoice(index);
                break;
            case LEARN_QUESTION:
                handleLearnQuestionChoice(index);
                break;
            case LEARN_YES_NO:
                if (index == 1) {
                    game.addNewQuestion(pendingQuestion, pendingAnswer, true);
                    game.startGame();
                    setState(State.PLAYING);
                } else if (index == 2) {
                    game.addNewQuestion(pendingQuestion, pendingAnswer, false);
                    game.startGame();
                    setState(State.PLAYING);
                } else if (index == 3) {
                    game.startGame();
                    setState(State.PLAYING);
                }
                break;
            case MENU:
                handleMenuChoice(index);
                break;
            case LOAD_MENU:
                handleLoadMenuChoice(index);
                break;
            case TREE_VIEW:
                if (index == 1) {
                    menuMessage = "Game Menu\nChoose an action below:";
                    setState(State.MENU);
                } else if (index == 2) {
                    setState(State.PLAYING);
                }
                break;
        }
    }

    private void handlePlayingChoice(int index) {
        Question current = game.getCurrentQuestion();
        if (index == 1) {
            if (current.isQuestion) {
                game.nextQuestion(true);
                setState(State.PLAYING);
            } else {
                setState(State.WON_ROUND);
            }
        } else if (index == 2) {
            if (current.isQuestion) {
                game.nextQuestion(false);
                setState(State.PLAYING);
            } else {
                pendingAnswer = "";
                pendingQuestion = "";
                setState(State.LEARN_ANSWER);
            }
        } else if (index == 3) {
            menuMessage = "Game Menu\nChoose an action below:";
            setState(State.MENU);
        } else if (index == 4) {
            System.exit(0);
        }
    }

    private void handleLearnAnswerChoice(int index) {
        if (index == 1) {
            String answer = inputField.getText().trim();
            if (answer.isEmpty()) {
                mainTextArea.setText("I thought I knew everything!\nTell me what it was:\n\n(Please enter an answer.)");
                inputField.requestFocusInWindow();
                return;
            }
            pendingAnswer = answer;
            setState(State.LEARN_QUESTION);
        } else if (index == 2) {
            game.startGame();
            setState(State.PLAYING);
        }
    }

    private void handleLearnQuestionChoice(int index) {
        if (index == 1) {
            String question = inputField.getText().trim();
            if (question.isEmpty()) {
                mainTextArea.setText("What yes or no question would you ask for a "
                        + pendingAnswer + "?\n\n(Please enter a question.)");
                inputField.requestFocusInWindow();
                return;
            }
            pendingQuestion = question;
            setState(State.LEARN_YES_NO);
        } else if (index == 2) {
            game.startGame();
            setState(State.PLAYING);
        }
    }

    private void handleMenuChoice(int index) {
        if (index == 1) {
            try {
                Questions.saveGame(game);
                menuMessage = "Game saved successfully!";
            } catch (IOException ex) {
                menuMessage = "Failed to save game:\n" + ex.getMessage();
            }
            setState(State.MENU);
        } else if (index == 2) {
            loadMessage = "Load Questions\nChoose a file to load:";
            setState(State.LOAD_MENU);
        } else if (index == 3) {
            setState(State.TREE_VIEW);
        } else if (index == 4) {
            setState(State.PLAYING);
        }
    }

    private void handleLoadMenuChoice(int index) {
        if (index == 1) {
            try {
                Questions loaded = Questions.loadGame();
                loaded.startGame();
                game = loaded;
                menuMessage = "Saved game loaded!";
                setState(State.MENU);
            } catch (IOException | ClassNotFoundException ex) {
                loadMessage = "Failed to load game.ser:\n" + ex.getMessage();
                setState(State.LOAD_MENU);
            }
        } else if (index == 2) {
            try {
                Questions loaded = Questions.loadAnimalGame();
                loaded.startGame();
                game = loaded;
                menuMessage = "Animal questions loaded!";
                setState(State.MENU);
            } catch (IOException | ClassNotFoundException ex) {
                loadMessage = "Failed to load Animal.ser:\n" + ex.getMessage();
                setState(State.LOAD_MENU);
            }
        } else if (index == 3) {
            menuMessage = "Game Menu\nChoose an action below:";
            setState(State.MENU);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameGUI();
            }
        });
    }
}
