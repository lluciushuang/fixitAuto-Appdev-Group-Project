package model;


public class User {
    public String userId, fullName, username, role, customerId;

    public User(String userId, String fullName, String username, String role, String customerId) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.role = role;
        this.customerId = customerId;
    }
}