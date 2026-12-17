package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * UserDashboardPanel provides the main dashboard for regular campus users.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for navigation and refresh actions.
 * 2. Mouse Events: Uses MouseAdapter to detect clicks on Add Lost Item, Report Found Item,
 *    and items in tblMyItems to display full item details.
 * 3. Exception Handling: Uses try-catch-finally to prevent UI crashes during database refresh.
 */
public class UserDashboardPanel extends JPanel implements ActionListener {

    private final ItemOperations itemOperations;
    private final SmartMatcher smartMatcher;
    private final MainFrame mainFrame;
    private User currentUser;

    private JLabel lblWelcome;
    private JLabel lblRoleBadge;
    private JPanel metricsPanel;
    private JTable tblMyItems;
    private DefaultTableModel modelMyItems;
    private final List<Item> displayedMyItems = new ArrayList<>();

    private JButton btnRefresh;
    private JButton btnReportLost;
    private JButton btnReportFound;
    private JButton btnSearchAll;
    private JButton btnSmartMatch;

    public UserDashboardPanel(MainFrame mainFrame, ItemOperations itemOperations, SmartMatcher smartMatcher) {
        this.mainFrame = mainFrame;
        this.itemOperations = itemOperations;
        this.smartMatcher = smartMatcher;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Top Welcome Banner
        JPanel topBanner = UITheme.createCardPanel();
        topBanner.setLayout(new BorderLayout());

        JPanel welcomeTextPanel = new JPanel();
        welcomeTextPanel.setLayout(new javax.swing.BoxLayout(welcomeTextPanel, javax.swing.BoxLayout.Y_AXIS));
        welcomeTextPanel.setOpaque(false);

        lblWelcome = new JLabel("Welcome back!");
        lblWelcome.setFont(UITheme.FONT_TITLE);
        lblWelcome.setForeground(UITheme.COLOR_SECONDARY);

        lblRoleBadge = new JLabel("Role: Campus Member");
        lblRoleBadge.setFont(UITheme.FONT_BOLD);
        lblRoleBadge.setForeground(UITheme.COLOR_PRIMARY);

        JLabel lblDesc = new JLabel("Report lost belongings, register found items, and track potential automated matches.");
        lblDesc.setFont(UITheme.FONT_REGULAR);
        lblDesc.setForeground(UITheme.COLOR_TEXT_MUTED);

        welcomeTextPanel.add(lblWelcome);
        welcomeTextPanel.add(javax.swing.Box.createVerticalStrut(4));
        welcomeTextPanel.add(lblRoleBadge);
        welcomeTextPanel.add(javax.swing.Box.createVerticalStrut(4));
        welcomeTextPanel.add(lblDesc);

        btnRefresh = UITheme.createSecondaryButton("Refresh Data");
        btnRefresh.addActionListener(this); // ActionListener

        topBanner.add(welcomeTextPanel, BorderLayout.WEST);
        topBanner.add(btnRefresh, BorderLayout.EAST);
        add(topBanner, BorderLayout.NORTH);

        // 2. Center Content (Metrics + Quick Actions + My Reports Table)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);

        // Metrics Grid (4 cards)
        metricsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        metricsPanel.setOpaque(false);
        centerPanel.add(metricsPanel, BorderLayout.NORTH);

        // Quick Actions Bar
        JPanel quickActionsCard = UITheme.createCardPanel();
        quickActionsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel lblActionsTitle = new JLabel("Quick Actions:");
        lblActionsTitle.setFont(UITheme.FONT_BOLD);
        lblActionsTitle.setForeground(UITheme.COLOR_TEXT_MAIN);

        btnReportLost = UITheme.createPrimaryButton("+ Report Lost Item");
        btnReportLost.addActionListener(this); // ActionListener

        // ==========================================
        // MOUSE EVENTS: Detect clicks on Add Lost Item button
        // ==========================================
        btnReportLost.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("[MouseEvent] Click detected on 'Report Lost Item' button from Dashboard at: " + e.getPoint());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnReportLost.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnReportLost.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        btnReportFound = UITheme.createStyledButton("+ Report Found Item", UITheme.COLOR_SUCCESS, Color.WHITE, new Color(5, 150, 105));
        btnReportFound.addActionListener(this); // ActionListener

        // ==========================================
        // MOUSE EVENTS: Detect clicks on Report Found Item button
        // ==========================================
        btnReportFound.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("[MouseEvent] Click detected on 'Report Found Item' button from Dashboard at: " + e.getPoint());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnReportFound.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnReportFound.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        btnSearchAll = UITheme.createSecondaryButton("Search All Items");
        btnSearchAll.addActionListener(this); // ActionListener

        btnSmartMatch = UITheme.createStyledButton("Smart Match Finder", UITheme.COLOR_PURPLE, Color.WHITE, new Color(124, 58, 237));
        btnSmartMatch.addActionListener(this); // ActionListener

        quickActionsCard.add(lblActionsTitle);
        quickActionsCard.add(btnReportLost);
        quickActionsCard.add(btnReportFound);
        quickActionsCard.add(btnSearchAll);
        quickActionsCard.add(btnSmartMatch);

        // My Items Table Container
        JPanel tableContainer = UITheme.createCardPanel();
        tableContainer.setLayout(new BorderLayout(0, 10));

        JLabel lblTableTitle = new JLabel("My Reported Items (Click any row to display item details)");
        lblTableTitle.setFont(UITheme.FONT_SUBTITLE);
        lblTableTitle.setForeground(UITheme.COLOR_TEXT_MAIN);

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status", "Notes / Storage"};
        modelMyItems = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tblMyItems = new JTable(modelMyItems);
        UITheme.styleTable(tblMyItems);

        // ==========================================
        // MOUSE EVENTS: Detect clicks on items in table and display details
        // ==========================================
        tblMyItems.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblMyItems.rowAtPoint(e.getPoint());
                if (row >= 0 && row < displayedMyItems.size()) {
                    Item selected = displayedMyItems.get(row);
                    System.out.println("[MouseEvent] Click detected on My Items Table row " + row + " (#" + selected.getItemId() + ")");
                    java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(UserDashboardPanel.this);
                    java.awt.Frame parent = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
                    new ItemDetailsDialog(parent, selected).setVisible(true);
                }
            }
        });

        JScrollPane scrollTable = UITheme.createScrollPane(tblMyItems);

        tableContainer.add(lblTableTitle, BorderLayout.NORTH);
        tableContainer.add(scrollTable, BorderLayout.CENTER);

        JPanel middleSection = new JPanel(new BorderLayout(0, 12));
        middleSection.setOpaque(false);
        middleSection.add(quickActionsCard, BorderLayout.NORTH);
        middleSection.add(tableContainer, BorderLayout.CENTER);

        centerPanel.add(middleSection, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void setUser(User user) {
        this.currentUser = user;
        refreshDashboard();
    }

    // ==========================================
    // ACTION LISTENER: Handling button click events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnReportLost) {
            mainFrame.showView(MainFrame.VIEW_REPORT_LOST);
        } else if (e.getSource() == btnReportFound) {
            mainFrame.showView(MainFrame.VIEW_REPORT_FOUND);
        } else if (e.getSource() == btnSearchAll) {
            mainFrame.showView(MainFrame.VIEW_ITEMS);
        } else if (e.getSource() == btnSmartMatch) {
            mainFrame.showView(MainFrame.VIEW_SMART_MATCH);
        } else if (e.getSource() == btnRefresh) {
            refreshDashboard();
        }
    }

    /**
     * Refreshes dashboard metrics and personal item activity.
     * Uses try-catch-finally to catch database exceptions and prevent crashes.
     */
    public void refreshDashboard() {
        if (currentUser == null) return;

        try {
            lblWelcome.setText("Welcome back, " + currentUser.getFullName() + "!");
            lblRoleBadge.setText(currentUser.getRoleBadge());

            // Refresh Metrics
            metricsPanel.removeAll();
            int totalLost = itemOperations.getTotalLostCount();
            int totalFound = itemOperations.getTotalFoundCount();
            int matches = smartMatcher.findMatches().size();
            int returned = itemOperations.getReturnedCount();

            metricsPanel.add(UITheme.createMetricCard("Total Lost Reported", String.valueOf(totalLost), UITheme.COLOR_DANGER));
            metricsPanel.add(UITheme.createMetricCard("Total Found Logged", String.valueOf(totalFound), UITheme.COLOR_PRIMARY));
            metricsPanel.add(UITheme.createMetricCard("Smart Matches Identified", String.valueOf(matches), UITheme.COLOR_PURPLE));
            metricsPanel.add(UITheme.createMetricCard("Returned to Owners", String.valueOf(returned), UITheme.COLOR_SUCCESS));
            metricsPanel.revalidate();
            metricsPanel.repaint();

            // Refresh User Items Table
            modelMyItems.setRowCount(0);
            displayedMyItems.clear();

            List<LostItem> myLost = itemOperations.getLostItemsByUser(currentUser.getUserId());
            for (LostItem item : myLost) {
                displayedMyItems.add(item);
                modelMyItems.addRow(new Object[]{
                    item.getItemId(),
                    item.getItemType(),
                    item.getItemName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getItemDate(),
                    item.getStatus(),
                    "Reward: " + item.getReward()
                });
            }

            List<FoundItem> myFound = itemOperations.getFoundItemsByUser(currentUser.getUserId());
            for (FoundItem item : myFound) {
                displayedMyItems.add(item);
                modelMyItems.addRow(new Object[]{
                    item.getItemId(),
                    item.getItemType(),
                    item.getItemName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getItemDate(),
                    item.getStatus(),
                    "Storage: " + item.getStorageLocation()
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to refresh dashboard: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Dashboard refreshed. Personal items loaded: " + displayedMyItems.size());
        }
    }
}
