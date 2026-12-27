package busstation;

import java.util.List;
import java.util.Scanner;

/**
 * Модуль администратора для управления учетными записями пользователей.
 */
public class AdminService {
    private static final String TABLE_LINE = "-----------------------------------------------------------------";
    private static final String TABLE_HEADER = "| %-3s | %-18s | %-12s | %-18s |%n";

    public static void runAccountsMenu(Scanner scanner, List<User> users, User currentAdmin) {
        while (true) {
            System.out.println("\n--- УПРАВЛЕНИЕ УЧЕТНЫМИ ЗАПИСЯМИ ---");
            System.out.println("1. Просмотр всех учетных записей");
            System.out.println("2. Добавить учетную запись");
            System.out.println("3. Редактировать учетную запись");
            System.out.println("4. Подтвердить / заблокировать учетную запись");
            System.out.println("5. Удалить учетную запись");
            System.out.println("0. Назад");

            int choice = InputValidator.readIntInRange(scanner, "Выберите пункт: ", 0, 5);
            if (choice == 0) return;
            handleAccountChoice(scanner, users, currentAdmin, choice);
        }
    }

    private static void handleAccountChoice(Scanner scanner, List<User> users, User admin, int choice) {
        switch (choice) {
            case 1 -> showAllAccounts(users);
            case 2 -> addAccount(scanner, users);
            case 3 -> editAccount(scanner, users);
            case 4 -> toggleAccountAccess(scanner, users, admin);
            case 5 -> deleteAccount(scanner, users, admin);
        }
    }

    public static void showAllAccounts(List<User> users) {
        System.out.println("\n" + TABLE_LINE);
        System.out.printf(TABLE_HEADER, "№", "Логин", "Роль", "Статус доступа");
        System.out.println(TABLE_LINE);
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            String role = (u.getRole() == User.ROLE_ADMIN) ? "Админ" : "Пользователь";
            String status = (u.getAccess() == User.ACCESS_ALLOWED) ? "Активен" : "Ожидает/Блок";
            System.out.printf(TABLE_HEADER, i + 1, u.getLogin(), role, status);
        }
        System.out.println(TABLE_LINE);
    }

    private static void addAccount(Scanner scanner, List<User> users) {
        String login = InputValidator.readValidString(scanner, "Введите логин: ");
        if (!AuthService.isLoginUnique(users, login)) {
            System.out.println("Ошибка: логин уже занят!");
            return;
        }
        String pass = InputValidator.readValidString(scanner, "Введите пароль: ");
        int role = InputValidator.readIntInRange(scanner, "Роль (1 - админ, 0 - пользователь): ", 0, 1);
        String salt = AuthService.generateSalt();
        users.add(new User(login, AuthService.hashPassword(pass, salt), salt, role, User.ACCESS_ALLOWED));
        FileService.saveUsersToFile(users);
        System.out.println("Учетная запись успешно добавлена.");
    }

    private static void editAccount(Scanner scanner, List<User> users) {
        showAllAccounts(users);
        int index = InputValidator.readIntInRange(scanner, "Номер записи для редактирования (0 - отмена): ", 0, users.size());
        if (index == 0) return;

        User target = users.get(index - 1);
        String newLogin = InputValidator.readValidString(scanner, "Новый логин (" + target.getLogin() + "): ");
        if (!target.getLogin().equalsIgnoreCase(newLogin) && !AuthService.isLoginUnique(users, newLogin)) {
            System.out.println("Ошибка: такой логин уже существует!");
            return;
        }
        String newPass = InputValidator.readValidString(scanner, "Новый пароль: ");
        int newRole = InputValidator.readIntInRange(scanner, "Новая роль (1 - админ, 0 - пользователь): ", 0, 1);

        String newSalt = AuthService.generateSalt();
        target.setLogin(newLogin);
        target.setSalt(newSalt);
        target.setPasswordHash(AuthService.hashPassword(newPass, newSalt));
        target.setRole(newRole);

        FileService.saveUsersToFile(users);
        System.out.println("Учетная запись успешно обновлена.");
    }

    private static void toggleAccountAccess(Scanner scanner, List<User> users, User currentAdmin) {
        showAllAccounts(users);
        int index = InputValidator.readIntInRange(scanner, "Номер записи для изменения доступа (0 - отмена): ", 0, users.size());
        if (index == 0) return;

        User target = users.get(index - 1);
        if (target.getLogin().equals(currentAdmin.getLogin())) {
            System.out.println("Ошибка: нельзя заблокировать собственную учетную запись!");
            return;
        }
        int access = InputValidator.readIntInRange(scanner, "Статус (1 - подтвердить, 0 - заблокировать): ", 0, 1);
        target.setAccess(access);
        FileService.saveUsersToFile(users);
        System.out.println("Статус доступа успешно изменен.");
    }

    private static void deleteAccount(Scanner scanner, List<User> users, User currentAdmin) {
        showAllAccounts(users);
        int index = InputValidator.readIntInRange(scanner, "Номер записи для удаления (0 - отмена): ", 0, users.size());
        if (index == 0) return;

        User target = users.get(index - 1);
        if (target.getLogin().equals(currentAdmin.getLogin())) {
            System.out.println("Ошибка: запрещено удалять собственную учетную запись!");
            return;
        }
        if (InputValidator.isActionConfirmed(scanner, "Вы действительно хотите удалить учетную запись " + target.getLogin() + "?")) {
            users.remove(index - 1);
            FileService.saveUsersToFile(users);
            System.out.println("Учетная запись успешно удалена.");
        } else {
            System.out.println("Удаление отменено.");
        }
    }
}
