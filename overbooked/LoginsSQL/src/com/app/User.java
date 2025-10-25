package com.app;

public class User {
    private int id;
    private String username;
    private String password; // stored as hash

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setPassword(String password) { this.password = password; }
}
