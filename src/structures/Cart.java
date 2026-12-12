package structures;

import models.CartItem;

public class Cart {

    private CartNode head;
    private int size;

    public Cart() {
        head = null;
        size = 0;
    }

    public CartItem findItem(int productId) {
        CartNode temp = head;

        while (temp != null) {
            if (temp.data.getProductId() == productId) {
                return temp.data;
            }
            temp = temp.next;
        }

        return null;
    }

    public boolean addItem(int productId, int quantity, int availableStock) {

        if (productId <= 0 || quantity <= 0 || availableStock < 0) {
            return false;
        }

        CartItem existing = findItem(productId);

        if (existing != null) {
            if (existing.getQuantity() > availableStock
                    || quantity > availableStock - existing.getQuantity()) {
                return false;
            }

            existing.setQuantity(existing.getQuantity() + quantity);
            return true;
        }

        if (quantity > availableStock) {
            return false;
        }

        CartItem newItem = new CartItem(productId, quantity);
        CartNode newNode = new CartNode(newItem);

        if (head == null) {
            head = newNode;
        } else {
            CartNode current = head;

            while (current.next != null) {
                current = current.next;
            }

            current.next = newNode;
        }

        size++;
        return true;
    }

    public boolean removeItem(int productId) {

        if (head == null) {
            return false;
        }

        if (head.data.getProductId() == productId) {
            head = head.next;
            size--;
            return true;
        }

        CartNode current = head;

        while (current.next != null) {
            if (current.next.data.getProductId() == productId) {
                current.next = current.next.next;
                size--;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    public boolean updateQuantity(int productId, int quantity,
                                  int availableStock) {

        if (quantity <= 0 || quantity > availableStock) {
            return false;
        }

        CartItem item = findItem(productId);

        if (item == null) {
            return false;
        }

        item.setQuantity(quantity);
        return true;
    }

    public int count() {
        return size;
    }

    /** Number of distinct product lines in the cart. */
    public int size() {
        return size;
    }

    /** Read-only traversal entry point for checkout validation and snapshots. */
    public CartNode getHead() {
        return head;
    }

    public void display() {

        if (head == null) {
            System.out.println("Shopping Cart is Empty!");
            return;
        }

        System.out.println("\n========== SHOPPING CART ==========");

        CartNode current = head;

        while (current != null) {
            System.out.println(
                "Product ID: " + current.data.getProductId()
                + " | Quantity: " + current.data.getQuantity()
            );

            current = current.next;
        }

        System.out.println("Total Different Products: " + size);
        System.out.println("===================================");
    }

    public void clear() {
        head = null;
        size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }
}
