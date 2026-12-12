package structures;

import models.Product;

/** Fixed-capacity product ID index using separate chaining. */
public class ProductHashTable {
    public static final int CAPACITY = 11;
    private final HashNode[] buckets = new HashNode[CAPACITY];
    private int size;

    public int hashFunction(int productId) {
        return Math.floorMod(productId, CAPACITY);
    }

    public boolean insert(Product product) {
        if (product == null || product.getProductId() <= 0) return false;
        int index = hashFunction(product.getProductId());
        for (HashNode node = buckets[index]; node != null; node = node.next) {
            if (node.product.getProductId() == product.getProductId()) return false;
        }
        HashNode node = new HashNode(product);
        node.next = buckets[index];
        buckets[index] = node;
        size++;
        return true;
    }

    public Product search(int productId) {
        if (productId <= 0) return null;
        for (HashNode node = buckets[hashFunction(productId)]; node != null; node = node.next) {
            if (node.product.getProductId() == productId) return node.product;
        }
        return null;
    }

    public boolean delete(int productId) {
        if (productId <= 0) return false;
        int index = hashFunction(productId);
        HashNode previous = null;
        HashNode current = buckets[index];
        while (current != null) {
            if (current.product.getProductId() == productId) {
                if (previous == null) buckets[index] = current.next;
                else previous.next = current.next;
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int count() { return size; }
    public int size() { return size; }

    public void display() {
        if (size == 0) {
            System.out.println("Hash table is empty.");
            return;
        }
        for (int i = 0; i < CAPACITY; i++) {
            System.out.print("Bucket " + i + ": ");
            HashNode node = buckets[i];
            if (node == null) System.out.print("empty");
            while (node != null) {
                Product product = node.product;
                System.out.print("[" + product.getProductId() + " " + product.getName()
                        + " " + product.getPrice() + "] ");
                node = node.next;
            }
            System.out.println();
        }
    }
}
