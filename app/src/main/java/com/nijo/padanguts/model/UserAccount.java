package com.nijo.padanguts.model;

public class UserAccount {
    private final String fullName;
    private final String username;
    private final String password;
    private final String status;

    public UserAccount(String fullName, String username, String password, String status) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.status = status;
    }

    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getStatus() { return status; }
}
