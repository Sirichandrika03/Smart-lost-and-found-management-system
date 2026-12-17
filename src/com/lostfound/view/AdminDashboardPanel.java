package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.UserOperations;
import com.lostfound.database.DatabaseConnection;
import com.lostfound.exception.InvalidItemIdException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.Admin;
import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import com.lostfound.model.User;
import com.lostfound.util.ValidationHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * AdminDashboardPanel provides administration tools for monitoring,
 * updating item statuses, managing users, and overseeing system statistics.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for administrative buttons.
 * 2. Mouse Events: Uses MouseAdapter on tblLost and tblFound to display complete item dossiers.
 * 3. Exception Handling: Catches InvalidItemIdException and ValidationException with try-catch-finally
 *    and JOptionPane error dialogs.
 */
public class AdminDashboardPanel extends JPanel implements ActionListener {

    private final MainFrame mainFrame;
    private final ItemOperations itemOperations;
    private final UserOperations userOperations;
    private User currentUser;

    // Tables & Models
    private JTable tblLost;
    private DefaultTableModel modelLost;
    private JComboBox<String> cmbLostStatus;

    private JTable tblFound;
    private DefaultTableModel modelFound;
    private JComboBox<String> cmbFoundStatus;

    private JTable tblUsers;
    private DefaultTableModel modelUsers;

    // Buttons
    private JButton btnRefresh;
    private JButton btnBack;
    private JButton btnUpdateLostStatus;
    private JButton btnDeleteLost;
    private JButton btnUpdateFoundStatus;
    private JButton btnDeleteFound;
    private JButton btnDeleteUser;

    // Stats
    private JPanel statsCardsPanel;

    public AdminDashboardPanel(MainFrame mainFrame, ItemOperations itemOperations, UserOperations userOperations) {
        this.mainFrame = mainFrame;
        this.itemOperations = itemOperations;
        this.userOperations = userOperations;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Header Banner Card
        JPanel headerCard = UITheme.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JPanel headerText = new JPanel();
        headerText.setLayout(new javax.swing.BoxLayout(headerText, javax.swing.BoxLayout.Y_AXIS));
        headerText.setOpaque(false);

        JLabel lblTitle = new JLabel("Administrator Management Console");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.COLOR_SECONDARY);

        JLabel lblSub = new JLabel("Manage lost & found inventory, update lifecycle statuses, review users, and analyze metrics.");
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(UITheme.COLOR_TEXT_MUTED);

        headerText.add(lblTitle);
        headerText.add(javax.swing.Box.createVerticalStrut(4));
        headerText.add(lblSub);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerButtons.setOpaque(false);

        btnRefresh = UITheme.createSecondaryButton("Refresh All Data");
        btnRefresh.addActionListener(this); // ActionListener

        btnBack = UITheme.createSecondaryButton("< User View");
        btnBack.addActionListener(this); // ActionListener

        headerButtons.add(btnRefresh);
        headerButtons.add(btnBack);

        headerCard.add(headerText, BorderLayout.WEST);
        headerCard.add(headerButtons, BorderLayout.EAST);
        add(headerCard, BorderLayout.NORTH);

