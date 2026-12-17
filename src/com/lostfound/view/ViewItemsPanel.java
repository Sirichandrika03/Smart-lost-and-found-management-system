package com.lostfound.view;

import com.lostfound.controller.ItemOperations;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidItemIdException;
import com.lostfound.exception.ValidationException;
import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import com.lostfound.util.ValidationHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * ViewItemsPanel displays all reported lost and found items with search & filter capabilities.
 * 
 * Demonstrates:
 * 1. Action Listener: Implements ActionListener for all button events.
 * 2. Mouse Events: Detects mouse clicks on Search Item button and items in the table
 *    using MouseAdapter, displaying item details upon clicking.
 * 3. Exception Handling: Validates Item IDs and input fields using custom exceptions
 *    (InvalidItemIdException, EmptyFieldException) with try-catch-finally and JOptionPane alerts.
 */
public class ViewItemsPanel extends JPanel implements ActionListener {

    private final MainFrame mainFrame;
    private final ItemOperations itemOperations;

    private JRadioButton rbLost;
    private JRadioButton rbFound;
    private JTextField txtSearchKeyword;
    private JComboBox<String> cmbSearchCategory;
    private JTextField txtSearchLocation;
    private JTextField txtSearchId;

    private JButton btnSearch;
    private JButton btnSearchId;
    private JButton btnReset;
    private JButton btnViewDetails;
    private JButton btnJumpSmartMatch;
    private JButton btnBack;

    private JTable tblItems;
    private DefaultTableModel tableModel;
    private JLabel lblResultCount;

