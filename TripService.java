package busstation;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Модуль редактирования, поиска, сортировки и выполнения индивидуального задания.
 */
public class TripService {
    private static final int MINUTES_IN_DAY = 1440;
    private static final int MIN_ADVANCE_MINUTES = 720; // 12 часов
    private static final String TABLE_LINE = "----------------------------------------------------------------------------------";
    private static final String TABLE_HEADER = "| %-3s | %-11s | %-16s | %-20s | %-8s | %-8s |%n";
    private static final String MSG_EMPTY_LIST = "Список автобусных рейсов пуст.";

    public static void runEditTripsMenu(Scanner scanner, List<BusTrip> trips) {
        while (true) {
            System.out.println("\n--- РЕДАКТИРОВАНИЕ РАСПИСАНИЯ ---");
            System.out.println("1. Просмотр всех рейсов");
            System.out.println("2. Добавить новый рейс");
            System.out.println("3. Редактировать рейс");
            System.out.println("4. Удалить рейс");
            System.out.println("0. Назад");

            int choice = InputValidator.readIntInRange(scanner, "Выберите пункт: ", 0, 4);
            switch (choice) {
                case 1 -> showTripsTable(trips);
                case 2 -> addBusTrip(scanner, trips);
                case 3 -> editBusTrip(scanner, trips);
                case 4 -> deleteBusTrip(scanner, trips);
                case 0 -> { return; }
            }
        }
    }

    public static void runProcessTripsMenu(Scanner scanner, List<BusTrip> trips) {
        while (true) {
            System.out.println("\n--- ПРОСМОТР И ОБРАБОТКА РАСПИСАНИЯ ---");
            System.out.println("1. Просмотр всех рейсов");
            System.out.println("2. Индивидуальное задание (прибытие не позднее чем за 12 ч)");
            System.out.println("3. Поиск рейсов по параметрам");
            System.out.println("4. Сортировка рейсов");
            System.out.println("0. Назад");

            int choice = InputValidator.readIntInRange(scanner, "Выберите пункт: ", 0, 4);
            switch (choice) {
                case 1 -> showTripsTable(trips);
                case 2 -> executeIndividualTask(scanner, trips);
                case 3 -> searchBusTrips(scanner, trips);
                case 4 -> sortBusTrips(scanner, trips);
                case 0 -> { return; }
            }
        }
    }

    public static void showTripsTable(List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        System.out.println("\n" + TABLE_LINE);
        System.out.printf(TABLE_HEADER, "№", "Номер рейса", "Тип автобуса", "Пункт назначения", "Отправл.", "Прибыт.");
        System.out.println(TABLE_LINE);
        for (int i = 0; i < trips.size(); i++) {
            BusTrip t = trips.get(i);
            System.out.printf(TABLE_HEADER, i + 1, t.getTripNumber(), t.getBusType(), t.getDestination(),
                    t.getDepartureTime().format(BusTrip.TIME_FORMATTER),
                    t.getArrivalTime().format(BusTrip.TIME_FORMATTER));
        }
        System.out.println(TABLE_LINE);
    }

    private static void addBusTrip(Scanner scanner, List<BusTrip> trips) {
        System.out.println("\n--- ДОБАВЛЕНИЕ РЕЙСА ---");
        String number = InputValidator.readValidString(scanner, "Номер рейса: ");
        String type = InputValidator.readValidString(scanner, "Тип автобуса: ");
        String dest = InputValidator.readValidString(scanner, "Пункт назначения: ");
        LocalTime dep = InputValidator.readValidTime(scanner, "Время отправления (ЧЧ:ММ): ");
        LocalTime arr = readValidArrivalTime(scanner, dep);

        trips.add(new BusTrip(number, type, dest, dep, arr));
        FileService.saveTripsToFile(trips);
        System.out.println("Рейс успешно добавлен в расписание.");
    }

    private static void editBusTrip(Scanner scanner, List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        showTripsTable(trips);
        int index = InputValidator.readIntInRange(scanner, "Номер рейса для редактирования (0 - отмена): ", 0, trips.size());
        if (index == 0) return;

        BusTrip trip = trips.get(index - 1);
        trip.setTripNumber(InputValidator.readValidString(scanner, "Новый номер рейса (" + trip.getTripNumber() + "): "));
        trip.setBusType(InputValidator.readValidString(scanner, "Новый тип автобуса (" + trip.getBusType() + "): "));
        trip.setDestination(InputValidator.readValidString(scanner, "Новый пункт назначения (" + trip.getDestination() + "): "));
        LocalTime dep = InputValidator.readValidTime(scanner, "Новое время отправления (ЧЧ:ММ): ");
        trip.setDepartureTime(dep);
        trip.setArrivalTime(readValidArrivalTime(scanner, dep));

        FileService.saveTripsToFile(trips);
        System.out.println("Данные рейса успешно обновлены.");
    }

