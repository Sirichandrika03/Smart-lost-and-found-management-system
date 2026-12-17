package com.lostfound.controller;

import com.lostfound.database.DatabaseConnection;
import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * ItemController manages CRUD, search, and status lifecycles for Lost & Found items.
 * 
 * Demonstrates:
 * 1. Abstraction - Implements the ItemOperations interface.
 * 2. Polymorphism - Overloaded search methods (Compile-Time Polymorphism).
 * 3. Encapsulation - Connects to MySQL, extracts rows, and instantiates encapsulated model objects.
 */
public class ItemController implements ItemOperations {

    // ==========================================
    // 1. REPORT (CREATE)
    // ==========================================

    @Override
    public boolean reportLostItem(LostItem item) {
        if (item == null) return false;

        String sql = "INSERT INTO lost_items (user_id, item_name, category, description, lost_location, lost_date, contact_info, reward, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, item.getItemDate());
            ps.setString(7, item.getContactInfo());
            ps.setString(8, item.getReward());
            ps.setString(9, item.getStatus() != null ? item.getStatus() : "Lost");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    item.setItemId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Report Lost Item Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(generatedKeys, ps, conn);
        }
        return false;
    }

    @Override
    public boolean reportFoundItem(FoundItem item) {
        if (item == null) return false;

        String sql = "INSERT INTO found_items (user_id, item_name, category, description, found_location, found_date, contact_info, storage_location, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getCategory());
            ps.setString(4, item.getDescription());
            ps.setString(5, item.getLocation());
            ps.setDate(6, item.getItemDate());
            ps.setString(7, item.getContactInfo());
            ps.setString(8, item.getStorageLocation());
            ps.setString(9, item.getStatus() != null ? item.getStatus() : "Found");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    item.setItemId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Report Found Item Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(generatedKeys, ps, conn);
        }
        return false;
    }

    // ==========================================
    // 2. READ (RETRIEVAL)
    // ==========================================

    @Override
    public List<LostItem> getAllLostItems() {
        List<LostItem> list = new ArrayList<>();
        String sql = "SELECT l.*, u.full_name FROM lost_items l "
                   + "JOIN users u ON l.user_id = u.user_id "
                   + "ORDER BY l.lost_id DESC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapResultSetToLostItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get All Lost Items Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, stmt, conn);
        }
        return list;
    }

    @Override
    public List<FoundItem> getAllFoundItems() {
        List<FoundItem> list = new ArrayList<>();
        String sql = "SELECT f.*, u.full_name FROM found_items f "
                   + "JOIN users u ON f.user_id = u.user_id "
                   + "ORDER BY f.found_id DESC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(mapResultSetToFoundItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get All Found Items Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, stmt, conn);
        }
        return list;
    }

    @Override
    public List<LostItem> getLostItemsByUser(int userId) {
        List<LostItem> list = new ArrayList<>();
        String sql = "SELECT l.*, u.full_name FROM lost_items l "
                   + "JOIN users u ON l.user_id = u.user_id "
                   + "WHERE l.user_id = ? ORDER BY l.lost_id DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToLostItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get Lost Items By User Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<FoundItem> getFoundItemsByUser(int userId) {
        List<FoundItem> list = new ArrayList<>();
        String sql = "SELECT f.*, u.full_name FROM found_items f "
                   + "JOIN users u ON f.user_id = u.user_id "
                   + "WHERE f.user_id = ? ORDER BY f.found_id DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToFoundItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get Found Items By User Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public LostItem getLostItemById(int id) {
        String sql = "SELECT l.*, u.full_name FROM lost_items l "
                   + "JOIN users u ON l.user_id = u.user_id "
                   + "WHERE l.lost_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToLostItem(rs);
            }
        } catch (SQLException e) {
            System.err.println("Get Lost Item By ID Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return null;
    }

    @Override
    public FoundItem getFoundItemById(int id) {
        String sql = "SELECT f.*, u.full_name FROM found_items f "
                   + "JOIN users u ON f.user_id = u.user_id "
                   + "WHERE f.found_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToFoundItem(rs);
            }
        } catch (SQLException e) {
            System.err.println("Get Found Item By ID Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return null;
    }

    // ==========================================
    // 3. UPDATE
    // ==========================================

    @Override
    public boolean updateLostItemStatus(int lostId, String status) {
        String sql = "UPDATE lost_items SET status = ? WHERE lost_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, lostId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update Lost Item Status Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(ps, conn);
        }
        return false;
    }

    @Override
    public boolean updateFoundItemStatus(int foundId, String status) {
        String sql = "UPDATE found_items SET status = ? WHERE found_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, foundId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update Found Item Status Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(ps, conn);
        }
        return false;
    }

    // ==========================================
    // 4. DELETE
    // ==========================================

    @Override
    public boolean deleteLostItem(int lostId) {
        String sql = "DELETE FROM lost_items WHERE lost_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, lostId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete Lost Item Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(ps, conn);
        }
        return false;
    }

    @Override
    public boolean deleteFoundItem(int foundId) {
        String sql = "DELETE FROM found_items WHERE found_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, foundId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete Found Item Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(ps, conn);
        }
        return false;
    }

    // ==========================================
    // 5. SEARCH (POLYMORPHISM: OVERLOADED METHODS)
    // ==========================================

    @Override
    public List<LostItem> searchLostItems(String keyword) {
        return searchLostItems(keyword, "All Categories", "");
    }

    @Override
    public List<LostItem> searchLostItems(String keyword, String category, String location) {
        List<LostItem> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT l.*, u.full_name FROM lost_items l "
                + "JOIN users u ON l.user_id = u.user_id WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (l.item_name LIKE ? OR l.description LIKE ?) ");
            String term = "%" + keyword.trim() + "%";
            params.add(term);
            params.add(term);
        }
        if (category != null && !category.trim().isEmpty() && !"All Categories".equalsIgnoreCase(category.trim())) {
            sql.append("AND l.category = ? ");
            params.add(category.trim());
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND l.lost_location LIKE ? ");
            params.add("%" + location.trim() + "%");
        }
        sql.append("ORDER BY l.lost_id DESC");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToLostItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Search Lost Items Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<FoundItem> searchFoundItems(String keyword) {
        return searchFoundItems(keyword, "All Categories", "");
    }

    @Override
    public List<FoundItem> searchFoundItems(String keyword, String category, String location) {
        List<FoundItem> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT f.*, u.full_name FROM found_items f "
                + "JOIN users u ON f.user_id = u.user_id WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (f.item_name LIKE ? OR f.description LIKE ?) ");
            String term = "%" + keyword.trim() + "%";
            params.add(term);
            params.add(term);
        }
        if (category != null && !category.trim().isEmpty() && !"All Categories".equalsIgnoreCase(category.trim())) {
            sql.append("AND f.category = ? ");
            params.add(category.trim());
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append("AND f.found_location LIKE ? ");
            params.add("%" + location.trim() + "%");
        }
        sql.append("ORDER BY f.found_id DESC");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToFoundItem(rs));
            }
        } catch (SQLException e) {
            System.err.println("Search Found Items Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, ps, conn);
        }
        return list;
    }

    // ==========================================
    // 6. METRICS
    // ==========================================

    @Override
    public int getTotalLostCount() {
        return executeCountQuery("SELECT COUNT(*) FROM lost_items");
    }

    @Override
    public int getTotalFoundCount() {
        return executeCountQuery("SELECT COUNT(*) FROM found_items");
    }

    @Override
    public int getMatchedCount() {
        int lost = executeCountQuery("SELECT COUNT(*) FROM lost_items WHERE status = 'Matched'");
        int found = executeCountQuery("SELECT COUNT(*) FROM found_items WHERE status = 'Matched'");
        return lost + found;
    }

    @Override
    public int getReturnedCount() {
        int lost = executeCountQuery("SELECT COUNT(*) FROM lost_items WHERE status = 'Returned'");
        int found = executeCountQuery("SELECT COUNT(*) FROM found_items WHERE status = 'Returned'");
        return lost + found;
    }

    private int executeCountQuery(String sql) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Count Query Error: " + e.getMessage());
        } finally {
            DatabaseConnection.close(rs, stmt, conn);
        }
        return 0;
    }

    // ==========================================
    // Mapping Helpers
    // ==========================================

    private LostItem mapResultSetToLostItem(ResultSet rs) throws SQLException {
        LostItem item = new LostItem(
                rs.getInt("lost_id"),
                rs.getInt("user_id"),
                rs.getString("item_name"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getString("lost_location"),
                rs.getDate("lost_date"),
                rs.getString("contact_info"),
                rs.getString("reward"),
                rs.getString("status")
        );
        try {
            item.setUserFullName(rs.getString("full_name"));
        } catch (SQLException ignored) {
        }
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }

    private FoundItem mapResultSetToFoundItem(ResultSet rs) throws SQLException {
        FoundItem item = new FoundItem(
                rs.getInt("found_id"),
                rs.getInt("user_id"),
                rs.getString("item_name"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getString("found_location"),
                rs.getDate("found_date"),
                rs.getString("contact_info"),
                rs.getString("storage_location"),
                rs.getString("status")
        );
        try {
            item.setUserFullName(rs.getString("full_name"));
        } catch (SQLException ignored) {
        }
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }
}

