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

    JTextField fullName, username, email, phone;
    JPasswordField password;
    JButton signupButton, loginButton;
    JLabel logo, title, nameLabel, usernameLabel, emailLabel, phoneLabel, passwordLabel, prompt;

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
        logo.setBounds(510, 25, 300, 65);
        add(logo);

        JPanel panel = new JPanel(null);
        panel.setBackground(beige);
        panel.setBounds(355, 95, 545, 555);
        add(panel);

        title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setBounds(143, 22, 300, 45);
        panel.add(title);

        nameLabel = new JLabel("Full Name");
        nameLabel.setBounds(47, 78, 150, 20);
        panel.add(nameLabel);
        fullName = new JTextField();
        fullName.setBounds(47, 102, 445, 32);
        panel.add(fullName);

        usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(47, 143, 150, 20);
        panel.add(usernameLabel);
        username = new JTextField();
        username.setBounds(47, 167, 445, 32);
        panel.add(username);

        emailLabel = new JLabel("Email Address");
        emailLabel.setBounds(47, 208, 150, 20);
        panel.add(emailLabel);
        email = new JTextField();
        email.setBounds(47, 232, 445, 32);
        panel.add(email);

        phoneLabel = new JLabel("Phone Number");
        phoneLabel.setBounds(47, 273, 150, 20);
        panel.add(phoneLabel);
        phone = new JTextField();
        phone.setBounds(47, 297, 445, 32);
        panel.add(phone);

        passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(47, 338, 150, 20);
        panel.add(passwordLabel);
        password = new JPasswordField();
        password.setBounds(47, 362, 445, 32);
        panel.add(password);

        signupButton = new JButton("Sign Up");
        signupButton.setBounds(47, 414, 445, 35);
        signupButton.setBackground(gold);
        signupButton.setFocusPainted(false);
        signupButton.addActionListener(this);
        panel.add(signupButton);

        prompt = new JLabel("Go Back to");
        prompt.setBounds(190, 475, 95, 25);
        panel.add(prompt);

        loginButton = new JButton("<html><u>Log In</u></html>");
        loginButton.setForeground(red);
        loginButton.setBounds(282, 475, 70, 25);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(this);
        panel.add(loginButton);
    }

    private void clearFields() {
        fullName.setText("");
        username.setText("");
        email.setText("");
        phone.setText("");
        password.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
       if (e.getSource() == signupButton) {
            String enteredName = fullName.getText().trim();
            String enteredUsername = username.getText().trim();
            String enteredEmail = email.getText().trim();
            String enteredPhone = phone.getText().trim();
            String enteredPassword = new String(password.getPassword());

            if (enteredName.isEmpty() || enteredUsername.isEmpty() || enteredEmail.isEmpty()
                    || enteredPhone.isEmpty() || enteredPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all registration fields.",
                        "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!enteredEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                        "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!enteredPhone.matches("[0-9+() -]{7,20}")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid phone number.",
                        "Invalid Phone Number", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                db.DatabaseManager.registerUser(enteredName, enteredUsername, enteredEmail,
                        enteredPhone, enteredPassword, "BUYER");
                JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
                clearFields();
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == loginButton) {
            clearFields();
            if (mainFrame != null) {
                mainFrame.showScreen("LOGIN");
            }
        }
    }
}