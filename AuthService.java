package busstation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Scanner;

/**
 * Модуль авторизации, регистрации и криптографической защиты паролей.
 */
public class AuthService {
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH_BYTES = 16;

    public static String generateSalt() {
        byte[] saltBytes = new byte[SALT_LENGTH_BYTES];
        new SecureRandom().nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Алгоритм хэширования не поддерживается", e);
        }
    }

    public static User authenticateUser(Scanner scanner, List<User> users) {
        System.out.println("\n--- АВТОРИЗАЦИЯ В СИСТЕМЕ ---");
        String login = InputValidator.readValidString(scanner, "Введите логин: ");
        String password = InputValidator.readValidString(scanner, "Введите пароль: ");

        for (User user : users) {
            if (user.getLogin().equals(login)) {
                String calculatedHash = hashPassword(password, user.getSalt());
                if (user.getPasswordHash().equals(calculatedHash)) {
                    if (user.getAccess() == User.ACCESS_BLOCKED) {
                        System.out.println("Доступ запрещен: учетная запись не подтверждена или заблокирована.");
                        return null;
                    }
                    return user;
                }
            }
        }
        System.out.println("Ошибка: неверный логин или пароль!");
        return null;
    }

    public static void registerNewUser(Scanner scanner, List<User> users) {
        System.out.println("\n--- РЕГИСТРАЦИЯ ПОЛЬЗОВАТЕЛЯ ---");
        String login = InputValidator.readValidString(scanner, "Придумайте логин: ");
        if (!isLoginUnique(users, login)) {
            System.out.println("Ошибка: пользователь с таким логином уже существует!");
            return;
        }
        String password = InputValidator.readValidString(scanner, "Придумайте пароль: ");
        String salt = generateSalt();
        String hash = hashPassword(password, salt);

        users.add(new User(login, hash, salt, User.ROLE_USER, User.ACCESS_BLOCKED));
        FileService.saveUsersToFile(users);
        System.out.println("Заявка на регистрацию создана! Ожидайте подтверждения администратором.");
    }

    public static boolean isLoginUnique(List<User> users, String login) {
        for (User user : users) {
            if (user.getLogin().equalsIgnoreCase(login)) {
                return false;
            }
        }
        return true;
    }
}
