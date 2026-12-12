package ui;

import core.Store;

/** Summary dashboard for the current store state. */
public final class Dashboard {
    private Dashboard() {
    }

    public static void display(Store store) {
        System.out.println("\n=== Admin Dashboard ===");
        System.out.println("Catalog products: " + store.getInventoryManager().count());
        System.out.println("Cart product lines: " + store.getCart().count());
        System.out.println("Pending orders: " + store.getOrderQueue().count());
    }
}
