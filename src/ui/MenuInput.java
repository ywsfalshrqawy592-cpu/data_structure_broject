package ui;

import java.util.Scanner;

/** Small console input helpers shared by the Member 9 menus. */
public final class MenuInput {
    private MenuInput() {
    }

    public static int readInt(Scanner scanner, String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The loop below provides the consistent validation message.
            }
            System.out.println("Enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    public static int readPositiveInt(Scanner scanner, String prompt) {
        return readInt(scanner, prompt, 1, Integer.MAX_VALUE);
    }

    public static int readNonNegativeInt(Scanner scanner, String prompt) {
        return readInt(scanner, prompt, 0, Integer.MAX_VALUE);
    }

    public static String readRequiredText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This value cannot be empty.");
        }
    }
}
