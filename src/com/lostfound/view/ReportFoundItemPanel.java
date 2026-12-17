package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidPhoneNumberException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.FoundItem;
import com.lostfound.model.MatchResult;
import com.lostfound.model.User;
import com.lostfound.util.ValidationHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * ReportFoundItemPanel allows users to register an item they have found on campus.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener interface for button interactions.
 * 2. Mouse Events: Detects mouse clicks on "Report Found Item" button using MouseAdapter.
 * 3. Exception Handling: Employs try-catch-finally blocks to catch EmptyFieldException,
 *    InvalidPhoneNumberException, and ValidationException, reporting errors via JOptionPane.
 */
public class ReportFoundItemPanel extends JPanel implements ActionListener {

    private final MainFrame mainFrame;
    private final ItemOperations itemOperations;
    private final SmartMatcher smartMatcher;
    private User currentUser;

    private JTextField txtItemName;
    private JComboBox<String> cmbCategory;
    private JTextArea txtDescription;
    private JTextField txtLocation;
    private JTextField txtDate;
    private JTextField txtContact;
    private JTextField txtStorageLocation;

    private JButton btnSubmit;
    private JButton btnClear;
    private JButton btnBack;

    public ReportFoundItemPanel(MainFrame mainFrame, ItemOperations itemOperations, SmartMatcher smartMatcher) {
        this.mainFrame = mainFrame;
        this.itemOperations = itemOperations;
        this.smartMatcher = smartMatcher;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Header Card
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel headerText = new JPanel();
        headerText.setLayout(new javax.swing.BoxLayout(headerText, javax.swing.BoxLayout.Y_AXIS));
        headerText.setOpaque(false);

        JLabel lblTitle = new JLabel("Report a Found Item");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.COLOR_SUCCESS);

        JLabel lblSub = new JLabel("Thank you for your honesty! Help reunite this item with its rightful owner.");
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(UITheme.COLOR_TEXT_MUTED);

        headerText.add(lblTitle);
        headerText.add(javax.swing.Box.createVerticalStrut(4));
        headerText.add(lblSub);

        btnBack = UITheme.createSecondaryButton("< Back to Dashboard");
        btnBack.addActionListener(this); // ActionListener

        headerCard.add(headerText, BorderLayout.WEST);
        headerCard.add(btnBack, BorderLayout.EAST);
        add(headerCard, BorderLayout.NORTH);

