package busstation;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Модуль для безопасного считывания и проверки пользовательского ввода.
 */
public class InputValidator {
    private static final String FORBIDDEN_SYMBOL = ";";
    private static final String ERR_NOT_INT = "Ошибка: необходимо ввести целое число!";
    private static final String ERR_RANGE = "Ошибка: введите число в диапазоне от %d до %d!%n";
    private static final String ERR_EMPTY_OR_SEMICOLON = "Ошибка: строка не может быть пустой или содержать символ ';'.";
    private static final String ERR_TIME_FORMAT = "Ошибка: введите корректное время в формате ЧЧ:ММ (например, 08:45)!";

    public static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!isNumberNumeric(input)) {
                System.out.println(ERR_NOT_INT);
                continue;
            }
            int value = Integer.parseInt(input);
            if (isNumberRangeCorrect(value, min, max)) {
                return value;
            }
            System.out.printf(ERR_RANGE, min, max);
        }
    }

    public static String readValidString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty() && !input.contains(FORBIDDEN_SYMBOL)) {
                return input;
            }
            System.out.println(ERR_EMPTY_OR_SEMICOLON);
        }
    }

    public static LocalTime readValidTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalTime.parse(input, BusTrip.TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println(ERR_TIME_FORMAT);
            }
        }
    }

    public static boolean isNumberNumeric(String text) {
        try {
            Integer.parseInt(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isNumberRangeCorrect(int value, int min, int max) {
        return value >= min && value <= max;
    }

    public static boolean isActionConfirmed(Scanner scanner, String actionMessage) {
        int choice = readIntInRange(scanner, actionMessage + " (1 - Да, 0 - Нет): ", 0, 1);
        return choice == 1;
    }
}
