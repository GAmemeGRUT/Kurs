package busstation;

import java.io.*;
import java.time.LocalTime;
import java.util.List;

/**
 * Модуль чтения и записи данных в текстовые файлы.
 */
public class FileService {
    private static final String FILE_OF_ACCOUNTS = "accounts.txt";
    private static final String FILE_OF_TRIPS = "bus_schedule.txt";
    private static final String DELIMITER = ";";
    private static final String DEFAULT_ADMIN_LOGIN = "admin";
    private static final String DEFAULT_ADMIN_PASS = "admin";

    public static void loadUsersFromFile(List<User> users) {
        File file = new File(FILE_OF_ACCOUNTS);
        if (!file.exists()) {
            createDefaultAdmin(users);
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseUserLine(line, users);
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла учетных записей: " + e.getMessage());
        }
        if (users.isEmpty()) {
            createDefaultAdmin(users);
        }
    }

    private static void parseUserLine(String line, List<User> users) {
        if (line.trim().isEmpty()) return;
        String[] parts = line.split(DELIMITER);
        if (parts.length == 5) {
            users.add(new User(parts[0], parts[1], parts[2],
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
        }
    }

    private static void createDefaultAdmin(List<User> users) {
        String salt = AuthService.generateSalt();
        String hash = AuthService.hashPassword(DEFAULT_ADMIN_PASS, salt);
        users.add(new User(DEFAULT_ADMIN_LOGIN, hash, salt, User.ROLE_ADMIN, User.ACCESS_ALLOWED));
        saveUsersToFile(users);
        System.out.println("Файл учетных записей создан. Администратор по умолчанию: admin / admin");
    }

    public static void saveUsersToFile(List<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_OF_ACCOUNTS))) {
            for (User user : users) {
                writer.write(user.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения учетных записей: " + e.getMessage());
        }
    }

    public static void loadTripsFromFile(List<BusTrip> trips) {
        File file = new File(FILE_OF_TRIPS);
        if (!file.exists()) {
            saveTripsToFile(trips);
            System.out.println("Файл расписания не найден и был создан пустым.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseTripLine(line, trips);
            }
        } catch (Exception e) {
            System.out.println("Ошибка чтения файла расписания: " + e.getMessage());
        }
    }

    private static void parseTripLine(String line, List<BusTrip> trips) {
        if (line.trim().isEmpty()) return;
        String[] parts = line.split(DELIMITER);
        if (parts.length == 5) {
            LocalTime dep = LocalTime.parse(parts[3], BusTrip.TIME_FORMATTER);
            LocalTime arr = LocalTime.parse(parts[4], BusTrip.TIME_FORMATTER);
            trips.add(new BusTrip(parts[0], parts[1], parts[2], dep, arr));
        }
    }

    public static void saveTripsToFile(List<BusTrip> trips) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_OF_TRIPS))) {
            for (BusTrip trip : trips) {
                writer.write(trip.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения расписания: " + e.getMessage());
        }
    }
}
