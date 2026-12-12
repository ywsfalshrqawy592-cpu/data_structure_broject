package models;

/** Order containing immutable checkout-time item snapshots. */
public final class Order {
    private final int orderId;
    private OrderItem[] items = new OrderItem[2];
    private int itemCount;

    public Order(int orderId) {
        if (orderId < 5001) throw new IllegalArgumentException("Order ID must be at least 5001.");
        this.orderId = orderId;
    }

    public int getOrderId() { return orderId; }
    public int count() { return itemCount; }
    public int size() { return itemCount; }
    public OrderItem getItem(int index) {
        if (index < 0 || index >= itemCount) throw new IndexOutOfBoundsException("Invalid order item index.");
        return items[index];
    }

    public boolean containsProductId(int productId) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getProductId() == productId) return true;
        }
        return false;
    }

    public void addItem(OrderItem item) {
        if (item == null) throw new IllegalArgumentException("Order item cannot be null.");
        if (itemCount == items.length) {
            OrderItem[] expanded = new OrderItem[items.length * 2];
            System.arraycopy(items, 0, expanded, 0, items.length);
            items = expanded;
        }
        items[itemCount++] = item;
    }

    public void display() {
        System.out.println("\n===== Receipt for Order " + orderId + " =====");
        long total = 0;
        for (int i = 0; i < itemCount; i++) {
            OrderItem item = items[i];
            long lineTotal = item.getLineTotal();
            total += lineTotal;
            System.out.println(item.getProductName() + " | Qty: " + item.getQuantity()
                    + " | Unit price: " + item.getUnitPrice() + " | Total: " + lineTotal);
        }
        System.out.println("Order total: " + total);
        System.out.println("====================================");
    }
}
