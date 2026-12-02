package gui.auth;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import gui.MainFrame;

public class CreateAccountGUI extends JPanel implements ActionListener {

    private final MainFrame mainFrame;

    JTextField email;
    JPasswordField password;
    JButton signupButton, loginButton;
    JLabel logo, title, emailLabel, passwordLabel, prompt;

    Color beige = new Color(224, 215, 192);
    Color maroon = new Color(125, 39, 55);
    Color gold = new Color(239, 190, 75);
    Color red = new Color(220, 45, 45);

    public CreateAccountGUI() {
        this(null);
    }

    public CreateAccountGUI(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setPreferredSize(new Dimension(1280, 720));
        setLayout(null);
        setBackground(Color.WHITE);

        logo = new JLabel("Shippidie");
        logo.setFont(new Font("Serif", Font.BOLD, 46));
        logo.setForeground(maroon);
        logo.setBounds(510, 45, 300, 65);
        add(logo);

        JPanel panel = new JPanel(null);
        panel.setBackground(beige);
        panel.setBounds(355, 150, 545, 435);
        add(panel);

        title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setBounds(143, 35, 300, 45);
        panel.add(title);

        emailLabel = new JLabel("E-mail");
        emailLabel.setBounds(47, 120, 100, 20);
        panel.add(emailLabel);

        email = new JTextField();
        email.setBounds(47, 147, 445, 36);
        panel.add(email);

        passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(47, 210, 100, 20);
        panel.add(passwordLabel);

        password = new JPasswordField();
        password.setBounds(47, 237, 445, 36);
        panel.add(password);

        signupButton = new JButton("Sign Up");
        signupButton.setBounds(47, 302, 445, 33);
        signupButton.setBackground(gold);
        signupButton.setFocusPainted(false);
        signupButton.addActionListener(this);
        panel.add(signupButton);

        prompt = new JLabel("Go Back to");
        prompt.setBounds(205, 365, 75, 25);
        panel.add(prompt);

        loginButton = new JButton("<html><u>Log In</u></html>");
        loginButton.setForeground(red);
        loginButton.setBounds(278, 365, 70, 25);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(this);
        panel.add(loginButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       if (e.getSource() == signupButton) {
    String userEmail = email.getText().trim();
    String userPass = new String(password.getPassword());

    if (userEmail.isEmpty() || userPass.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter both email and password.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try {
        if (db.DatabaseManager.emailExists(userEmail)) {
            JOptionPane.showMessageDialog(this, "An account with this email already exists.", "Duplicate Email", JOptionPane.ERROR_MESSAGE);
            return;
        }

        db.DatabaseManager.registerUser("", userEmail, userPass, "BUYER");
        JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
        email.setText("");
        password.setText("");

    } catch (java.sql.SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

        } else if (e.getSource() == loginButton) {
            email.setText("");
            password.setText("");
            if (mainFrame != null) {
                mainFrame.showScreen("LOGIN");
            }
        }
    }
}