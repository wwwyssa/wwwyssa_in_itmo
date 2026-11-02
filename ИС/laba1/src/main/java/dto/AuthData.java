package dto;

public class AuthData {
    public final String token;
    public final long userId;
    public final String username;
    public final long expiresAt;

    public AuthData(String token, long userId, String username, long expiresAt) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.expiresAt = expiresAt;
    }
}
