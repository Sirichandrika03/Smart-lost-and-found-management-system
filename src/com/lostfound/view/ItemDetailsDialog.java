package com.lostfound.view;

import com.lostfound.model.FoundItem;
import com.lostfound.model.Item;
import com.lostfound.model.LostItem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * ItemDetailsDialog displays a complete dossier view of a selected Lost or Found item.
 * 
 * Demonstrates Polymorphism:
 * Accepts any object inheriting from Item (LostItem or FoundItem) and uses polymorphic
 * method calls to display item-specific properties.
 */
public class ItemDetailsDialog extends JDialog {

    private final Item item;

    public ItemDetailsDialog(Frame owner, Item item) {
        super(owner, "Item Dossier Details - #" + (item != null ? item.getItemId() : ""), true);
        this.item = item;
        initComponents();
    }

    private void initComponents() {
        setSize(520, 560);
        setLocationRelativeTo(getOwner());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.COLOR_BG);

        if (item == null) {
            add(new JLabel("No item data provided.", JLabel.CENTER), BorderLayout.CENTER);
            return;
        }

        boolean isLost = item instanceof LostItem;

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(isLost ? UITheme.COLOR_DANGER : UITheme.COLOR_PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel lblHeader = new JLabel(item.getItemType().toUpperCase() + " DOSSIER");
        lblHeader.setFont(UITheme.FONT_TITLE);
        lblHeader.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Reference ID: #" + item.getItemId() + " | Status: " + item.getStatus());
        lblSub.setFont(UITheme.FONT_REGULAR);
        lblSub.setForeground(new Color(241, 245, 249));

        headerPanel.add(lblHeader, BorderLayout.NORTH);
        headerPanel.add(lblSub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Body Card
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 12, 6, 12);
        gbc.weightx = 1.0;

        int row = 0;
        addDetailRow(card, gbc, row++, "Item Name:", item.getItemName());
        addDetailRow(card, gbc, row++, "Category:", item.getCategory());
        addDetailRow(card, gbc, row++, item.getLocationLabel() + ":", item.getLocation());
        addDetailRow(card, gbc, row++, item.getDateLabel() + ":", item.getItemDate() != null ? item.getItemDate().toString() : "N/A");
        addDetailRow(card, gbc, row++, "Contact Information:", item.getContactInfo());
        addDetailRow(card, gbc, row++, "Reported By:", item.getUserFullName());

        // Polymorphic specific details
        if (isLost) {
            LostItem lost = (LostItem) item;
            addDetailRow(card, gbc, row++, "Reward Offered:", lost.getReward());
        } else if (item instanceof FoundItem) {
            FoundItem found = (FoundItem) item;
            addDetailRow(card, gbc, row++, "Storage Vault Location:", found.getStorageLocation());
        }

        // Description Area
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.weightx = 0.35;
        JLabel lblDesc = new JLabel("Full Description:");
        lblDesc.setFont(UITheme.FONT_BOLD);
        lblDesc.setForeground(UITheme.COLOR_TEXT_MAIN);
        card.add(lblDesc, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        JTextArea txtDesc = new JTextArea(item.getDescription(), 4, 20);
        txtDesc.setFont(UITheme.FONT_REGULAR);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(new Color(248, 250, 252));
        txtDesc.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        scrollDesc.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        card.add(scrollDesc, gbc);

        add(card, BorderLayout.CENTER);

        // Footer Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        footer.setBackground(UITheme.COLOR_BG);

        JButton btnClose = UITheme.createPrimaryButton("Close");
        btnClose.addActionListener(e -> dispose());

        footer.add(btnClose);
        add(footer, BorderLayout.SOUTH);
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, String valueText) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(UITheme.COLOR_TEXT_MAIN);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        JLabel val = new JLabel(valueText != null ? valueText : "N/A");
        val.setFont(UITheme.FONT_REGULAR);
        val.setForeground(UITheme.COLOR_TEXT_MUTED);
        panel.add(val, gbc);
    }
}