        // 2. Form Card
        JPanel formCard = UITheme.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 14, 8, 14);
        gbc.weightx = 1.0;

        txtItemName = new JTextField(24);
        UITheme.styleTextField(txtItemName);

        cmbCategory = new JComboBox<>(UITheme.FORM_CATEGORIES);
        UITheme.styleComboBox(cmbCategory);

        txtDescription = new JTextArea(4, 24);
        txtDescription.setFont(UITheme.FONT_REGULAR);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));

        txtLocation = new JTextField(24);
        UITheme.styleTextField(txtLocation);

        txtDate = new JTextField(LocalDate.now().toString(), 24);
        UITheme.styleTextField(txtDate);

        txtContact = new JTextField(24);
        UITheme.styleTextField(txtContact);

        txtStorageLocation = new JTextField("Campus Security Office Room 101", 24);
        UITheme.styleTextField(txtStorageLocation);

        int row = 0;
        addFormRow(formCard, gbc, row++, "Item Name *:", txtItemName, "e.g. Black iPhone 13, Honda Car Key Fob");
        addFormRow(formCard, gbc, row++, "Item Category *:", cmbCategory, "Select item category");
        addFormRow(formCard, gbc, row++, "Description *:", scrollDesc, "Visual condition, identifying details (avoid serial numbers if private)");
        addFormRow(formCard, gbc, row++, "Found Location *:", txtLocation, "e.g. Science Block Room 304, Parking Lot B");
        addFormRow(formCard, gbc, row++, "Date Found (YYYY-MM-DD) *:", txtDate, "Date the item was discovered");
        addFormRow(formCard, gbc, row++, "Finder Phone / Contact *:", txtContact, "Contact phone number (min 10 digits) or email");
        addFormRow(formCard, gbc, row++, "Current Storage Location *:", txtStorageLocation, "Where the item has been deposited for safekeeping");

        // Action Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setOpaque(false);

        btnClear = UITheme.createSecondaryButton("Clear Form");
        btnClear.addActionListener(this); // ActionListener

        btnSubmit = UITheme.createSuccessButton("Submit Found Item Report");
        btnSubmit.addActionListener(this); // ActionListener

        // ==========================================
        // MOUSE EVENTS: MouseListener on Report Found Item Button
        // ==========================================
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("[MouseEvent] Mouse clicked on 'Report Found Item' button at: " + e.getPoint());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnSubmit.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        btnPanel.add(btnClear);
        btnPanel.add(btnSubmit);

        gbc.gridx = 1;
        gbc.gridy = row;
        formCard.add(btnPanel, gbc);

        add(formCard, BorderLayout.CENTER);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, javax.swing.JComponent comp, String hint) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        JPanel labelPanel = new JPanel();
        labelPanel.setLayout(new javax.swing.BoxLayout(labelPanel, javax.swing.BoxLayout.Y_AXIS));
        labelPanel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(UITheme.COLOR_TEXT_MAIN);

        JLabel lblHint = new JLabel(hint);
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.COLOR_TEXT_MUTED);

        labelPanel.add(label);
        labelPanel.add(lblHint);
        panel.add(labelPanel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        panel.add(comp, gbc);
    }

    public void setUser(User user) {
        this.currentUser = user;
        if (user != null && (txtContact.getText().isEmpty() || txtContact.getText().equals("None"))) {
            txtContact.setText(user.getPhone() != null && !user.getPhone().isEmpty() ? user.getPhone() : user.getEmail());
        }
    }

    // ==========================================
    // ACTION LISTENER: Handling button clicks
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSubmit) {
            handleSubmit();
        } else if (e.getSource() == btnClear) {
            clearForm();
        } else if (e.getSource() == btnBack) {
            mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
        }
    }

    /**
     * Handles found item submission with try-catch-finally Exception Handling:
     * - Catches EmptyFieldException for empty fields
     * - Catches InvalidPhoneNumberException for invalid contact numbers
     * - Catches ValidationException for format errors
     * - Uses JOptionPane for error presentation and prevents crash.
     */
    private void handleSubmit() {
        boolean success = false;
        try {
            if (currentUser == null) {
                throw new ValidationException("Authentication", "You must be logged in to report a found item.");
            }

            // Exception Handling: Validate required fields are not empty
            String itemName = ValidationHelper.validateNotEmpty(txtItemName.getText(), "Item Name");
            String category = (String) cmbCategory.getSelectedItem();
            String description = ValidationHelper.validateNotEmpty(txtDescription.getText(), "Description");
            String location = ValidationHelper.validateNotEmpty(txtLocation.getText(), "Found Location");
            String dateStr = ValidationHelper.validateNotEmpty(txtDate.getText(), "Date Found");
            String contact = txtContact.getText();

            // Exception Handling: Validate phone / contact
            ValidationHelper.validateContactInfo(contact);

            // Exception Handling: Validate date format
            Date sqlDate = ValidationHelper.validateDate(dateStr, "Date Found");

            String storage = ValidationHelper.validateNotEmpty(txtStorageLocation.getText(), "Current Storage Location");

            // Persist the found item
            FoundItem foundItem = new FoundItem(currentUser.getUserId(), itemName, category, description, location, sqlDate, contact, storage);
            success = itemOperations.reportFoundItem(foundItem);

            if (success) {
                // Check for instant smart matches
                List<MatchResult> matches = smartMatcher.findMatches();
                MatchResult potential = null;
                for (MatchResult m : matches) {
                    if (m.getFoundItem().getItemId() == foundItem.getItemId()) {
                        potential = m;
                        break;
                    }
                }

                StringBuilder msg = new StringBuilder();
                msg.append("Found Item report registered successfully!\n");
                msg.append("Reference ID: #").append(foundItem.getItemId()).append("\n\n");

                if (potential != null) {
                    msg.append("⚡ SMART MATCH FOUND!\n");
                    msg.append("This item may belong to: ").append(potential.getLostItem().getUserFullName()).append("\n");
                    msg.append("• Reported Lost Item: ").append(potential.getLostItem().getItemName()).append("\n");
                    msg.append("• Lost Location: ").append(potential.getLostItem().getLocation()).append("\n");
                    msg.append("• Match Confidence: ").append(potential.getMatchScore()).append("% (").append(potential.getConfidenceLevel()).append(")\n\n");
                    msg.append("An administrator has been alerted to review the match.");
                } else {
                    msg.append("Item logged in system and tagged with storage location.");
                }

                JOptionPane.showMessageDialog(this, msg.toString(), "Found Item Registered", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
            } else {
                throw new Exception("Database could not insert the found item record. Please check database connectivity.");
            }

        } catch (EmptyFieldException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Missing Required Field (" + ex.getFieldName() + ")",
                    JOptionPane.WARNING_MESSAGE);
            highlightField(ex.getFieldName());
        } catch (InvalidPhoneNumberException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Phone Number",
                    JOptionPane.ERROR_MESSAGE);
            txtContact.requestFocus();
            txtContact.selectAll();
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
            System.out.println("[Finally Block] Found Item submission concluded. Success status: " + success);
        }
    }

    private void highlightField(String fieldName) {
        if ("Item Name".equalsIgnoreCase(fieldName)) txtItemName.requestFocus();
        else if ("Description".equalsIgnoreCase(fieldName)) txtDescription.requestFocus();
        else if ("Found Location".equalsIgnoreCase(fieldName)) txtLocation.requestFocus();
        else if ("Date Found".equalsIgnoreCase(fieldName)) txtDate.requestFocus();
        else if ("Contact Information".equalsIgnoreCase(fieldName)) txtContact.requestFocus();
        else if ("Current Storage Location".equalsIgnoreCase(fieldName)) txtStorageLocation.requestFocus();
    }

    private void clearForm() {
        txtItemName.setText("");
        txtDescription.setText("");
        txtLocation.setText("");
        txtDate.setText(LocalDate.now().toString());
        txtStorageLocation.setText("Campus Security Office Room 101");
        if (currentUser != null) {
            txtContact.setText(currentUser.getPhone() != null && !currentUser.getPhone().isEmpty() ? currentUser.getPhone() : currentUser.getEmail());
        }
    }
}