    private static LocalTime readValidArrivalTime(Scanner scanner, LocalTime departure) {
        while (true) {
            LocalTime arrival = InputValidator.readValidTime(scanner, "Время прибытия (ЧЧ:ММ): ");
            if (!arrival.equals(departure)) {
                return arrival;
            }
            System.out.println("Ошибка: время прибытия не может совпадать со временем отправления!");
        }
    }

    private static void deleteBusTrip(Scanner scanner, List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        showTripsTable(trips);
        int index = InputValidator.readIntInRange(scanner, "Номер рейса для удаления (0 - отмена): ", 0, trips.size());
        if (index == 0) return;

        BusTrip target = trips.get(index - 1);
        if (InputValidator.isActionConfirmed(scanner, "Вы действительно хотите удалить рейс №" + target.getTripNumber() + "?")) {
            trips.remove(index - 1);
            FileService.saveTripsToFile(trips);
            System.out.println("Рейс успешно удален.");
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    /**
     * Индивидуальное задание №3: вывод рейсов в заданный пункт назначения,
     * прибывающих не позднее чем за 12 часов до указанного времени.
     */
    private static void executeIndividualTask(Scanner scanner, List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        System.out.println("\n--- ПОИСК РЕЙСОВ (ЗА 12 ЧАСОВ ДО ЗАДАННОГО ВРЕМЕНИ) ---");
        String destination = InputValidator.readValidString(scanner, "Введите пункт назначения: ");
        LocalTime targetTime = InputValidator.readValidTime(scanner, "Введите интересующее время (ЧЧ:ММ): ");

        int targetMinutes = targetTime.getHour() * 60 + targetTime.getMinute();
        List<BusTrip> matchingTrips = new ArrayList<>();

        for (BusTrip trip : trips) {
            if (trip.getDestination().equalsIgnoreCase(destination)) {
                int arrivalMinutes = trip.getArrivalTime().getHour() * 60 + trip.getArrivalTime().getMinute();
                int diffMinutes = (targetMinutes - arrivalMinutes + MINUTES_IN_DAY) % MINUTES_IN_DAY;
                if (diffMinutes >= MIN_ADVANCE_MINUTES) {
                    matchingTrips.add(trip);
                }
            }
        }

        if (matchingTrips.isEmpty()) {
            System.out.println("По вашему запросу подходящих рейсов не найдено.");
        } else {
            System.out.println("\nПодходящие рейсы (прибытие не позднее чем за 12 ч до " +
                    targetTime.format(BusTrip.TIME_FORMATTER) + "):");
            showTripsTable(matchingTrips);
        }
    }

    private static void searchBusTrips(Scanner scanner, List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        System.out.println("\n--- ПОИСК РЕЙСОВ ПО ПАРАМЕТРАМ ---");
        System.out.println("1. По номеру рейса\n2. По пункту назначения\n3. По типу автобуса\n0. Назад");
        int criterion = InputValidator.readIntInRange(scanner, "Выберите параметр поиска: ", 0, 3);
        if (criterion == 0) return;

        String query = InputValidator.readValidString(scanner, "Введите значение для поиска: ").toLowerCase();
        List<BusTrip> results = new ArrayList<>();

        for (BusTrip t : trips) {
            boolean isMatch = switch (criterion) {
                case 1 -> t.getTripNumber().toLowerCase().contains(query);
                case 2 -> t.getDestination().toLowerCase().contains(query);
                default -> t.getBusType().toLowerCase().contains(query);
            };
            if (isMatch) results.add(t);
        }

        if (results.isEmpty()) {
            System.out.println("По вашему запросу ничего не найдено.");
        } else {
            showTripsTable(results);
        }
    }

    private static void sortBusTrips(Scanner scanner, List<BusTrip> trips) {
        if (trips.isEmpty()) {
            System.out.println(MSG_EMPTY_LIST);
            return;
        }
        System.out.println("\n--- СОРТИРОВКА РЕЙСОВ ---");
        System.out.println("1. По пункту назначения (А-Я)\n2. По времени отправления\n3. По времени прибытия\n0. Назад");
        int criterion = InputValidator.readIntInRange(scanner, "Выберите параметр сортировки: ", 0, 3);
        if (criterion == 0) return;

        List<BusTrip> sortedList = new ArrayList<>(trips);
        Comparator<BusTrip> comparator = switch (criterion) {
            case 1 -> Comparator.comparing(BusTrip::getDestination, String.CASE_INSENSITIVE_ORDER);
            case 2 -> Comparator.comparing(BusTrip::getDepartureTime);
            default -> Comparator.comparing(BusTrip::getArrivalTime);
        };
        sortedList.sort(comparator);

        System.out.println("\nОтсортированное расписание:");
        showTripsTable(sortedList);
    }
}
