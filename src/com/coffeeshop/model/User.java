package com.coffeeshop.model;

public class User {
    private int id;
    private String username;
    private String fullName;
    private String email;
    private Role role;

    public User(int id, String username, String fullName, String email, Role role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }

    public boolean isAdmin() {
        return role != null && "ADMIN".equalsIgnoreCase(role.getName());
    }
}
