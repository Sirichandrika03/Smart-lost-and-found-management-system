package com.lostfound.view;

import com.lostfound.controller.UserOperations;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.User;
import com.lostfound.util.ValidationHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * LoginPanel provides authentication interface for Admin and Regular Users.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for handling button events.
 * 2. Mouse Events: Uses MouseAdapter for mouse hover effects and click tracking.
 * 3. Exception Handling: Employs try-catch-finally to catch EmptyFieldException and
 *    ValidationException, reporting errors via JOptionPane.
 */
public class LoginPanel extends JPanel implements ActionListener {

    private final UserOperations userOperations;
    private final Consumer<User> onLoginSuccess;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnFillAdmin;
    private JButton btnFillUser;

    public LoginPanel(UserOperations userOperations, Consumer<User> onLoginSuccess) {
        this.userOperations = userOperations;
        this.onLoginSuccess = onLoginSuccess;
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(UITheme.COLOR_BG);

        // Center Login Card
        JPanel card = UITheme.createCardPanel();
        card.setPreferredSize(new Dimension(460, 520));
        card.setLayout(new BorderLayout(0, 20));

        // Top Brand Header
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new javax.swing.BoxLayout(brandPanel, javax.swing.BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);

        JLabel lblBadge = new JLabel("CAMPUS SECURITY & SERVICES", SwingConstants.CENTER);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(UITheme.COLOR_PRIMARY);
        lblBadge.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("Smart Lost & Found", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(UITheme.COLOR_SECONDARY);
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Enter your credentials to access your dashboard", SwingConstants.CENTER);
        lblSubtitle.setFont(UITheme.FONT_REGULAR);
        lblSubtitle.setForeground(UITheme.COLOR_TEXT_MUTED);
        lblSubtitle.setAlignmentX(CENTER_ALIGNMENT);

        brandPanel.add(javax.swing.Box.createVerticalStrut(10));
        brandPanel.add(lblBadge);
        brandPanel.add(javax.swing.Box.createVerticalStrut(6));
        brandPanel.add(lblTitle);
        brandPanel.add(javax.swing.Box.createVerticalStrut(6));
        brandPanel.add(lblSubtitle);
        card.add(brandPanel, BorderLayout.NORTH);

        // Center Fields Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.weightx = 1.0;

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setForeground(UITheme.COLOR_TEXT_MAIN);
        txtUsername = new JTextField(18);
        UITheme.styleTextField(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.COLOR_TEXT_MAIN);
        txtPassword = new JPasswordField(18);
        UITheme.styleTextField(txtPassword);

        // Enter key listener on password field to submit
        txtPassword.addActionListener(this);

        btnLogin = UITheme.createPrimaryButton("Sign In to System");
        btnLogin.addActionListener(this); // ActionListener

        // MouseListener on login button
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnLogin.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        btnRegister = UITheme.createSecondaryButton("Register New Account");
        btnRegister.addActionListener(this); // ActionListener

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblUser, gbc);
        gbc.gridy = 1;
        formPanel.add(txtUsername, gbc);
        gbc.gridy = 2;
        formPanel.add(lblPass, gbc);
        gbc.gridy = 3;
        formPanel.add(txtPassword, gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(16, 15, 8, 15);
        formPanel.add(btnLogin, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(4, 15, 8, 15);
        formPanel.add(btnRegister, gbc);

        card.add(formPanel, BorderLayout.CENTER);

        // Bottom Demo Quick-Fill Buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new javax.swing.BoxLayout(bottomPanel, javax.swing.BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);

        JLabel lblDemo = new JLabel("Quick Demo Logins (Auto-Fill)", SwingConstants.CENTER);
        lblDemo.setFont(UITheme.FONT_SMALL);
        lblDemo.setForeground(UITheme.COLOR_TEXT_MUTED);
        lblDemo.setAlignmentX(CENTER_ALIGNMENT);

        JPanel demoButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        demoButtons.setOpaque(false);

        btnFillAdmin = new JButton("Fill Admin (admin / admin123)");
        btnFillAdmin.setFont(UITheme.FONT_SMALL);
        btnFillAdmin.setFocusPainted(false);
        btnFillAdmin.addActionListener(this); // ActionListener

        btnFillUser = new JButton("Fill User (john_doe / user123)");
        btnFillUser.setFont(UITheme.FONT_SMALL);
        btnFillUser.setFocusPainted(false);
        btnFillUser.addActionListener(this); // ActionListener

        demoButtons.add(btnFillAdmin);
        demoButtons.add(btnFillUser);

        bottomPanel.add(lblDemo);
        bottomPanel.add(demoButtons);
        bottomPanel.add(javax.swing.Box.createVerticalStrut(10));
        card.add(bottomPanel, BorderLayout.SOUTH);

        // Center card in panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.gridy = 0;
        add(card, mainGbc);
    }

    // ==========================================
    // ACTION LISTENER: Handling button events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLogin || e.getSource() == txtPassword) {
            handleLogin();
        } else if (e.getSource() == btnRegister) {
            openRegisterDialog();
        } else if (e.getSource() == btnFillAdmin) {
            txtUsername.setText("admin");
            txtPassword.setText("admin123");
        } else if (e.getSource() == btnFillUser) {
            txtUsername.setText("john_doe");
            txtPassword.setText("user123");
        }
    }

    /**
     * Handles authentication with try-catch-finally Exception Handling:
     * - Catches EmptyFieldException when fields are empty
     * - Catches ValidationException on authentication failure
     * - Displays error alerts with JOptionPane.
     */
    private void handleLogin() {
        boolean authenticated = false;
        try {
            String username = ValidationHelper.validateNotEmpty(txtUsername.getText(), "Username");
            String password = ValidationHelper.validateNotEmpty(new String(txtPassword.getPassword()), "Password");

            User user = userOperations.authenticate(username, password);
            if (user == null) {
                throw new ValidationException("Authentication", 
                        "Invalid username or password. Please verify your credentials or register a new account.");
            }

            authenticated = true;
            JOptionPane.showMessageDialog(this,
                    "Welcome back, " + user.getFullName() + "!\nLogged in as: " + user.getRoleBadge(),
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            txtPassword.setText("");
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }

        } catch (EmptyFieldException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Missing Login Field (" + ex.getFieldName() + ")",
                    JOptionPane.WARNING_MESSAGE);
            if ("Username".equalsIgnoreCase(ex.getFieldName())) {
                txtUsername.requestFocus();
            } else {
                txtPassword.requestFocus();
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.requestFocus();
            txtPassword.selectAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "System Error during login: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Login procedure finished. Result: " + authenticated);
        }
    }

    private void openRegisterDialog() {
        java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(this);
        RegisterDialog dialog = new RegisterDialog(parentWindow instanceof java.awt.Frame ? (java.awt.Frame) parentWindow : null, userOperations);
        dialog.setVisible(true);
        if (dialog.isRegistrationSuccessful()) {
            txtUsername.requestFocus();
        }
    }
}
