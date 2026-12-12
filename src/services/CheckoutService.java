package services;

import models.CartItem;
import models.Order;
import models.OrderItem;
import models.Product;
import structures.Cart;
import structures.CartNode;
import structures.OrderQueue;

/** Validates and commits checkout, then processes queued order receipts. */
public final class CheckoutService {
    private final Cart cart;
    private final OrderQueue orderQueue;
    private final InventoryManager inventory;
    private int nextOrderId = 5001;

    public CheckoutService(Cart cart, OrderQueue orderQueue, InventoryManager inventory) {
        if (cart == null || orderQueue == null || inventory == null) {
            throw new IllegalArgumentException("Checkout dependencies cannot be null.");
        }
        this.cart = cart;
        this.orderQueue = orderQueue;
        this.inventory = inventory;
    }

    public boolean checkout() {
        if (cart.isEmpty()) {
            System.out.println("Checkout failed: the cart is empty.");
            return false;
        }
        if (orderQueue.isFull()) {
            System.out.println("Checkout failed: the order queue is full.");
            return false;
        }

        // Validate every line before changing stock, queue state, cart, or order ID.
        int itemCount = cart.size();
        Product[] products = new Product[itemCount];
        CartItem[] cartItems = new CartItem[itemCount];
        int[] originalStocks = new int[itemCount];
        int index = 0;
        for (CartNode node = cart.getHead(); node != null; node = node.getNext()) {
            CartItem item = node.getItem();
            Product product = inventory.getProductById(item.getProductId());
            if (product == null) {
                System.out.println("Checkout failed: product " + item.getProductId() + " not found.");
                return false;
            }
            if (item.getQuantity() <= 0 || item.getQuantity() > product.getStock()) {
                System.out.println("Checkout failed: not enough stock for " + product.getName() + ".");
                return false;
            }
            products[index] = product;
            cartItems[index] = item;
            originalStocks[index] = product.getStock();
            index++;
        }
        if (index != itemCount) {
            System.out.println("Checkout failed: cart contents changed during validation.");
            return false;
        }

        // Snapshot item names, quantities, and prices before any stock updates.
        Order order = new Order(nextOrderId);
        for (int i = 0; i < itemCount; i++) {
            Product product = products[i];
            CartItem item = cartItems[i];
            order.addItem(new OrderItem(product.getProductId(), product.getName(),
                    item.getQuantity(), product.getPrice()));
        }

        // Reserve each validated line. If any update or enqueue fails, restore prior stock.
        int reservedCount = 0;
        for (int i = 0; i < itemCount; i++) {
            Product product = products[i];
            int reservedStock = originalStocks[i] - cartItems[i].getQuantity();
            if (!inventory.updateStock(product.getProductId(), reservedStock)) {
                restoreStock(products, originalStocks, reservedCount);
                System.out.println("Checkout failed: stock could not be reserved.");
                return false;
            }
            reservedCount++;
        }

        // Queue capacity was checked above; still handle a failed enqueue without leaving stock changed.
        if (!orderQueue.enqueue(order)) {
            restoreStock(products, originalStocks, reservedCount);
            System.out.println("Checkout failed: the order queue is full.");
            return false;
        }
        cart.clear();
        System.out.println("Checkout successful. Order ID: " + nextOrderId);
        nextOrderId++;
        return true;
    }

    private void restoreStock(Product[] products, int[] originalStocks, int count) {
        for (int i = 0; i < count; i++) {
            Product product = products[i];
            inventory.updateStock(product.getProductId(), originalStocks[i]);
        }
    }

    public boolean processNextOrder() {
        if (orderQueue.isEmpty()) {
            System.out.println("No pending orders.");
            return false;
        }
        Order order = orderQueue.dequeue();
        if (order == null) {
            System.out.println("No pending orders.");
            return false;
        }
        order.display();
        return true;
    }
}
