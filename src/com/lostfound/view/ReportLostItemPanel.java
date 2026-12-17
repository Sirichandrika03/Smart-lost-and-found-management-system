package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidPhoneNumberException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.LostItem;
import com.lostfound.model.MatchResult;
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
 * ReportLostItemPanel allows users to register an item they have lost.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener interface for handling button clicks.
 * 2. Mouse Events: Uses MouseListener / MouseAdapter on the "Add Lost Item" button.
 * 3. Exception Handling: Employs try-catch-finally blocks to catch EmptyFieldException,
 *    InvalidPhoneNumberException, and ValidationException, displaying clear JOptionPane alerts.
 */
public class ReportLostItemPanel extends JPanel implements ActionListener {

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
    private JTextField txtReward;

    private JButton btnSubmit;
    private JButton btnClear;
    private JButton btnBack;

    public ReportLostItemPanel(MainFrame mainFrame, ItemOperations itemOperations, SmartMatcher smartMatcher) {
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

        JLabel lblTitle = new JLabel("Report a Lost Item");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.COLOR_DANGER);

        JLabel lblSub = new JLabel("Provide descriptive information to help campus security and finders identify your item.");
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(UITheme.COLOR_TEXT_MUTED);

        headerText.add(lblTitle);
        headerText.add(javax.swing.Box.createVerticalStrut(4));
        headerText.add(lblSub);

        btnBack = UITheme.createSecondaryButton("< Back to Dashboard");
        btnBack.addActionListener(this); // ActionListener implementation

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

        txtReward = new JTextField("None", 24);
        UITheme.styleTextField(txtReward);

        int row = 0;
        addFormRow(formCard, gbc, row++, "Item Name *:", txtItemName, "e.g. Silver Dell XPS Laptop, Blue Backpack");
        addFormRow(formCard, gbc, row++, "Item Category *:", cmbCategory, "Select the closest category");
        addFormRow(formCard, gbc, row++, "Detailed Description *:", scrollDesc, "Color, brand, serial number, distinguishing stickers or marks");
        addFormRow(formCard, gbc, row++, "Location Lost *:", txtLocation, "e.g. Central Library 2nd Floor, Room 304, Cafeteria");
        addFormRow(formCard, gbc, row++, "Date Lost (YYYY-MM-DD) *:", txtDate, "Defaults to today's date");
        addFormRow(formCard, gbc, row++, "Contact Phone / Info *:", txtContact, "Contact phone number (min 10 digits) or email");
        addFormRow(formCard, gbc, row++, "Reward Offered (Optional):", txtReward, "e.g. None, $20, Finder's token");

        // Action Buttons inside Card
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setOpaque(false);

        btnClear = UITheme.createSecondaryButton("Clear Form");
        btnClear.addActionListener(this); // ActionListener implementation

        btnSubmit = UITheme.createPrimaryButton("Submit Lost Item Report");
        btnSubmit.addActionListener(this); // ActionListener implementation

        // ==========================================
        // MOUSE EVENTS: MouseListener on Add Lost Item Button
        // ==========================================
        btnSubmit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("[MouseEvent] Mouse clicked on 'Submit Lost Item' button at point: " + e.getPoint());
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
    // ACTION LISTENER: Handling button click events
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
     * Handles lost item submission with robust Exception Handling:
     * - Catches EmptyFieldException for blank fields
     * - Catches InvalidPhoneNumberException for invalid contact numbers
     * - Catches ValidationException for invalid date or formats
     * - Uses try, catch, and finally to ensure stability and prevent crashing.
     */
    private void handleSubmit() {
        boolean success = false;
        try {
            if (currentUser == null) {
                throw new ValidationException("Authentication", "You must be logged in to report a lost item.");
            }

            // Exception Handling: Validate required fields are not empty
            String itemName = ValidationHelper.validateNotEmpty(txtItemName.getText(), "Item Name");
            String category = (String) cmbCategory.getSelectedItem();
            String description = ValidationHelper.validateNotEmpty(txtDescription.getText(), "Description");
            String location = ValidationHelper.validateNotEmpty(txtLocation.getText(), "Lost Location");
            String dateStr = ValidationHelper.validateNotEmpty(txtDate.getText(), "Date Lost");
            String contact = txtContact.getText();

            // Exception Handling: Validate phone number / contact info
            ValidationHelper.validateContactInfo(contact);

            // Exception Handling: Validate date format
            Date sqlDate = ValidationHelper.validateDate(dateStr, "Date Lost");

            String reward = txtReward.getText() != null ? txtReward.getText().trim() : "None";

            // Persist the lost item
            LostItem lostItem = new LostItem(currentUser.getUserId(), itemName, category, description, location, sqlDate, contact, reward);
            success = itemOperations.reportLostItem(lostItem);

            if (success) {
                // Check for instant smart matches
                List<MatchResult> matches = smartMatcher.findMatches();
                MatchResult potential = null;
                for (MatchResult m : matches) {
                    if (m.getLostItem().getItemId() == lostItem.getItemId()) {
                        potential = m;
                        break;
                    }
                }

                StringBuilder msg = new StringBuilder();
                msg.append("Your Lost Item report has been successfully registered!\n");
                msg.append("Report Reference ID: #").append(lostItem.getItemId()).append("\n\n");

                if (potential != null) {
                    msg.append("⚡ SMART MATCH ALERT!\n");
                    msg.append("We found a potential match already turned in:\n");
                    msg.append("• Found Item: ").append(potential.getFoundItem().getItemName()).append("\n");
                    msg.append("• Location: ").append(potential.getFoundItem().getLocation()).append("\n");
                    msg.append("• Stored at: ").append(potential.getFoundItem().getStorageLocation()).append("\n");
                    msg.append("• Match Confidence: ").append(potential.getMatchScore()).append("% (").append(potential.getConfidenceLevel()).append(")\n\n");
                    msg.append("Go to 'Smart Match Finder' tab to review and claim it!");
                } else {
                    msg.append("Our automated matching algorithm will actively scan incoming reports and notify you.");
                }

                JOptionPane.showMessageDialog(this, msg.toString(), "Report Submitted Successfully", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
            } else {
                throw new Exception("Database could not insert the item record. Please check database connectivity.");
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
                    "Invalid Phone Number Format",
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
            // Finally block executes clean-up and status logging
            System.out.println("[Finally Block] Lost Item submission attempt concluded. Success status: " + success);
        }
    }

    private void highlightField(String fieldName) {
        if ("Item Name".equalsIgnoreCase(fieldName)) txtItemName.requestFocus();
        else if ("Description".equalsIgnoreCase(fieldName)) txtDescription.requestFocus();
        else if ("Lost Location".equalsIgnoreCase(fieldName)) txtLocation.requestFocus();
        else if ("Date Lost".equalsIgnoreCase(fieldName)) txtDate.requestFocus();
        else if ("Contact Information".equalsIgnoreCase(fieldName)) txtContact.requestFocus();
    }

    private void clearForm() {
        txtItemName.setText("");
        txtDescription.setText("");
        txtLocation.setText("");
        txtDate.setText(LocalDate.now().toString());
        txtReward.setText("None");
        if (currentUser != null) {
            txtContact.setText(currentUser.getPhone() != null && !currentUser.getPhone().isEmpty() ? currentUser.getPhone() : currentUser.getEmail());
        }
    }
}
