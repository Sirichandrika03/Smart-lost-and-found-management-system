package com.lostfound.view;

import com.lostfound.controller.ItemController;
import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatchController;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.controller.UserController;
import com.lostfound.controller.UserOperations;
import com.lostfound.database.DatabaseConnection;
import com.lostfound.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * MainFrame is the primary window for the Lost and Found Management application.
 * Utilizes CardLayout for seamless transition between functional screens.
 */
public class MainFrame extends JFrame {

    // View Identification Constants
    public static final String VIEW_LOGIN = "LOGIN";
    public static final String VIEW_USER_DASHBOARD = "USER_DASHBOARD";
    public static final String VIEW_REPORT_LOST = "REPORT_LOST";
    public static final String VIEW_REPORT_FOUND = "REPORT_FOUND";
    public static final String VIEW_ITEMS = "VIEW_ITEMS";
    public static final String VIEW_SMART_MATCH = "SMART_MATCH";
    public static final String VIEW_ADMIN_DASHBOARD = "ADMIN_DASHBOARD";

    // Controllers
    private final UserOperations userOperations;
    private final ItemOperations itemOperations;
    private final SmartMatcher smartMatcher;

    // Active Session
    private User currentUser;

    // UI Panels & Layout
    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private JPanel navBar;
    private JLabel lblUserBadge;
    private JButton btnNavAdmin;
    private JButton btnNavDashboard;
    private JButton btnNavLost;
    private JButton btnNavFound;
    private JButton btnNavItems;
    private JButton btnNavMatch;
    private JButton btnLogout;

    // View Instances
    private LoginPanel loginPanel;
    private UserDashboardPanel userDashboardPanel;
    private ReportLostItemPanel reportLostPanel;
    private ReportFoundItemPanel reportFoundPanel;
    private ViewItemsPanel viewItemsPanel;
    private SmartMatchPanel smartMatchPanel;
    private AdminDashboardPanel adminDashboardPanel;

    public MainFrame() {
        super("Smart Lost and Found Management System - Java Swing");

        // Instantiate Controllers
        this.userOperations = new UserController();
        this.itemOperations = new ItemController();
        this.smartMatcher = new SmartMatchController(itemOperations);

        initWindow();
        initNavigation();
        initViews();
        initStatusBar();

        // Start at Login view
        showLoginView();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void initNavigation() {
        navBar = new JPanel(new BorderLayout());
        navBar.setBackground(UITheme.COLOR_SIDEBAR);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.COLOR_SECONDARY),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Brand Logo & Title (Left)
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);

        JLabel lblLogo = new JLabel("🔍");
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JLabel lblAppName = new JLabel("Smart Lost & Found");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAppName.setForeground(Color.WHITE);

        brand.add(lblLogo);
        brand.add(lblAppName);
        navBar.add(brand, BorderLayout.WEST);

        // Navigation Links (Center)
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        navButtons.setOpaque(false);

        btnNavDashboard = createNavButton("Dashboard");
        btnNavDashboard.addActionListener(e -> showView(VIEW_USER_DASHBOARD));

        btnNavLost = createNavButton("+ Report Lost");
        btnNavLost.addActionListener(e -> showView(VIEW_REPORT_LOST));

        btnNavFound = createNavButton("+ Report Found");
        btnNavFound.addActionListener(e -> showView(VIEW_REPORT_FOUND));

        btnNavItems = createNavButton("Browse Items");
        btnNavItems.addActionListener(e -> showView(VIEW_ITEMS));

        btnNavMatch = createNavButton("⚡ Smart Match");
        btnNavMatch.addActionListener(e -> showView(VIEW_SMART_MATCH));

        btnNavAdmin = createNavButton("🛡️ Admin Console");
        btnNavAdmin.addActionListener(e -> showView(VIEW_ADMIN_DASHBOARD));
        btnNavAdmin.setVisible(false); // Only visible for Admin

        navButtons.add(btnNavDashboard);
        navButtons.add(btnNavLost);
        navButtons.add(btnNavFound);
        navButtons.add(btnNavItems);
        navButtons.add(btnNavMatch);
        navButtons.add(btnNavAdmin);
        navBar.add(navButtons, BorderLayout.CENTER);

        // User Profile & Logout (Right)
        JPanel userSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userSection.setOpaque(false);

