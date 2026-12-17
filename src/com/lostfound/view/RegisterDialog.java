package com.lostfound.view;

import com.lostfound.controller.UserOperations;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidPhoneNumberException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.Admin;
import com.lostfound.model.RegularUser;
import com.lostfound.model.User;
import com.lostfound.util.ValidationHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * RegisterDialog provides a modal window for new user registration.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for handling button events.
 * 2. Exception Handling: Employs try-catch-finally blocks to catch EmptyFieldException,
 *    InvalidPhoneNumberException, and ValidationException, reporting errors via JOptionPane.
 */
public class RegisterDialog extends JDialog implements ActionListener {

    private final UserOperations userOperations;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JComboBox<String> cmbRole;

    private JButton btnCancel;
    private JButton btnRegister;

    private boolean registrationSuccessful = false;

    public RegisterDialog(Frame owner, UserOperations userOperations) {
        super(owner, "Register New Account", true);
        this.userOperations = userOperations;
        initComponents();
    }

    private void initComponents() {
        setSize(460, 520);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.COLOR_BG);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.COLOR_SIDEBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel lblTitle = new JLabel("Create Your Account");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Join the Smart Lost and Found Campus Network");
        lblSubtitle.setFont(UITheme.FONT_REGULAR);
        lblSubtitle.setForeground(new Color(203, 213, 225));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Form Card Panel
        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 12, 6, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtUsername = new JTextField(18);
        UITheme.styleTextField(txtUsername);

        txtPassword = new JPasswordField(18);
        UITheme.styleTextField(txtPassword);

        txtConfirmPassword = new JPasswordField(18);
        UITheme.styleTextField(txtConfirmPassword);

        txtFullName = new JTextField(18);
        UITheme.styleTextField(txtFullName);

        txtEmail = new JTextField(18);
        UITheme.styleTextField(txtEmail);

        txtPhone = new JTextField(18);
        UITheme.styleTextField(txtPhone);

        cmbRole = new JComboBox<>(new String[]{"USER", "ADMIN"});
        UITheme.styleComboBox(cmbRole);

        int row = 0;
        addFormRow(formCard, gbc, row++, "Full Name *:", txtFullName);
        addFormRow(formCard, gbc, row++, "Username *:", txtUsername);
        addFormRow(formCard, gbc, row++, "Password *:", txtPassword);
        addFormRow(formCard, gbc, row++, "Confirm Password *:", txtConfirmPassword);
        addFormRow(formCard, gbc, row++, "Email Address *:", txtEmail);
        addFormRow(formCard, gbc, row++, "Phone Number (min 10 digits) *:", txtPhone);
        addFormRow(formCard, gbc, row++, "Account Role:", cmbRole);

        add(formCard, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        buttonPanel.setBackground(UITheme.COLOR_BG);

        btnCancel = UITheme.createSecondaryButton("Cancel");
        btnCancel.addActionListener(this); // ActionListener

        btnRegister = UITheme.createPrimaryButton("Create Account");
        btnRegister.addActionListener(this); // ActionListener

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnRegister);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, javax.swing.JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(UITheme.COLOR_TEXT_MAIN);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    // ==========================================
    // ACTION LISTENER: Handling button click events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegister) {
            handleRegistration();
        } else if (e.getSource() == btnCancel) {
            dispose();
        }
    }

    /**
     * Handles account registration with try-catch-finally Exception Handling:
     * - Catches EmptyFieldException for any blank inputs
     * - Catches InvalidPhoneNumberException for invalid contact numbers
     * - Catches ValidationException for password length/match or email syntax
     * - Uses JOptionPane for user alerts.
     */
    private void handleRegistration() {
        try {
            // Validate required fields not empty
            String fullName = ValidationHelper.validateNotEmpty(txtFullName.getText(), "Full Name");
            String username = ValidationHelper.validateNotEmpty(txtUsername.getText(), "Username");
            String password = ValidationHelper.validateNotEmpty(new String(txtPassword.getPassword()), "Password");
            String confirmPass = ValidationHelper.validateNotEmpty(new String(txtConfirmPassword.getPassword()), "Confirm Password");
            String email = ValidationHelper.validateEmail(txtEmail.getText());
            String phone = ValidationHelper.validatePhoneNumber(txtPhone.getText());
            String role = (String) cmbRole.getSelectedItem();

            if (password.length() < 4) {
                throw new ValidationException("Password", "Password must be at least 4 characters long.");
            }

            if (!password.equals(confirmPass)) {
                throw new ValidationException("Confirm Password", "Password and Confirm Password do not match.");
            }

            if (userOperations.isUsernameTaken(username)) {
                throw new ValidationException("Username", "Username '" + username + "' is already registered. Please choose another username.");
            }

            // Polymorphic instantiation based on selected role
            User newUser;
            if ("ADMIN".equalsIgnoreCase(role)) {
                newUser = new Admin(0, username, password, fullName, email, phone);
            } else {
                newUser = new RegularUser(0, username, password, fullName, email, phone);
            }

            boolean success = userOperations.registerUser(newUser);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                        "Account registered successfully!\nYou can now log in using your credentials.", 
                        "Registration Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                registrationSuccessful = true;
                dispose();
            } else {
                throw new Exception("Database could not register account. Please check database connectivity.");
            }

        } catch (EmptyFieldException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Missing Field (" + ex.getFieldName() + ")",
                    JOptionPane.WARNING_MESSAGE);
        } catch (InvalidPhoneNumberException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Phone Number Error",
                    JOptionPane.ERROR_MESSAGE);
            txtPhone.requestFocus();
            txtPhone.selectAll();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validation Error (" + ex.getFieldName() + ")",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "An unexpected error occurred: " + ex.getMessage(),
                    "System Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Registration attempt finished. Successful: " + registrationSuccessful);
        }
    }

    public boolean isRegistrationSuccessful() {
        return registrationSuccessful;
    }
}