        // 2. Tabbed Management Container
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("Manage Lost Items", buildLostTab());
        tabbedPane.addTab("Manage Found Items", buildFoundTab());
        tabbedPane.addTab("Registered Users", buildUsersTab());
        tabbedPane.addTab("System Analytics & Health", buildAnalyticsTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buildLostTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Item Name", "Category", "Description", "Location", "Date Lost", "Contact", "Reward", "Status", "Reported By"};
        modelLost = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblLost = new JTable(modelLost);
        UITheme.styleTable(tblLost);

        // MOUSE EVENTS: Click on lost item in table to display details
        tblLost.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblLost.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    showItemDetailsFromTable(tblLost, modelLost, true);
                }
            }
        });

        panel.add(UITheme.createScrollPane(tblLost), BorderLayout.CENTER);

        // Actions Bar
        JPanel actions = UITheme.createCardPanel();
        actions.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        JLabel lblStatus = new JLabel("Update Selected Status:");
        lblStatus.setFont(UITheme.FONT_BOLD);

        cmbLostStatus = new JComboBox<>(new String[]{"Lost", "Matched", "Returned", "Cancelled"});
        UITheme.styleComboBox(cmbLostStatus);

        btnUpdateLostStatus = UITheme.createPrimaryButton("Update Status");
        btnUpdateLostStatus.addActionListener(this); // ActionListener

        btnDeleteLost = UITheme.createDangerButton("Delete Selected Item");
        btnDeleteLost.addActionListener(this); // ActionListener

        actions.add(lblStatus);
        actions.add(cmbLostStatus);
        actions.add(btnUpdateLostStatus);
        actions.add(javax.swing.Box.createHorizontalStrut(20));
        actions.add(btnDeleteLost);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFoundTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Item Name", "Category", "Description", "Found Location", "Date Found", "Contact", "Storage Location", "Status", "Reported By"};
        modelFound = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblFound = new JTable(modelFound);
        UITheme.styleTable(tblFound);

        // MOUSE EVENTS: Click on found item in table to display details
        tblFound.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblFound.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    showItemDetailsFromTable(tblFound, modelFound, false);
                }
            }
        });

        panel.add(UITheme.createScrollPane(tblFound), BorderLayout.CENTER);

        // Actions Bar
        JPanel actions = UITheme.createCardPanel();
        actions.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        JLabel lblStatus = new JLabel("Update Selected Status:");
        lblStatus.setFont(UITheme.FONT_BOLD);

        cmbFoundStatus = new JComboBox<>(new String[]{"Found", "Matched", "Returned", "Disposed"});
        UITheme.styleComboBox(cmbFoundStatus);

        btnUpdateFoundStatus = UITheme.createPrimaryButton("Update Status");
        btnUpdateFoundStatus.addActionListener(this); // ActionListener

        btnDeleteFound = UITheme.createDangerButton("Delete Selected Item");
        btnDeleteFound.addActionListener(this); // ActionListener

        actions.add(lblStatus);
        actions.add(cmbFoundStatus);
        actions.add(btnUpdateFoundStatus);
        actions.add(javax.swing.Box.createHorizontalStrut(20));
        actions.add(btnDeleteFound);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[] cols = {"User ID", "Username", "Role", "Full Name", "Email Address", "Phone", "Registration Date"};
        modelUsers = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblUsers = new JTable(modelUsers);
        UITheme.styleTable(tblUsers);
        panel.add(UITheme.createScrollPane(tblUsers), BorderLayout.CENTER);

        JPanel actions = UITheme.createCardPanel();
        actions.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 8));

        btnDeleteUser = UITheme.createDangerButton("Delete Selected User Account");
        btnDeleteUser.addActionListener(this); // ActionListener

        actions.add(btnDeleteUser);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        statsCardsPanel = new JPanel(new GridLayout(2, 3, 16, 16));
        statsCardsPanel.setOpaque(false);
        panel.add(statsCardsPanel, BorderLayout.NORTH);

        JPanel diagCard = UITheme.createCardPanel();
        diagCard.setLayout(new javax.swing.BoxLayout(diagCard, javax.swing.BoxLayout.Y_AXIS));

        JLabel lblDiagTitle = new JLabel("Database Connectivity & System Configuration");
        lblDiagTitle.setFont(UITheme.FONT_SUBTITLE);
        lblDiagTitle.setForeground(UITheme.COLOR_SECONDARY);

        JLabel lblDbUrl = new JLabel("• JDBC URL: " + DatabaseConnection.getDbUrl());
        lblDbUrl.setFont(UITheme.FONT_REGULAR);

        JLabel lblDbUser = new JLabel("• Connected User: " + DatabaseConnection.getUser());
        lblDbUser.setFont(UITheme.FONT_REGULAR);

        JLabel lblStatus = new JLabel("• DB Connection Status: " + (DatabaseConnection.testConnection() ? "ACTIVE (ONLINE)" : "DISCONNECTED"));
        lblStatus.setFont(UITheme.FONT_BOLD);
        lblStatus.setForeground(DatabaseConnection.testConnection() ? UITheme.COLOR_SUCCESS : UITheme.COLOR_DANGER);

        JLabel lblEngine = new JLabel("• MySQL Version: MySQL 8.0 Community Server");
        lblEngine.setFont(UITheme.FONT_REGULAR);

        diagCard.add(lblDiagTitle);
        diagCard.add(javax.swing.Box.createVerticalStrut(10));
        diagCard.add(lblDbUrl);
        diagCard.add(javax.swing.Box.createVerticalStrut(6));
        diagCard.add(lblDbUser);
        diagCard.add(javax.swing.Box.createVerticalStrut(6));
        diagCard.add(lblStatus);
        diagCard.add(javax.swing.Box.createVerticalStrut(6));
        diagCard.add(lblEngine);

        panel.add(diagCard, BorderLayout.CENTER);
        return panel;
    }

    public void setUser(User user) {
        this.currentUser = user;
        refreshAll();
    }

    public void refreshAll() {
        loadLostItems();
        loadFoundItems();
        loadUsers();
        refreshStats();
    }

    // ==========================================
    // ACTION LISTENER: Handling button events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRefresh) {
            refreshAll();
        } else if (e.getSource() == btnBack) {
            mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
        } else if (e.getSource() == btnUpdateLostStatus) {
            handleUpdateLostStatus();
        } else if (e.getSource() == btnDeleteLost) {
            handleDeleteLostItem();
        } else if (e.getSource() == btnUpdateFoundStatus) {
            handleUpdateFoundStatus();
        } else if (e.getSource() == btnDeleteFound) {
            handleDeleteFoundItem();
        } else if (e.getSource() == btnDeleteUser) {
            handleDeleteUser();
        }
    }

    private void loadLostItems() {
        modelLost.setRowCount(0);
        List<LostItem> list = itemOperations.getAllLostItems();
        for (LostItem item : list) {
            modelLost.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getDescription(),
                item.getLocation(),
                item.getItemDate(),
                item.getContactInfo(),
                item.getReward(),
                item.getStatus(),
                item.getUserFullName()
            });
        }
    }

    private void loadFoundItems() {
        modelFound.setRowCount(0);
        List<FoundItem> list = itemOperations.getAllFoundItems();
        for (FoundItem item : list) {
            modelFound.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                item.getDescription(),
                item.getLocation(),
                item.getItemDate(),
                item.getContactInfo(),
                item.getStorageLocation(),
                item.getStatus(),
                item.getUserFullName()
            });
        }
    }

    private void loadUsers() {
        modelUsers.setRowCount(0);
        List<User> list = userOperations.getAllUsers();
        for (User u : list) {
            modelUsers.addRow(new Object[]{
                u.getUserId(),
                u.getUsername(),
                u.getRoleBadge(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                u.getCreatedAt() != null ? u.getCreatedAt().toString() : "N/A"
            });
        }
    }

    private void refreshStats() {
        statsCardsPanel.removeAll();
        int totalUsers = userOperations.getUserCount();
        int totalLost = itemOperations.getTotalLostCount();
        int totalFound = itemOperations.getTotalFoundCount();
        int matched = itemOperations.getMatchedCount();
        int returned = itemOperations.getReturnedCount();
        int totalItems = totalLost + totalFound;
        int rate = totalItems > 0 ? (int) Math.round(((double) returned / totalItems) * 100) : 0;

        statsCardsPanel.add(UITheme.createMetricCard("Registered Campus Users", String.valueOf(totalUsers), UITheme.COLOR_PRIMARY));
        statsCardsPanel.add(UITheme.createMetricCard("Total Lost Items Logged", String.valueOf(totalLost), UITheme.COLOR_DANGER));
        statsCardsPanel.add(UITheme.createMetricCard("Total Found Items Vaulted", String.valueOf(totalFound), UITheme.COLOR_PRIMARY));
        statsCardsPanel.add(UITheme.createMetricCard("Active Paired Matches", String.valueOf(matched), UITheme.COLOR_PURPLE));
        statsCardsPanel.add(UITheme.createMetricCard("Successfully Returned", String.valueOf(returned), UITheme.COLOR_SUCCESS));
        statsCardsPanel.add(UITheme.createMetricCard("Overall Resolution Rate", rate + "%", UITheme.COLOR_SUCCESS));

        statsCardsPanel.revalidate();
        statsCardsPanel.repaint();
    }

    /**
     * Handles lost item status update with Exception Handling for invalid IDs.
     */
    private void handleUpdateLostStatus() {
        try {
            int row = tblLost.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please select a lost item from the table first.");
            }

            Object idObj = modelLost.getValueAt(row, 0);
            int lostId = ValidationHelper.validateItemId(idObj.toString());
            String newStatus = (String) cmbLostStatus.getSelectedItem();

            boolean ok = itemOperations.updateLostItemStatus(lostId, newStatus);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Lost Item #" + lostId + " status updated to '" + newStatus + "'.", "Status Updated", JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                throw new Exception("Database could not update Lost Item #" + lostId + ".");
            }
        } catch (InvalidItemIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Item ID", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Lost status update action completed.");
        }
    }

    /**
     * Handles found item status update with Exception Handling for invalid IDs.
     */
    private void handleUpdateFoundStatus() {
        try {
            int row = tblFound.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please select a found item from the table first.");
            }

            Object idObj = modelFound.getValueAt(row, 0);
            int foundId = ValidationHelper.validateItemId(idObj.toString());
            String newStatus = (String) cmbFoundStatus.getSelectedItem();

            boolean ok = itemOperations.updateFoundItemStatus(foundId, newStatus);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Found Item #" + foundId + " status updated to '" + newStatus + "'.", "Status Updated", JOptionPane.INFORMATION_MESSAGE);
                refreshAll();
            } else {
                throw new Exception("Database could not update Found Item #" + foundId + ".");
            }
        } catch (InvalidItemIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Item ID", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Found status update action completed.");
        }
    }

    /**
     * Handles lost item deletion with Exception Handling.
     */
    private void handleDeleteLostItem() {
        try {
            int row = tblLost.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please select a lost item to delete.");
            }

            Object idObj = modelLost.getValueAt(row, 0);
            int lostId = ValidationHelper.validateItemId(idObj.toString());
            String name = (String) modelLost.getValueAt(row, 1);

            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete Lost Item #" + lostId + " (" + name + ")?\nThis action cannot be undone.",
                    "Confirm Permanent Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                boolean ok = itemOperations.deleteLostItem(lostId);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Item #" + lostId + " deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    refreshAll();
                } else {
                    throw new Exception("Database failed to delete Lost Item #" + lostId);
                }
            }
        } catch (InvalidItemIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Item ID", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Delete lost item action executed.");
        }
    }

    /**
     * Handles found item deletion with Exception Handling.
     */
    private void handleDeleteFoundItem() {
        try {
            int row = tblFound.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please select a found item to delete.");
            }

            Object idObj = modelFound.getValueAt(row, 0);
            int foundId = ValidationHelper.validateItemId(idObj.toString());
            String name = (String) modelFound.getValueAt(row, 1);

            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete Found Item #" + foundId + " (" + name + ")?\nThis action cannot be undone.",
                    "Confirm Permanent Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                boolean ok = itemOperations.deleteFoundItem(foundId);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Item #" + foundId + " deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    refreshAll();
                } else {
                    throw new Exception("Database failed to delete Found Item #" + foundId);
                }
            }
        } catch (InvalidItemIdException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Item ID", JOptionPane.ERROR_MESSAGE);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Notice", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting item: " + ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Delete found item action executed.");
        }
    }

    /**
     * Handles user account deletion with safety checks.
     */
    private void handleDeleteUser() {
        try {
            int row = tblUsers.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please select a user to delete.");
            }

            int userId = (int) modelUsers.getValueAt(row, 0);
            String username = (String) modelUsers.getValueAt(row, 1);

            if (currentUser != null && currentUser.getUserId() == userId) {
                throw new ValidationException("Self Deletion", "You cannot delete your own active administrator account.");
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete User #" + userId + " (" + username + ")?\nAll items reported by this user will also be removed.",
                    "Confirm Delete User",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                boolean ok = userOperations.deleteUser(userId);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "User #" + userId + " deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    refreshAll();
                } else {
                    throw new Exception("Database failed to delete User #" + userId);
                }
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] User delete attempt concluded.");
        }
    }

    private void showItemDetailsFromTable(JTable table, DefaultTableModel model, boolean isLost) {
        try {
            int row = table.getSelectedRow();
            if (row < 0) return;
            Object idObj = model.getValueAt(row, 0);
            int itemId = Integer.parseInt(idObj.toString());

            com.lostfound.model.Item item = isLost 
                    ? itemOperations.getLostItemById(itemId) 
                    : itemOperations.getFoundItemById(itemId);

            if (item != null) {
                java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
                java.awt.Frame parent = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
                new ItemDetailsDialog(parent, item).setVisible(true);
            }
        } catch (Exception e) {
            System.err.println("Notice: Could not open details on table click: " + e.getMessage());
        }
    }
}
