package structures;

import models.Order;

/** Fixed-capacity circular FIFO queue for pending orders. */
public final class OrderQueue {
    public static final int CAPACITY = 5;
    private final Order[] orders = new Order[CAPACITY];
    private int front;
    private int rear;
    private int size;

    public boolean enqueue(Order order) {
        if (order == null || isFull()) return false;
        orders[rear] = order;
        rear = (rear + 1) % CAPACITY;
        size++;
        return true;
    }

    public Order dequeue() {
        if (isEmpty()) return null;
        Order order = orders[front];
        orders[front] = null;
        front = (front + 1) % CAPACITY;
        size--;
        return order;
    }

    public Order peek() { return isEmpty() ? null : orders[front]; }
    public boolean isFull() { return size == CAPACITY; }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public int count() { return size; }

    public boolean containsProductId(int productId) {
        for (int i = 0; i < size; i++) {
            Order order = orders[(front + i) % CAPACITY];
            if (order.containsProductId(productId)) return true;
        }
        return false;
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("No pending orders.");
            return;
        }
        System.out.println("Pending orders (FIFO):");
        for (int i = 0; i < size; i++) {
            Order order = orders[(front + i) % CAPACITY];
            System.out.println("Order ID: " + order.getOrderId() + " | Items: " + order.size());
        }
    }
}
