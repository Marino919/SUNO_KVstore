package suno_kvstore;

public class User {
    private final String username;
    private boolean isLoggedIn;

    public String getUsername() {
        return username;
    }
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    public void logIn() {
        isLoggedIn = true;
    }
    public User() {
        this.username = "unknown";
        this.isLoggedIn = false;
    }
}