        lblUserBadge = new JLabel("Not Logged In");
        lblUserBadge.setFont(UITheme.FONT_BOLD);
        lblUserBadge.setForeground(new Color(224, 231, 255));

        btnLogout = new JButton("Logout");
        btnLogout.setFont(UITheme.FONT_SMALL);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setFocusPainted(false);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> handleLogout());

        userSection.add(lblUserBadge);
        userSection.add(btnLogout);
        navBar.add(userSection, BorderLayout.EAST);

        add(navBar, BorderLayout.NORTH);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void initViews() {
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        // Create Panel Views
        loginPanel = new LoginPanel(userOperations, this::handleLoginSuccess);
        userDashboardPanel = new UserDashboardPanel(this, itemOperations, smartMatcher);
        reportLostPanel = new ReportLostItemPanel(this, itemOperations, smartMatcher);
        reportFoundPanel = new ReportFoundItemPanel(this, itemOperations, smartMatcher);
        viewItemsPanel = new ViewItemsPanel(this, itemOperations);
        smartMatchPanel = new SmartMatchPanel(this, itemOperations, smartMatcher);
        adminDashboardPanel = new AdminDashboardPanel(this, itemOperations, userOperations);

        // Register cards
        cardsPanel.add(loginPanel, VIEW_LOGIN);
        cardsPanel.add(userDashboardPanel, VIEW_USER_DASHBOARD);
        cardsPanel.add(reportLostPanel, VIEW_REPORT_LOST);
        cardsPanel.add(reportFoundPanel, VIEW_REPORT_FOUND);
        cardsPanel.add(viewItemsPanel, VIEW_ITEMS);
        cardsPanel.add(smartMatchPanel, VIEW_SMART_MATCH);
        cardsPanel.add(adminDashboardPanel, VIEW_ADMIN_DASHBOARD);

        add(cardsPanel, BorderLayout.CENTER);
    }

    private void initStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(241, 245, 249));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.COLOR_BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));

        JLabel lblDbStatus = new JLabel("Database: " + DatabaseConnection.getDbName() + " (MySQL 8.0 Community Server)");
        lblDbStatus.setFont(UITheme.FONT_SMALL);
        lblDbStatus.setForeground(UITheme.COLOR_TEXT_MUTED);

        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        JLabel lblSys = new JLabel("Java Swing Desktop PBL Application | Antigravity IDE | " + dateStr);
        lblSys.setFont(UITheme.FONT_SMALL);
        lblSys.setForeground(UITheme.COLOR_TEXT_MUTED);

        statusBar.add(lblDbStatus, BorderLayout.WEST);
        statusBar.add(lblSys, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }

    public void showView(String viewName) {
        if (currentUser == null && !VIEW_LOGIN.equals(viewName)) {
            showLoginView();
            return;
        }

        // Refresh views before presenting
        if (VIEW_USER_DASHBOARD.equals(viewName)) {
            userDashboardPanel.refreshDashboard();
        } else if (VIEW_ITEMS.equals(viewName)) {
            viewItemsPanel.refresh();
        } else if (VIEW_SMART_MATCH.equals(viewName)) {
            smartMatchPanel.runMatching();
        } else if (VIEW_ADMIN_DASHBOARD.equals(viewName)) {
            adminDashboardPanel.refreshAll();
        }

        cardLayout.show(cardsPanel, viewName);
    }

    private void showLoginView() {
        currentUser = null;
        navBar.setVisible(false);
        cardLayout.show(cardsPanel, VIEW_LOGIN);
    }

    private void handleLoginSuccess(User user) {
        this.currentUser = user;
        navBar.setVisible(true);

        // Update profile badge polymorphically
        lblUserBadge.setText(user.getFullName() + " (" + user.getRole() + ")");

        // Polymorphism: hasAdminPrivileges() determines Admin Console visibility
        btnNavAdmin.setVisible(user.hasAdminPrivileges());

        // Pass user context to all subpanels
        userDashboardPanel.setUser(user);
        reportLostPanel.setUser(user);
        reportFoundPanel.setUser(user);
        smartMatchPanel.setUser(user);
        if (user.hasAdminPrivileges()) {
            adminDashboardPanel.setUser(user);
            showView(VIEW_ADMIN_DASHBOARD);
        } else {
            showView(VIEW_USER_DASHBOARD);
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out of your session?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            showLoginView();
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }
}

