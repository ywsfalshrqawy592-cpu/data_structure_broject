package structures;

public class RecentStack {

    public static final int CAPACITY = 10;

    private StackNode top;
    private int count;

    public RecentStack() {
        top = null;
        count = 0;
    }

    // Adds a product ID on top. If the stack is full, clears the whole history first.
    public void push(int productId) {
        if (isFull()) {
            clear();
        }
        StackNode node = new StackNode(productId);
        node.next = top;
        top = node;
        count++;
    }

    // Removes and returns the most recent ID. Returns -1 if empty.
    public int pop() {
        if (isEmpty()) {
            return -1;
        }
        int id = top.productId;
        top = top.next;
        count--;
        return id;
    }

    // Returns the most recent ID without removing it. Returns -1 if empty.
    public int peek() {
        if (isEmpty()) {
            return -1;
        }
        return top.productId;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == CAPACITY;
    }

    public int size() {
        return count;
    }

    public int count() {
        return count;
    }

    public void clear() {
        top = null;
        count = 0;
    }

    // index 0 = most recent. Returns -1 if the index is invalid.
    public int getAt(int index) {
        if (index < 0 || index >= count) {
            return -1;
        }
        StackNode current = top;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.productId;
    }

    // Displays from most recent to oldest.
    public void display() {
        if (isEmpty()) {
            System.out.println("No recently viewed products.");
            return;
        }
        System.out.println("Recently viewed (most recent first):");
        StackNode current = top;
        int position = 1;
        while (current != null) {
            System.out.println(position + ". Product ID: " + current.productId);
            current = current.next;
            position++;
        }
    }
}
