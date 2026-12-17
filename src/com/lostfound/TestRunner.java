package com.lostfound;

import com.lostfound.controller.ItemController;
import com.lostfound.controller.ItemOperations;
import com.lostfound.controller.SmartMatchController;
import com.lostfound.controller.SmartMatcher;
import com.lostfound.controller.UserController;
import com.lostfound.controller.UserOperations;
import com.lostfound.database.DatabaseConnection;
import com.lostfound.database.DatabaseInitializer;
import com.lostfound.exception.EmptyFieldException;
import com.lostfound.exception.InvalidItemIdException;
import com.lostfound.exception.InvalidPhoneNumberException;
import com.lostfound.model.Admin;
import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import com.lostfound.model.MatchResult;
import com.lostfound.model.RegularUser;
import com.lostfound.model.User;
import com.lostfound.util.ValidationHelper;
import java.sql.Date;
import java.util.List;

/**
 * TestRunner performs end-to-end headless integration verification:
 * - Database connectivity & table schema
 * - User authentication & polymorphic user roles
 * - Custom Exception Handling (Empty fields, invalid IDs, invalid phone numbers)
 * - Lost & Found item CRUD operations
 * - Overloaded search logic
 * - Smart algorithmic matching calculations
 * - Status transitions & deletions
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("  STARTING INTEGRATION TEST SUITE");
        System.out.println("====================================================");

        // 1. Database Connection & Initializer
        System.out.print("[TEST 1] Testing Database Connection... ");
        boolean connected = DatabaseConnection.testConnection();
        assert connected : "Database connection failed!";
        System.out.println("PASSED! Connected to: " + DatabaseConnection.getDbName());

        System.out.print("[TEST 2] Running Database Initializer... ");
        DatabaseInitializer.initialize();
        System.out.println("PASSED!");

        UserOperations userOps = new UserController();
        ItemOperations itemOps = new ItemController();
        SmartMatcher matcher = new SmartMatchController(itemOps);

        // 2. Authentication & Polymorphism Verification
        System.out.print("[TEST 3] Testing Authentication & Polymorphic Roles... ");
        User adminUser = userOps.authenticate("admin", "admin123");
        assert adminUser != null : "Admin auth failed";
        assert adminUser instanceof Admin : "User should be instance of Admin";
        assert adminUser.hasAdminPrivileges() : "Admin must have admin privileges";
        System.out.print("(Admin OK) ");

        User regularUser = userOps.authenticate("john_doe", "user123");
        assert regularUser != null : "Regular user auth failed";
        assert regularUser instanceof RegularUser : "User should be instance of RegularUser";
        assert !regularUser.hasAdminPrivileges() : "Regular user must not have admin privileges";
        System.out.println("(Regular User OK) - PASSED!");

        // 3. Exception Handling Verifications
        System.out.print("[TEST 4] Testing Exception Handling (Empty Field, Phone, Item ID)... ");

        // 4a. EmptyFieldException
        boolean emptyFieldCaught = false;
        try {
            ValidationHelper.validateNotEmpty("", "Item Name");
        } catch (EmptyFieldException e) {
            emptyFieldCaught = true;
        } finally {
            assert emptyFieldCaught : "Failed to catch EmptyFieldException for empty string";
        }

        // 4b. InvalidPhoneNumberException
        boolean invalidPhoneCaught = false;
        try {
            ValidationHelper.validatePhoneNumber("12345"); // Less than 10 digits
        } catch (InvalidPhoneNumberException e) {
            invalidPhoneCaught = true;
        } catch (EmptyFieldException ignored) {
        } finally {
            assert invalidPhoneCaught : "Failed to catch InvalidPhoneNumberException for short phone number";
        }

        // 4c. InvalidItemIdException
        boolean invalidIdCaught = false;
        try {
            ValidationHelper.validateItemId("not_a_number");
        } catch (InvalidItemIdException e) {
            invalidIdCaught = true;
        } catch (EmptyFieldException ignored) {
        } finally {
            assert invalidIdCaught : "Failed to catch InvalidItemIdException for non-numeric input";
        }
        System.out.println("PASSED! All custom exceptions thrown & caught properly.");

        // 4. User Registration Test
        System.out.print("[TEST 5] Testing User Registration & Encapsulation... ");
        String testUser = "test_student_" + System.currentTimeMillis();
        User newStudent = new RegularUser(0, testUser, "pass123", "Test Student", testUser + "@uni.edu", "555-999-1234");
        boolean registered = userOps.registerUser(newStudent);
        assert registered : "Registration failed";
        assert newStudent.getUserId() > 0 : "Generated key not assigned";
        System.out.println("PASSED! Registered User ID: " + newStudent.getUserId());

        // 5. Lost Item Reporting & Retrieval
        System.out.print("[TEST 6] Testing Lost Item Reporting (CREATE & READ)... ");
        LostItem lost = new LostItem(
                newStudent.getUserId(),
                "Sony WH-1000XM5 Headphones",
                "Electronics",
                "Black wireless noise cancelling headphones in grey case",
                "Library Quiet Study Zone",
                new Date(System.currentTimeMillis()),
                "555-999-1234",
                "$30"
        );
        boolean lostReported = itemOps.reportLostItem(lost);
        assert lostReported : "Failed to report lost item";
        assert lost.getItemId() > 0 : "Lost item ID was not generated";
        System.out.println("PASSED! Created Lost Item #" + lost.getItemId());

        // 6. Found Item Reporting & Retrieval
        System.out.print("[TEST 7] Testing Found Item Reporting (CREATE & READ)... ");
        FoundItem found = new FoundItem(
                adminUser.getUserId(),
                "Sony Noise Cancelling Headphones",
                "Electronics",
                "Black over-ear headphones found on study desk",
                "Library Quiet Study Zone",
                new Date(System.currentTimeMillis()),
                "security@uni.edu",
                "Security Office Locker #7"
        );
        boolean foundReported = itemOps.reportFoundItem(found);
        assert foundReported : "Failed to report found item";
        assert found.getItemId() > 0 : "Found item ID was not generated";
        System.out.println("PASSED! Created Found Item #" + found.getItemId());

        // 7. Overloaded Search Methods
        System.out.print("[TEST 8] Testing Overloaded Search Operations... ");
        List<LostItem> search1 = itemOps.searchLostItems("Sony");
        assert !search1.isEmpty() : "Keyword search returned no results";
        List<LostItem> search2 = itemOps.searchLostItems("Sony", "Electronics", "Library");
        assert !search2.isEmpty() : "Multi-parameter search returned no results";
        System.out.println("PASSED! Found " + search1.size() + " matches.");

        // 8. Smart Matching Engine
        System.out.print("[TEST 9] Testing Smart Matching Engine... ");
        int score = matcher.calculateMatchScore(lost, found);
        String reason = matcher.generateMatchReason(lost, found, score);
        System.out.println("Calculated Match Score: " + score + "% (" + reason + ")");
        assert score >= 70 : "Expected high similarity score between matching Sony headphones, got: " + score;

        List<MatchResult> allMatches = matcher.findMatches(40);
        assert !allMatches.isEmpty() : "Expected smart matches in system";
        System.out.println("  ✓ Total smart matches found in database: " + allMatches.size());
        System.out.println("  ✓ Top match: " + allMatches.get(0));

        // 9. Status Update & Lifecycle
        System.out.print("[TEST 10] Testing Status Update Lifecycle (UPDATE)... ");
        boolean statusUpdated1 = itemOps.updateLostItemStatus(lost.getItemId(), "Matched");
        boolean statusUpdated2 = itemOps.updateFoundItemStatus(found.getItemId(), "Matched");
        assert statusUpdated1 && statusUpdated2 : "Failed to update item statuses";
        LostItem reloadedLost = itemOps.getLostItemById(lost.getItemId());
        assert "Matched".equals(reloadedLost.getStatus()) : "Status did not persist";
        System.out.println("PASSED! Status transitioned to 'Matched'.");

        // 10. Cleanup & Delete Test
        System.out.print("[TEST 11] Testing Record Cleanup (DELETE)... ");
        boolean delLost = itemOps.deleteLostItem(lost.getItemId());
        boolean delFound = itemOps.deleteFoundItem(found.getItemId());
        boolean delUser = userOps.deleteUser(newStudent.getUserId());
        assert delLost && delFound && delUser : "Failed to delete test records";
        System.out.println("PASSED! All test records cleaned up.");

        System.out.println("====================================================");
        System.out.println("  ALL 11 INTEGRATION TESTS COMPLETED SUCCESSFULLY!");
        System.out.println("====================================================");
    }
}
