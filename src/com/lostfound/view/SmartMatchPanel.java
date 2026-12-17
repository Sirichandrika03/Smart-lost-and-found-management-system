package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import com.lostfound.model.MatchResult;
import com.lostfound.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * SmartMatchPanel is the intelligent matching center that correlates lost and found items.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for scan, back, and match confirmation buttons.
 * 2. Mouse Events: Detects mouse clicks on matched rows in tblMatches using MouseAdapter.
 * 3. Exception Handling: Uses try-catch-finally blocks to safely execute matching calculations
 *    and database status updates without application failure.
 */
public class SmartMatchPanel extends JPanel implements ActionListener {

    private final MainFrame mainFrame;
    private final ItemOperations itemOperations;
    private final SmartMatcher smartMatcher;
    private User currentUser;

    private JComboBox<String> cmbThreshold;
    private JTable tblMatches;
    private DefaultTableModel tableModel;
    private List<MatchResult> currentMatches;

    // Detailed side-by-side view
    private JTextArea txtLostDetails;
    private JTextArea txtFoundDetails;
    private JLabel lblScoreBadge;
    private JLabel lblReasonDetails;
    private JButton btnPairMatch;
    private JButton btnScan;
    private JButton btnBack;

    public SmartMatchPanel(MainFrame mainFrame, ItemOperations itemOperations, SmartMatcher smartMatcher) {
        this.mainFrame = mainFrame;
        this.itemOperations = itemOperations;
        this.smartMatcher = smartMatcher;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Top Control Bar Card
        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new javax.swing.BoxLayout(titlePanel, javax.swing.BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Smart Item Match Finder");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.COLOR_PURPLE);

        JLabel lblSub = new JLabel("Algorithmic similarity engine matching categories, keywords, date proximity, and campus locations.");
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(UITheme.COLOR_TEXT_MUTED);

        titlePanel.add(lblTitle);
        titlePanel.add(javax.swing.Box.createVerticalStrut(4));
        titlePanel.add(lblSub);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);

        JLabel lblThresh = new JLabel("Confidence Threshold:");
        lblThresh.setFont(UITheme.FONT_BOLD);

        cmbThreshold = new JComboBox<>(new String[]{
            "All Potential Matches (>= 40%)",
            "Medium & High Matches (>= 60%)",
            "High Confidence Only (>= 80%)"
        });
        UITheme.styleComboBox(cmbThreshold);
        cmbThreshold.addActionListener(this); // ActionListener

        btnScan = UITheme.createStyledButton("Re-Scan Matches", UITheme.COLOR_PURPLE, Color.WHITE, new Color(124, 58, 237));
        btnScan.addActionListener(this); // ActionListener

        btnBack = UITheme.createSecondaryButton("< Back to Dashboard");
        btnBack.addActionListener(this); // ActionListener

        rightControls.add(lblThresh);
        rightControls.add(cmbThreshold);
        rightControls.add(btnScan);
        rightControls.add(btnBack);

        topCard.add(titlePanel, BorderLayout.WEST);
        topCard.add(rightControls, BorderLayout.EAST);
        add(topCard, BorderLayout.NORTH);

        // 2. Center Content Split: Top Table of Matches + Bottom Side-by-Side Comparison
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.55);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);

        // Table Panel (Top)
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));

        JLabel lblTableTitle = new JLabel("Detected Potential Matches (Click any row to inspect comparison dossiers):");
        lblTableTitle.setFont(UITheme.FONT_SUBTITLE);
        lblTableTitle.setForeground(UITheme.COLOR_TEXT_MAIN);

        String[] cols = {
            "Match %", "Confidence", "Lost Item", "Found Item", "Category", "Lost Location", "Found Location", "Match Reasoning"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblMatches = new JTable(tableModel);
        UITheme.styleTable(tblMatches);
        tblMatches.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMatches.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblMatches.getColumnModel().getColumn(1).setPreferredWidth(100);
        tblMatches.getColumnModel().getColumn(2).setPreferredWidth(150);
        tblMatches.getColumnModel().getColumn(3).setPreferredWidth(150);
        tblMatches.getColumnModel().getColumn(4).setPreferredWidth(100);
        tblMatches.getColumnModel().getColumn(7).setPreferredWidth(250);

        // MOUSE EVENTS: Detect clicks on matched items in the table
        tblMatches.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMatches.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    System.out.println("[MouseEvent] Clicked on Match Table row " + row);
                    updateSelectedComparison();
                }
            }
        });

        tblMatches.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedComparison();
            }
        });

        tableCard.add(lblTableTitle, BorderLayout.NORTH);
        tableCard.add(UITheme.createScrollPane(tblMatches), BorderLayout.CENTER);
        splitPane.setTopComponent(tableCard);

        // Comparison Panel (Bottom)
        JPanel comparisonCard = UITheme.createCardPanel();
        comparisonCard.setLayout(new BorderLayout(0, 10));

        JPanel compHeader = new JPanel(new BorderLayout());
        compHeader.setOpaque(false);

        lblScoreBadge = new JLabel("Select a matched pair above to inspect side-by-side comparison details");
        lblScoreBadge.setFont(UITheme.FONT_SUBTITLE);
        lblScoreBadge.setForeground(UITheme.COLOR_PRIMARY);

        lblReasonDetails = new JLabel("");
        lblReasonDetails.setFont(UITheme.FONT_REGULAR);
        lblReasonDetails.setForeground(UITheme.COLOR_TEXT_MUTED);

        btnPairMatch = UITheme.createSuccessButton("Mark as Verified Match");
        btnPairMatch.setEnabled(false);
        btnPairMatch.addActionListener(this); // ActionListener

        compHeader.add(lblScoreBadge, BorderLayout.WEST);
        compHeader.add(btnPairMatch, BorderLayout.EAST);
        comparisonCard.add(compHeader, BorderLayout.NORTH);

        // Side-by-side dossiers
        JPanel sideBySide = new JPanel(new GridLayout(1, 2, 16, 0));
        sideBySide.setOpaque(false);

        JPanel leftDossier = new JPanel(new BorderLayout(0, 4));
        leftDossier.setOpaque(false);
        JLabel lblLeft = new JLabel("Lost Item Report Dossier:");
        lblLeft.setFont(UITheme.FONT_BOLD);
        lblLeft.setForeground(UITheme.COLOR_DANGER);
        txtLostDetails = new JTextArea();
        txtLostDetails.setFont(UITheme.FONT_REGULAR);
        txtLostDetails.setEditable(false);
        txtLostDetails.setBackground(new Color(254, 242, 242));
        txtLostDetails.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        leftDossier.add(lblLeft, BorderLayout.NORTH);
        leftDossier.add(new JScrollPane(txtLostDetails), BorderLayout.CENTER);

        JPanel rightDossier = new JPanel(new BorderLayout(0, 4));
        rightDossier.setOpaque(false);
        JLabel lblRight = new JLabel("Found Item Report Dossier:");
        lblRight.setFont(UITheme.FONT_BOLD);
        lblRight.setForeground(UITheme.COLOR_PRIMARY);
        txtFoundDetails = new JTextArea();
        txtFoundDetails.setFont(UITheme.FONT_REGULAR);
        txtFoundDetails.setEditable(false);
        txtFoundDetails.setBackground(new Color(239, 246, 255));
        txtFoundDetails.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        rightDossier.add(lblRight, BorderLayout.NORTH);
        rightDossier.add(new JScrollPane(txtFoundDetails), BorderLayout.CENTER);

        sideBySide.add(leftDossier);
        sideBySide.add(rightDossier);
        comparisonCard.add(sideBySide, BorderLayout.CENTER);

        splitPane.setBottomComponent(comparisonCard);
        add(splitPane, BorderLayout.CENTER);
    }

    public void setUser(User user) {
        this.currentUser = user;
        runMatching();
    }

    // ==========================================
    // ACTION LISTENER: Handling button events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnScan || e.getSource() == cmbThreshold) {
            runMatching();
        } else if (e.getSource() == btnBack) {
            mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
        } else if (e.getSource() == btnPairMatch) {
            handleConfirmMatch();
        }
    }

    /**
     * Executes the matching algorithm with try-catch-finally Exception Handling.
     */
    public void runMatching() {
        try {
            int threshold = 40;
            int idx = cmbThreshold.getSelectedIndex();
            if (idx == 1) threshold = 60;
            else if (idx == 2) threshold = 80;

            currentMatches = smartMatcher.findMatches(threshold);
            tableModel.setRowCount(0);

            for (MatchResult m : currentMatches) {
                tableModel.addRow(new Object[]{
                    m.getMatchScore() + "%",
                    m.getConfidenceLevel(),
                    m.getLostItem().getItemName() + " (#" + m.getLostItem().getItemId() + ")",
                    m.getFoundItem().getItemName() + " (#" + m.getFoundItem().getItemId() + ")",
                    m.getLostItem().getCategory(),
                    m.getLostItem().getLocation(),
                    m.getFoundItem().getLocation(),
                    m.getMatchReason()
                });
            }

            if (tableModel.getRowCount() > 0) {
                tblMatches.setRowSelectionInterval(0, 0);
            } else {
                lblScoreBadge.setText("No matches found above " + threshold + "% confidence threshold.");
                txtLostDetails.setText("");
                txtFoundDetails.setText("");
                btnPairMatch.setEnabled(false);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error executing similarity scan: " + ex.getMessage(),
                    "Matching Engine Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Matching scan finished. Total matches: " + tableModel.getRowCount());
        }
    }

    private void updateSelectedComparison() {
        try {
            int row = tblMatches.getSelectedRow();
            if (row < 0 || currentMatches == null || row >= currentMatches.size()) {
                btnPairMatch.setEnabled(false);
                return;
            }

            MatchResult m = currentMatches.get(row);
            LostItem lost = m.getLostItem();
            FoundItem found = m.getFoundItem();

            lblScoreBadge.setText(String.format("Match Score: %d%% (%s) | %s", 
                    m.getMatchScore(), m.getConfidenceLevel(), m.getMatchReason()));

            StringBuilder sbLost = new StringBuilder();
            sbLost.append("Item Name: ").append(lost.getItemName()).append("\n");
            sbLost.append("Category: ").append(lost.getCategory()).append("\n");
            sbLost.append("Description: ").append(lost.getDescription()).append("\n");
            sbLost.append("Lost Location: ").append(lost.getLocation()).append("\n");
            sbLost.append("Date Lost: ").append(lost.getItemDate()).append("\n");
            sbLost.append("Reported By: ").append(lost.getUserFullName()).append("\n");
            sbLost.append("Contact: ").append(lost.getContactInfo()).append("\n");
            sbLost.append("Reward Offered: ").append(lost.getReward()).append("\n");
            sbLost.append("Status: ").append(lost.getStatus());
            txtLostDetails.setText(sbLost.toString());

            StringBuilder sbFound = new StringBuilder();
            sbFound.append("Item Name: ").append(found.getItemName()).append("\n");
            sbFound.append("Category: ").append(found.getCategory()).append("\n");
            sbFound.append("Description: ").append(found.getDescription()).append("\n");
            sbFound.append("Found Location: ").append(found.getLocation()).append("\n");
            sbFound.append("Date Found: ").append(found.getItemDate()).append("\n");
            sbFound.append("Reported By: ").append(found.getUserFullName()).append("\n");
            sbFound.append("Finder Contact: ").append(found.getContactInfo()).append("\n");
            sbFound.append("Storage Vault: ").append(found.getStorageLocation()).append("\n");
            sbFound.append("Status: ").append(found.getStatus());
            txtFoundDetails.setText(sbFound.toString());

            btnPairMatch.setEnabled(true);
        } catch (Exception e) {
            System.err.println("Warning: Could not update comparison dossier: " + e.getMessage());
        }
    }

    private void handleConfirmMatch() {
        try {
            int row = tblMatches.getSelectedRow();
            if (row < 0 || currentMatches == null || row >= currentMatches.size()) return;

            MatchResult m = currentMatches.get(row);
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to pair Lost Item #" + m.getLostItem().getItemId() 
                    + " and Found Item #" + m.getFoundItem().getItemId() + " as MATCHED?\n"
                    + "This will update both items to 'Matched' status in the database.",
                    "Confirm Item Match",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                boolean u1 = itemOperations.updateLostItemStatus(m.getLostItem().getItemId(), "Matched");
                boolean u2 = itemOperations.updateFoundItemStatus(m.getFoundItem().getItemId(), "Matched");

                if (u1 && u2) {
                    JOptionPane.showMessageDialog(this,
                            "Items paired successfully!\nStatus updated to 'Matched'.\n"
                            + "Please direct the claimant to: " + m.getFoundItem().getStorageLocation()
                            + "\nFinder Contact: " + m.getFoundItem().getContactInfo(),
                            "Match Confirmed",
                            JOptionPane.INFORMATION_MESSAGE);
                    runMatching();
                } else {
                    throw new Exception("Database could not update status for both items.");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update item statuses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Confirm match operation finished.");
        }
    }
}
