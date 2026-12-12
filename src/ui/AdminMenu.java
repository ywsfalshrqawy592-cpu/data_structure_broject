package ui;

import core.Store;
import java.util.Scanner;

/** Administrator console menu backed by the shared Store services. */
public final class AdminMenu {
    private final Scanner scanner;
    private final Store store;

    public AdminMenu(Scanner scanner, Store store) {
        if (scanner == null || store == null) {
            throw new IllegalArgumentException("Scanner and store are required.");
        }
        this.scanner = scanner;
        this.store = store;
    }

    public void run() {
        boolean inMenu = true;
        while (inMenu) {
            displayOptions();
            int choice = MenuInput.readInt(scanner, "Choose an option: ", 0, 9);
            switch (choice) {
                case 1:
                    addProduct();
                    break;
                case 2:
                    removeProduct();
                    break;
                case 3:
                    updateProduct();
                    break;
                case 4:
                    displayBst();
                    break;
                case 5:
                    displayStatistics();
                    break;
                case 6:
                    displayHashTable();
                    break;
                case 7:
                    viewPendingOrders();
                    break;
                case 8:
                    processNextOrder();
                    break;
                case 9:
                    Dashboard.display(store);
                    break;
                case 0:
                    inMenu = false;
                    break;
                default:
                    // readInt constrains the choice to this switch's valid range.
                    break;
            }
        }
    }

    private void displayOptions() {
        System.out.println("\n=== Admin Menu ===");
        System.out.println("1. Add product");
        System.out.println("2. Remove product");
        System.out.println("3. Update product price or stock");
        System.out.println("4. Display product BST");
        System.out.println("5. Display BST statistics");
        System.out.println("6. Display product hash table");
        System.out.println("7. View pending orders");
        System.out.println("8. Process next order");
        System.out.println("9. View dashboard");
        System.out.println("0. Return to main menu");
    }

    private void addProduct() {
        String name = MenuInput.readRequiredText(scanner, "Product name: ");
        String category = MenuInput.readRequiredText(scanner, "Category: ");
        int price = MenuInput.readPositiveInt(scanner, "Price (whole number): ");
        int stock = MenuInput.readNonNegativeInt(scanner, "Stock (whole number, zero allowed): ");

        store.getInventoryManager().addProduct(name, category, price, stock);
    }

    private void removeProduct() {
        int productId = MenuInput.readPositiveInt(scanner, "Product ID: ");

        store.getInventoryManager().removeProduct(productId);
    }

    private void updateProduct() {
        int productId = MenuInput.readPositiveInt(scanner, "Product ID: ");
        System.out.println("1. Update price");
        System.out.println("2. Update stock");
        int field = MenuInput.readInt(scanner, "Choose a field: ", 1, 2);
        if (field == 1) {
            int newPrice = MenuInput.readPositiveInt(scanner, "New price (whole number): ");
            store.getInventoryManager().updatePrice(productId, newPrice);
        } else {
            int newStock = MenuInput.readNonNegativeInt(scanner, "New stock (whole number, zero allowed): ");
            store.getInventoryManager().updateStock(productId, newStock);
        }
    }

    private void displayBst() {
        store.getProductBST().display();
    }

    private void displayStatistics() {
        System.out.println("Products: " + store.getProductBST().count());
        System.out.println("Height: " + store.getBstAlgorithms().height(store.getProductBST().getRoot()));
        System.out.println("Leaves: " + store.getBstAlgorithms().countLeaves(store.getProductBST().getRoot()));
    }

    private void displayHashTable() {
        store.getProductHashTable().display();
    }

    private void viewPendingOrders() {
        store.getOrderQueue().display();
    }

    private void processNextOrder() {
        store.getCheckoutService().processNextOrder();
    }
}
