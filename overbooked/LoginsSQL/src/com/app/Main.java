package com.app;

public class Main {
    public static void main(String[] args) throws Exception {
        // Initialize database
        DBUtil.initializeDatabase();

        UserDAO userDAO = new UserDAO();

        // Register user
        boolean reg = userDAO.registerUser("alice", "password123");
        if (reg) System.out.println("User registered successfully.");
        else System.out.println("Registration failed (user may already exist).");

        // Login user
        boolean loggedIn = userDAO.loginUser("alice", "password123");
        if (loggedIn) System.out.println("Login successful!");
        else System.out.println("Invalid username or password.");
    }
}
