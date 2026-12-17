package com.lostfound.controller;

import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import java.util.List;

/**
 * ItemOperations Interface.
 * 
 * Demonstrates:
 * 1. Abstraction - Interface for all CRUD operations, search queries, and analytics.
 * 2. Polymorphism - Overloaded search methods demonstrating Compile-Time Polymorphism.
 */
public interface ItemOperations {
    // CRUD: Create
    boolean reportLostItem(LostItem item);
    boolean reportFoundItem(FoundItem item);

    // CRUD: Read
    List<LostItem> getAllLostItems();
    List<FoundItem> getAllFoundItems();
    List<LostItem> getLostItemsByUser(int userId);
    List<FoundItem> getFoundItemsByUser(int userId);
    LostItem getLostItemById(int id);
    FoundItem getFoundItemById(int id);

    // CRUD: Update
    boolean updateLostItemStatus(int lostId, String status);
    boolean updateFoundItemStatus(int foundId, String status);

    // CRUD: Delete
    boolean deleteLostItem(int lostId);
    boolean deleteFoundItem(int foundId);

    // Polymorphism: Method Overloading for Searching
    List<LostItem> searchLostItems(String keyword);
    List<LostItem> searchLostItems(String keyword, String category, String location);

    List<FoundItem> searchFoundItems(String keyword);
    List<FoundItem> searchFoundItems(String keyword, String category, String location);

    // System Metrics & Counts
    int getTotalLostCount();
    int getTotalFoundCount();
    int getMatchedCount();
    int getReturnedCount();
}

