package busstation;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Главный класс программы «Справочная автовокзала: расписание движения автобусов».
 */
public class Main {
    private static final String APP_TITLE = "=== СПРАВОЧНАЯ АВТОВОКЗАЛА: РАСПИСАНИЕ ДВИЖЕНИЯ АВТОБУСОВ ===";
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<User> users = new ArrayList<>();
        List<BusTrip> trips = new ArrayList<>();

        FileService.loadUsersFromFile(users);
        FileService.loadTripsFromFile(trips);

        System.out.println(APP_TITLE);
        runStartMenu(scanner, users, trips);
        scanner.close();
    }

    private static void runStartMenu(Scanner scanner, List<User> users, List<BusTrip> trips) {
        while (true) {
            System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
            System.out.println("1. Авторизация (вход в систему)");
            System.out.println("2. Регистрация нового пользователя");
            System.out.println("0. Выход из программы");

            int choice = InputValidator.readIntInRange(scanner, "Выберите действие: ", 0, 2);
            if (choice == 0) {
                System.out.println("Работа программы завершена.");
                break;
            }
            if (choice == 2) {
                AuthService.registerNewUser(scanner, users);
                continue;
            }
            User currentUser = AuthService.authenticateUser(scanner, users);
            if (currentUser != null) {
                routeUserByRole(scanner, users, trips, currentUser);
            }
        }
    }

    private static void routeUserByRole(Scanner scanner, List<User> users, List<BusTrip> trips, User currentUser) {
        if (currentUser.getRole() == User.ROLE_ADMIN) {
            runAdminMenu(scanner, users, trips, currentUser);
        } else {
            TripService.runProcessTripsMenu(scanner, trips);
        }
    }

    private static void runAdminMenu(Scanner scanner, List<User> users, List<BusTrip> trips, User currentAdmin) {
        while (true) {
            System.out.println("\n--- МОДУЛЬ АДМИНИСТРАТОРА (" + currentAdmin.getLogin() + ") ---");
            System.out.println("1. Управление учетными записями пользователей");
            System.out.println("2. Редактирование расписания рейсов");
            System.out.println("3. Просмотр и обработка данных расписания");
            System.out.println("0. Выйти из учетной записи");

            int choice = InputValidator.readIntInRange(scanner, "Выберите пункт: ", 0, 3);
            switch (choice) {
                case 1 -> AdminService.runAccountsMenu(scanner, users, currentAdmin);
                case 2 -> TripService.runEditTripsMenu(scanner, trips);
                case 3 -> TripService.runProcessTripsMenu(scanner, trips);
                case 0 -> { return; }
            }
        }
    }
}
