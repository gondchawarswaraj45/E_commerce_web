package ecommerce.util;

import java.util.Scanner;

/**
 * Utility class providing reusable console I/O helpers.
 * Centralizes all Scanner usage to avoid resource leaks.
 */
public final class ConsoleHelper {

    private ConsoleHelper() {} // Utility class – no instantiation

    private static final Scanner scanner = new Scanner(System.in);

    // ─── Read helpers ──────────────────────────────────────────────────────────

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static String readNonBlank(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isBlank()) System.out.println("  ⚠️  Input cannot be empty. Try again.");
        } while (input.isBlank());
        return input;
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️  Please enter a valid integer.");
            }
        }
    }

    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int val = readInt(prompt);
            if (val >= min && val <= max) return val;
            System.out.printf("  ⚠️  Please enter a number between %d and %d.%n", min, max);
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️  Please enter a valid number.");
            }
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.equals("y") || ans.equals("yes")) return true;
            if (ans.equals("n") || ans.equals("no"))  return false;
            System.out.println("  ⚠️  Please enter 'y' or 'n'.");
        }
    }

    // ─── Display helpers ───────────────────────────────────────────────────────

    public static void printHeader(String title) {
        String line = "═".repeat(60);
        System.out.printf("%n╔%s╗%n║  %-56s  ║%n╚%s╝%n", line, title, line);
    }

    public static void printSeparator() {
        System.out.println("  " + "─".repeat(66));
    }

    public static void printSuccess(String message) {
        System.out.println("  ✅ " + message);
    }

    public static void printError(String message) {
        System.out.println("  ❌ " + message);
    }

    public static void printInfo(String message) {
        System.out.println("  ℹ️  " + message);
    }

    public static void pressEnterToContinue() {
        System.out.print("\n  Press ENTER to continue...");
        scanner.nextLine();
    }

    public static void close() {
        scanner.close();
    }
}
