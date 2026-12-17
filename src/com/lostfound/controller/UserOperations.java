package com.lostfound.controller;

import com.lostfound.model.User;
import java.util.List;

/**
 * UserOperations Interface.
 * 
 * Demonstrates Abstraction: Declares abstract behavioral contracts for user management,
 * authentication, and role checking without exposing underlying database mechanics.
 */
public interface UserOperations {
    /**
     * Authenticates a user given username and password.
     * Returns an Admin or RegularUser instance polymorphically.
     */
    User authenticate(String username, String password);

    /**
     * Registers a new user into the database.
     */
    boolean registerUser(User user);

    /**
     * Checks if a given username is already taken.
     */
    boolean isUsernameTaken(String username);

    /**
     * Retrieves a user by ID.
     */
    User getUserById(int userId);

    /**
     * Retrieves all registered users in the system.
     */
    List<User> getAllUsers();

    /**
     * Deletes a user by ID.
     */
    boolean deleteUser(int userId);

    /**
     * Returns total number of registered users.
     */
    int getUserCount();
}