    public ViewItemsPanel(MainFrame mainFrame, ItemOperations itemOperations) {
        this.mainFrame = mainFrame;
        this.itemOperations = itemOperations;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Top Search & Filter Bar Card
        JPanel filterCard = UITheme.createCardPanel();
        filterCard.setLayout(new BorderLayout(0, 12));

        // Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JLabel lblTitle = new JLabel("Browse & Search Reported Items");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.COLOR_SECONDARY);

        btnBack = UITheme.createSecondaryButton("< Back to Dashboard");
        btnBack.addActionListener(this); // ActionListener

        topHeader.add(lblTitle, BorderLayout.WEST);
        topHeader.add(btnBack, BorderLayout.EAST);
        filterCard.add(topHeader, BorderLayout.NORTH);

        // Filter Controls Row 1
        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        controlsRow.setOpaque(false);

        // Radio selector: Lost vs Found
        rbLost = new JRadioButton("Lost Items", true);
        rbFound = new JRadioButton("Found Items", false);
        rbLost.setFont(UITheme.FONT_BOLD);
        rbFound.setFont(UITheme.FONT_BOLD);
        rbLost.setBackground(UITheme.COLOR_CARD_BG);
        rbFound.setBackground(UITheme.COLOR_CARD_BG);

        ButtonGroup bg = new ButtonGroup();
        bg.add(rbLost);
        bg.add(rbFound);

        rbLost.addActionListener(this);
        rbFound.addActionListener(this);

        txtSearchKeyword = new JTextField(12);
        UITheme.styleTextField(txtSearchKeyword);

        cmbSearchCategory = new JComboBox<>(UITheme.CATEGORIES);
        UITheme.styleComboBox(cmbSearchCategory);

        txtSearchLocation = new JTextField(10);
        UITheme.styleTextField(txtSearchLocation);

        btnSearch = UITheme.createPrimaryButton("Search Items");
        btnSearch.addActionListener(this); // ActionListener

        // ==========================================
        // MOUSE EVENTS: Detect clicks on Search Item button
        // ==========================================
        btnSearch.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("[MouseEvent] Mouse clicked on 'Search Items' button at: " + e.getPoint());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnSearch.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        btnReset = UITheme.createSecondaryButton("Reset Filters");
        btnReset.addActionListener(this); // ActionListener

        controlsRow.add(rbLost);
        controlsRow.add(rbFound);
        controlsRow.add(new JLabel("Keyword:"));
        controlsRow.add(txtSearchKeyword);
        controlsRow.add(new JLabel("Category:"));
        controlsRow.add(cmbSearchCategory);
        controlsRow.add(new JLabel("Location:"));
        controlsRow.add(txtSearchLocation);
        controlsRow.add(btnSearch);
        controlsRow.add(btnReset);

        // Filter Controls Row 2 (Search by ID with Exception Handling)
        JPanel idSearchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        idSearchRow.setOpaque(false);

        JLabel lblId = new JLabel("Direct Lookup by Item ID:");
        lblId.setFont(UITheme.FONT_BOLD);
        txtSearchId = new JTextField(8);
        UITheme.styleTextField(txtSearchId);

        btnSearchId = UITheme.createSecondaryButton("Find by ID");
        btnSearchId.addActionListener(this); // ActionListener

        idSearchRow.add(lblId);
        idSearchRow.add(txtSearchId);
        idSearchRow.add(btnSearchId);

        JPanel combinedFilters = new JPanel(new BorderLayout(0, 4));
        combinedFilters.setOpaque(false);
        combinedFilters.add(controlsRow, BorderLayout.NORTH);
        combinedFilters.add(idSearchRow, BorderLayout.SOUTH);

        filterCard.add(combinedFilters, BorderLayout.SOUTH);
        add(filterCard, BorderLayout.NORTH);

        // 2. Table Container Card
        JPanel tableCard = UITheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableHeaderPanel = new JPanel(new BorderLayout());
        tableHeaderPanel.setOpaque(false);

        lblResultCount = new JLabel("Showing all items (Click any row to view full details)");
        lblResultCount.setFont(UITheme.FONT_BOLD);
        lblResultCount.setForeground(UITheme.COLOR_TEXT_MUTED);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionButtons.setOpaque(false);

        btnViewDetails = UITheme.createSecondaryButton("View Full Details");
        btnViewDetails.addActionListener(this); // ActionListener

        btnJumpSmartMatch = UITheme.createStyledButton("Run Smart Match", UITheme.COLOR_PURPLE, Color.WHITE, new Color(124, 58, 237));
        btnJumpSmartMatch.addActionListener(this); // ActionListener

        actionButtons.add(btnViewDetails);
        actionButtons.add(btnJumpSmartMatch);

        tableHeaderPanel.add(lblResultCount, BorderLayout.WEST);
        tableHeaderPanel.add(actionButtons, BorderLayout.EAST);
        tableCard.add(tableHeaderPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblItems = new JTable(tableModel);
        UITheme.styleTable(tblItems);

        // ==========================================
        // MOUSE EVENTS: Detect clicks on items in the table & display details
        // ==========================================
        tblItems.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblItems.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    System.out.println("[MouseEvent] Mouse clicked on Table Row: " + row + ", Click Count: " + e.getClickCount());
                    // Display item details when the user clicks an item
                    showSelectedDetails();
                }
            }
        });

        JScrollPane scrollPane = UITheme.createScrollPane(tblItems);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);

        // Initial Load
        performSearch();
    }

    public void refresh() {
        performSearch();
    }

    // ==========================================
    // ACTION LISTENER: Handling button click events
    // ==========================================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            performSearch();
        } else if (e.getSource() == btnSearchId) {
            handleSearchById();
        } else if (e.getSource() == btnReset) {
            resetFilters();
        } else if (e.getSource() == btnViewDetails) {
            showSelectedDetails();
        } else if (e.getSource() == btnJumpSmartMatch) {
            mainFrame.showView(MainFrame.VIEW_SMART_MATCH);
        } else if (e.getSource() == btnBack) {
            mainFrame.showView(MainFrame.VIEW_USER_DASHBOARD);
        } else if (e.getSource() == rbLost || e.getSource() == rbFound) {
            performSearch();
        }
    }

    /**
     * Searches items with keyword, category, and location filters.
     * Uses try-catch-finally to ensure stability.
     */
    private void performSearch() {
        try {
            String keyword = txtSearchKeyword.getText().trim();
            String category = (String) cmbSearchCategory.getSelectedItem();
            String location = txtSearchLocation.getText().trim();

            if (rbLost.isSelected()) {
                setupLostTableColumns();
                List<LostItem> items = itemOperations.searchLostItems(keyword, category, location);
                lblResultCount.setText("Showing " + items.size() + " Lost Item record(s) — Click any row to view details");
                for (LostItem item : items) {
                    tableModel.addRow(new Object[]{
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
            } else {
                setupFoundTableColumns();
                List<FoundItem> items = itemOperations.searchFoundItems(keyword, category, location);
                lblResultCount.setText("Showing " + items.size() + " Found Item record(s) — Click any row to view details");
                for (FoundItem item : items) {
                    tableModel.addRow(new Object[]{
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
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error querying items: " + ex.getMessage(),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Table refreshed with row count: " + tableModel.getRowCount());
        }
    }

    /**
     * Handles search by Item ID with Exception Handling:
     * - Catches EmptyFieldException if the ID field is blank
     * - Catches InvalidItemIdException if the ID is non-numeric, negative, or not found
     * - Displays error message via JOptionPane without crashing.
     */
    private void handleSearchById() {
        try {
            String idText = txtSearchId.getText();

            // Validate Item ID (throws EmptyFieldException or InvalidItemIdException)
            int itemId = ValidationHelper.validateItemId(idText);

            Item item = rbLost.isSelected() ? itemOperations.getLostItemById(itemId) : itemOperations.getFoundItemById(itemId);

            if (item == null) {
                throw new InvalidItemIdException(itemId, 
                        "No " + (rbLost.isSelected() ? "Lost Item" : "Found Item") + " found with ID #" + itemId + " in database.");
            }

            // Display item details dialog
            java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
            java.awt.Frame parent = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
            ItemDetailsDialog dialog = new ItemDetailsDialog(parent, item);
            dialog.setVisible(true);

        } catch (EmptyFieldException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an Item ID to search.",
                    "Empty Input Field",
                    JOptionPane.WARNING_MESSAGE);
            txtSearchId.requestFocus();
        } catch (InvalidItemIdException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Item ID Error",
                    JOptionPane.ERROR_MESSAGE);
            txtSearchId.requestFocus();
            txtSearchId.selectAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "An unexpected error occurred: " + ex.getMessage(),
                    "System Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            System.out.println("[Finally Block] Search by Item ID completed.");
        }
    }

    private void setupLostTableColumns() {
        tableModel.setDataVector(null, new Object[]{
            "ID", "Item Name", "Category", "Description", "Lost Location", "Date Lost", "Contact Info", "Reward", "Status", "Reported By"
        });
        tblItems.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblItems.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblItems.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblItems.getColumnModel().getColumn(3).setPreferredWidth(200);
        tblItems.getColumnModel().getColumn(4).setPreferredWidth(130);
    }

    private void setupFoundTableColumns() {
        tableModel.setDataVector(null, new Object[]{
            "ID", "Item Name", "Category", "Description", "Found Location", "Date Found", "Contact Info", "Storage Vault", "Status", "Reported By"
        });
        tblItems.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblItems.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblItems.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblItems.getColumnModel().getColumn(3).setPreferredWidth(200);
        tblItems.getColumnModel().getColumn(4).setPreferredWidth(130);
    }

    private void resetFilters() {
        txtSearchKeyword.setText("");
        cmbSearchCategory.setSelectedIndex(0);
        txtSearchLocation.setText("");
        txtSearchId.setText("");
        performSearch();
    }

    /**
     * Displays item details for the selected table row with Exception Handling.
     */
    private void showSelectedDetails() {
        try {
            int row = tblItems.getSelectedRow();
            if (row < 0) {
                throw new ValidationException("Table Selection", "Please click or select an item row from the table first.");
            }

            Object idObj = tableModel.getValueAt(row, 0);
            if (idObj == null) {
                throw new InvalidItemIdException("null");
            }

            int itemId = Integer.parseInt(idObj.toString());
            Item item = rbLost.isSelected() ? itemOperations.getLostItemById(itemId) : itemOperations.getFoundItemById(itemId);

            if (item != null) {
                java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
                java.awt.Frame parent = win instanceof java.awt.Frame ? (java.awt.Frame) win : null;
                ItemDetailsDialog dialog = new ItemDetailsDialog(parent, item);
                dialog.setVisible(true);
            } else {
                throw new InvalidItemIdException(itemId, "Could not retrieve details for Item #" + itemId + ".");
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selection Notice", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading item details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
