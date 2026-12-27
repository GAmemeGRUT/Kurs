package busstation;

/**
 * Класс, описывающий учетную запись пользователя системы.
 */
public class User {
    public static final int ROLE_USER = 0;
    public static final int ROLE_ADMIN = 1;
    public static final int ACCESS_BLOCKED = 0;
    public static final int ACCESS_ALLOWED = 1;
    private static final String DELIMITER = ";";

    private String login;
    private String passwordHash;
    private String salt;
    private int role;
    private int access;

    public User(String login, String passwordHash, String salt, int role, int access) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.access = access;
    }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public int getRole() { return role; }
    public void setRole(int role) { this.role = role; }

    public int getAccess() { return access; }
    public void setAccess(int access) { this.access = access; }

    public String toFileLine() {
        return String.join(DELIMITER, login, passwordHash, salt,
                String.valueOf(role), String.valueOf(access));
    }
}
