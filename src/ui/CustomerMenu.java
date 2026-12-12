package ui;

import services.CustomerService;
import java.util.Scanner;

/** Customer console menu backed by CustomerService. */
public final class CustomerMenu {
    private final Scanner scanner;
    private final CustomerService customerService;

    public CustomerMenu(Scanner scanner, CustomerService customerService) {
        if (scanner == null || customerService == null) {
            throw new IllegalArgumentException("Scanner and customer service are required.");
        }
        this.scanner = scanner;
        this.customerService = customerService;
    }

    public void run() {
        boolean inMenu = true;
        while (inMenu) {
            displayOptions();
            int choice = MenuInput.readInt(scanner, "Choose an option: ", 0, 12);
            switch (choice) {
                case 1:
                    browseProducts();
                    break;
                case 2:
                    searchById();
                    break;
                case 3:
                    searchByPrice();
                    break;
                case 4:
                    searchByRange();
                    break;
                case 5:
                    recommendProducts();
                    break;
                case 6:
                    showTopK(true);
                    break;
                case 7:
                    showTopK(false);
                    break;
                case 8:
                    addToCart();
                    break;
                case 9:
                    removeFromCart();
                    break;
                case 10:
                    displayCart();
                    break;
                case 11:
                    checkout();
                    break;
                case 12:
                    viewRecentProducts();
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
        System.out.println("\n=== Customer Menu ===");
        System.out.println("1. Browse products");
        System.out.println("2. Search by product ID");
        System.out.println("3. Search by exact price");
        System.out.println("4. Search by price range");
        System.out.println("5. Get budget recommendations");
        System.out.println("6. Display K cheapest products");
        System.out.println("7. Display K most expensive products");
        System.out.println("8. Add item to cart");
        System.out.println("9. Remove item from cart");
        System.out.println("10. Display cart");
        System.out.println("11. Checkout");
        System.out.println("12. View recently viewed products");
        System.out.println("0. Return to main menu");
    }

    private void browseProducts() {
        System.out.println("1. Ascending price");
        System.out.println("2. Descending price");
        int order = MenuInput.readInt(scanner, "Choose an order: ", 1, 2);
        customerService.browseProducts(order == 1);
    }

    private void searchById() {
        int productId = MenuInput.readPositiveInt(scanner, "Product ID: ");
        customerService.searchById(productId);
    }

    private void searchByPrice() {
        int price = MenuInput.readPositiveInt(scanner, "Exact price: ");
        customerService.searchByPrice(price);
    }

    private void searchByRange() {
        int minimum = MenuInput.readPositiveInt(scanner, "Minimum price: ");
        int maximum = MenuInput.readPositiveInt(scanner, "Maximum price: ");
        if (minimum > maximum) {
            System.out.println("Minimum price cannot exceed maximum price.");
            return;
        }
        customerService.searchByRange(minimum, maximum);
    }

    private void recommendProducts() {
        int budget = MenuInput.readPositiveInt(scanner, "Budget: ");
        customerService.recommendProducts(budget);
    }

    private void showTopK(boolean cheapest) {
        int count = MenuInput.readPositiveInt(scanner, "Number of products (K): ");
        if (cheapest) {
            customerService.showCheapest(count);
        } else {
            customerService.showMostExpensive(count);
        }
    }

    private void addToCart() {
        int productId = MenuInput.readPositiveInt(scanner, "Product ID: ");
        int quantity = MenuInput.readPositiveInt(scanner, "Quantity: ");
        customerService.addToCart(productId, quantity);
    }

    private void removeFromCart() {
        int productId = MenuInput.readPositiveInt(scanner, "Product ID: ");
        customerService.removeFromCart(productId);
    }

    private void displayCart() {
        customerService.displayCart();
    }

    private void checkout() {
        customerService.checkout();
    }

    private void viewRecentProducts() {
        customerService.viewRecentProducts();
    }
}
