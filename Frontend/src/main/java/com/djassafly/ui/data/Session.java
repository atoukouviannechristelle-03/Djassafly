package com.djassafly.ui.data;

public final class Session {
    private static final Session INSTANCE = new Session();
    private Role role;
    private String displayName;
    private int userId;
    private int clientId;

    private Session() {
    }

    public static Session get() {
        return INSTANCE;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getUserId() { return userId; }

    public void setUserId(int userId) { this.userId = userId; }

    public int getClientId() { return clientId; }

    public void setClientId(int clientId) { this.clientId = clientId; }

    public void clear() {
        role = null;
        displayName = null;
        userId = 0;
        clientId = 0;
    }
}
