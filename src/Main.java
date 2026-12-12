import ui.AdminMenu;
import ui.CustomerMenu;
import ui.MenuInput;
import core.Store;

import java.util.Scanner;

/** Console entry point; creates one shared Store for both menus. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Store store = new Store();
            AdminMenu adminMenu = new AdminMenu(scanner, store);
            CustomerMenu customerMenu = new CustomerMenu(scanner, store.getCustomerService());
            boolean running = true;

            while (running) {
                System.out.println("\n=== Smart E-Commerce System ===");
                System.out.println("1. Admin");
                System.out.println("2. Customer");
                System.out.println("0. Exit");
                int choice = MenuInput.readInt(scanner, "Choose an option: ", 0, 2);

                switch (choice) {
                    case 1:
                        adminMenu.run();
                        break;
                    case 2:
                        customerMenu.run();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        // readInt constrains the choice to this switch's valid range.
                        break;
                }
            }
        }
    }
}
