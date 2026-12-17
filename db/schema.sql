-- =======================================================
-- Smart Lost and Found Management System Database Schema
-- Database: lost_found_db
-- =======================================================

CREATE DATABASE IF NOT EXISTS lost_found_db;
USE lost_found_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Lost Items Table
CREATE TABLE IF NOT EXISTS lost_items (
    lost_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    lost_location VARCHAR(150) NOT NULL,
    lost_date DATE NOT NULL,
    contact_info VARCHAR(100) NOT NULL,
    reward VARCHAR(50) DEFAULT 'None',
    status VARCHAR(20) NOT NULL DEFAULT 'Lost',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lost_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Found Items Table
CREATE TABLE IF NOT EXISTS found_items (
    found_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    found_location VARCHAR(150) NOT NULL,
    found_date DATE NOT NULL,
    contact_info VARCHAR(100) NOT NULL,
    storage_location VARCHAR(150) DEFAULT 'Campus Security Office',
    status VARCHAR(20) NOT NULL DEFAULT 'Found',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_found_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- =======================================================
-- Initial Seed Data
-- =======================================================

-- Default Admin and Student Users
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('admin', 'admin123', 'System Administrator', 'admin@lostfound.edu', '+1-800-555-0199', 'ADMIN'),
('john_doe', 'user123', 'John Doe', 'john.doe@lostfound.edu', '+1-555-0101', 'USER'),
('alice_smith', 'user123', 'Alice Smith', 'alice.s@lostfound.edu', '+1-555-0102', 'USER'),
('robert_brown', 'user123', 'Robert Brown', 'robert.b@lostfound.edu', '+1-555-0103', 'USER')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- Sample Lost Items
INSERT INTO lost_items (user_id, item_name, category, description, lost_location, lost_date, contact_info, reward, status) VALUES
(2, 'Dell XPS 15 Laptop', 'Electronics', 'Silver Dell XPS 15 laptop with a blue Linux sticker on top', 'Central Library 2nd Floor', '2026-11-10', 'john.doe@lostfound.edu / 555-0101', '$50', 'Lost'),
(3, 'Leather Wallet', 'Bags & Wallets', 'Dark brown leather wallet containing university student ID and debit card', 'Student Dining Hall', '2026-11-12', 'alice.s@lostfound.edu / 555-0102', '$20', 'Lost'),
(4, 'Apple AirPods Pro', 'Electronics', 'White AirPods Pro 2nd Gen inside a matte black protective case', 'Science Block Room 304', '2026-11-13', 'robert.b@lostfound.edu / 555-0103', 'None', 'Lost'),
(2, 'Calculus 3 Textbook', 'Books', 'Stewart Calculus 8th Edition with highlighted chapters 5 to 8', 'Math Department Hallway', '2026-11-08', 'john.doe@lostfound.edu / 555-0101', 'None', 'Returned'),
(3, 'Car Key with Honda Keychain', 'Keys', 'Single Honda electronic key fob with red silicone keychain', 'Campus Parking Lot B', '2026-11-14', 'alice.s@lostfound.edu / 555-0102', '$10', 'Lost')
ON DUPLICATE KEY UPDATE item_name=VALUES(item_name);

-- Sample Found Items
INSERT INTO found_items (user_id, item_name, category, description, found_location, found_date, contact_info, storage_location, status) VALUES
(3, 'Dell Laptop (Silver)', 'Electronics', 'Found silver Dell laptop left on study desk near fiction section', 'Central Library 2nd Floor', '2026-11-10', 'library.helpdesk@lostfound.edu', 'Library Front Desk Locker #4', 'Found'),
(4, 'Brown Leather Bifold Wallet', 'Bags & Wallets', 'Brown wallet with student ID card found under table 12', 'Student Dining Hall', '2026-11-12', 'dining.staff@lostfound.edu', 'Campus Security Lost & Found Vault', 'Found'),
(2, 'AirPods in Black Case', 'Electronics', 'Apple wireless earbuds inside black case found on desk', 'Science Block Room 304', '2026-11-13', 'security@lostfound.edu', 'Security Office Room 101', 'Found'),
(3, 'Calculus 8th Ed Book', 'Books', 'Hardcover math textbook found on bench', 'Math Department Hallway', '2026-11-08', 'math.office@lostfound.edu', 'Department Main Office', 'Returned'),
(4, 'Blue HydroFlask Water Bottle', 'Other', '32oz cobalt blue insulated bottle with motivational stickers', 'Gymnasium Court 1', '2026-11-14', 'gym.desk@lostfound.edu', 'Gym Reception', 'Found')
ON DUPLICATE KEY UPDATE item_name=VALUES(item_name);

