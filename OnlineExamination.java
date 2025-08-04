import javax.swing.*;
import java.awt.*;

public class OnlineExamination {

    public static void main(String[] args) {
        LoginFrame loginFrame = new LoginFrame();
    }
}

// -------------------- Login Frame --------------------
class LoginFrame extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Online Examination - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton exitBtn = new JButton("Exit");
        add(loginBtn);
        add(exitBtn);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = String.valueOf(passwordField.getPassword());

            if (username.equals("student") && password.equals("1234")) {
                dispose();
                new Dashboard(username);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
            }
        });

        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }
}

// -------------------- Dashboard --------------------
class Dashboard extends JFrame {
    public Dashboard(String username) {
        setTitle("Dashboard - Welcome " + username);
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton examBtn = new JButton("Start Exam");
        JButton updateBtn = new JButton("Update Profile");
        JButton logoutBtn = new JButton("Logout");

        add(new JLabel("Welcome, " + username, SwingConstants.CENTER));
        add(examBtn);
        add(updateBtn);
        add(logoutBtn);

        examBtn.addActionListener(e -> {
            dispose();
            new ExamPanel(username);
        });

        updateBtn.addActionListener(e -> new UpdateProfile());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}

// -------------------- Update Profile --------------------
class UpdateProfile extends JFrame {
    private JPasswordField oldPass, newPass, confirmPass;

    private static String actualPassword = "1234"; // static for shared update

    public UpdateProfile() {
        setTitle("Update Profile");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        oldPass = new JPasswordField();
        newPass = new JPasswordField();
        confirmPass = new JPasswordField();

        add(new JLabel("Current Password:"));
        add(oldPass);
        add(new JLabel("New Password:"));
        add(newPass);
        add(new JLabel("Confirm New Password:"));
        add(confirmPass);

        JButton updateBtn = new JButton("Update");
        add(updateBtn);

        updateBtn.addActionListener(e -> {
            String old = new String(oldPass.getPassword());
            String newP = new String(newPass.getPassword());
            String confirm = new String(confirmPass.getPassword());

            if (!old.equals(actualPassword)) {
                JOptionPane.showMessageDialog(this, "Old password incorrect!");
            } else if (!newP.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match!");
            } else {
                actualPassword = newP;
                JOptionPane.showMessageDialog(this, "Password updated successfully!");
                dispose();
            }
        });

        setVisible(true);
    }
}

// -------------------- Exam Panel --------------------
class ExamPanel extends JFrame {
    private int currentQuestion = 0;
    private int score = 0;
    private Timer timer;
    private int timeLeft = 60; // seconds

    String[] questions = {
        "Java is a ____ language?",
        "Which company developed Java?",
        "Which keyword is used to inherit a class in Java?"
    };

    String[][] options = {
        {"Low-level", "High-level", "Assembly", "Binary"},
        {"Oracle", "Microsoft", "Apple", "IBM"},
        {"this", "super", "extends", "implements"}
    };

    int[] answers = {1, 0, 2}; // correct indexes

    JRadioButton[] optionButtons = new JRadioButton[4];
    ButtonGroup optionGroup = new ButtonGroup();
    JLabel questionLabel, timerLabel;

    public ExamPanel(String username) {
        setTitle("MCQ Exam - " + username);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridLayout(2, 1));
        questionLabel = new JLabel();
        timerLabel = new JLabel("Time Left: 60 sec", SwingConstants.RIGHT);
        top.add(questionLabel);
        top.add(timerLabel);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(4, 1));
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionGroup.add(optionButtons[i]);
            center.add(optionButtons[i]);
        }
        add(center, BorderLayout.CENTER);

        JButton nextBtn = new JButton("Next");
        add(nextBtn, BorderLayout.SOUTH);

        nextBtn.addActionListener(e -> nextQuestion());

        showQuestion();

        timer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time Left: " + timeLeft + " sec");
            if (timeLeft <= 0) {
                timer.stop();
                autoSubmit();
            }
        });
        timer.start();

        setVisible(true);
    }

    private void showQuestion() {
        optionGroup.clearSelection();
        questionLabel.setText("Q" + (currentQuestion + 1) + ": " + questions[currentQuestion]);
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(options[currentQuestion][i]);
        }
    }

    private void nextQuestion() {
        int selected = -1;
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                selected = i;
                break;
            }
        }

        if (selected == answers[currentQuestion]) {
            score++;
        }

        currentQuestion++;
        if (currentQuestion < questions.length) {
            showQuestion();
        } else {
            timer.stop();
            autoSubmit();
        }
    }

    private void autoSubmit() {
        JOptionPane.showMessageDialog(this, "Time's up or exam finished!\nYour Score: " + score + "/" + questions.length);
        dispose();
        new LoginFrame();
    }
}
