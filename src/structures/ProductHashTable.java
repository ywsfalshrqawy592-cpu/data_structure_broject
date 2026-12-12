package structures;

import models.Product;

public class ProductHashTable {

    private static final int CAPACITY = 11;
    private HashNode[] buckets;

    public ProductHashTable() {
        buckets = new HashNode[CAPACITY];
    }

    public int hashFunction(int productId) {
        return productId % CAPACITY;
    }

    public boolean insert(Product product) {
        if (product == null) {
            return false;
        }

        int index = hashFunction(product.getProductId());

        HashNode current = buckets[index];
        while (current != null) {
            if (current.product.getProductId() == product.getProductId()) {
                return false;
            }
            current = current.next;
        }

        HashNode newNode = new HashNode(product);
        newNode.next = buckets[index];
        buckets[index] = newNode;
        return true;
    }

    public Product search(int productId) {
        int index = hashFunction(productId);
        HashNode current = buckets[index];

        while (current != null) {
            if (current.product.getProductId() == productId) {
                return current.product;
            }
            current = current.next;
        }
        return null;
    }

    public boolean delete(int productId) {
        int index = hashFunction(productId);
        HashNode current = buckets[index];
        HashNode previous = null;

        while (current != null) {
            if (current.product.getProductId() == productId) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int count() {
        int total = 0;
        for (int i = 0; i < CAPACITY; i++) {
            HashNode current = buckets[i];
            while (current != null) {
                total++;
                current = current.next;
            }
        }
        return total;
    }

    public void display() {
        if (count() == 0) {
            System.out.println("Hash table is empty");
            return;
        }

        for (int i = 0; i < CAPACITY; i++) {
            System.out.print("Bucket " + i + ": ");
            HashNode current = buckets[i];
            if (current == null) {
                System.out.println("empty");
                continue;
            }
            while (current != null) {
                Product p = current.product;
                System.out.print("[" + p.getProductId() + " " + p.getName() + " " + p.getPrice() + "] ");
                current = current.next;
            }
            System.out.println();
        }
    }
}
