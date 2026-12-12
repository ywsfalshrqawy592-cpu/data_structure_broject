package services;

import models.Product;
import structures.Cart;
import structures.OrderQueue;
import structures.ProductBST;
import structures.ProductHashTable;

/** Keeps the shared product objects synchronized across catalog indexes. */
public final class InventoryManager {
    private final ProductBST bst;
    private final ProductHashTable hashTable;
    private final Cart cart;
    private final OrderQueue orderQueue;
    private int nextProductId = 1001;

    public InventoryManager(ProductBST bst, ProductHashTable hashTable, Cart cart, OrderQueue orderQueue) {
        if (bst == null || hashTable == null || cart == null || orderQueue == null) {
            throw new IllegalArgumentException("Inventory dependencies cannot be null.");
        }
        this.bst = bst;
        this.hashTable = hashTable;
        this.cart = cart;
        this.orderQueue = orderQueue;
    }

    public Product addProduct(String name, String category, int price, int stock) {
        Product product;
        try {
            product = new Product(nextProductId, name, category, price, stock);
        } catch (IllegalArgumentException invalid) {
            System.out.println("Could not add product: " + invalid.getMessage());
            return null;
        }
        if (!bst.insert(product)) {
            System.out.println("Could not add product to the catalog.");
            return null;
        }
        if (!hashTable.insert(product)) {
            bst.delete(product);
            System.out.println("Could not add product to the ID index.");
            return null;
        }
        nextProductId++;
        System.out.println("Added product " + product.getName() + " with ID " + product.getProductId() + ".");
        return product;
    }

    public boolean removeProduct(int productId) {
        Product product = hashTable.search(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        if (cart.findItem(productId) != null) {
            System.out.println("Cannot remove a product that is in the active cart.");
            return false;
        }
        if (orderQueue.containsProductId(productId)) {
            System.out.println("Cannot remove a product included in a pending order.");
            return false;
        }
        if (!bst.delete(product)) {
            System.out.println("Could not remove product from the catalog.");
            return false;
        }
        if (!hashTable.delete(productId)) {
            bst.insert(product);
            System.out.println("Could not remove product from the ID index.");
            return false;
        }
        System.out.println("Removed product " + productId + ".");
        return true;
    }

    public boolean updatePrice(int productId, int newPrice) {
        if (newPrice <= 0) {
            System.out.println("Price must be positive.");
            return false;
        }
        Product product = hashTable.search(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        int oldPrice = product.getPrice();
        if (!bst.delete(product)) return false;
        product.setPrice(newPrice);
        if (!bst.insert(product)) {
            product.setPrice(oldPrice);
            bst.insert(product);
            return false;
        }
        System.out.println("Updated price for product " + productId + ".");
        return true;
    }

    public boolean updateStock(int productId, int newStock) {
        if (newStock < 0) {
            System.out.println("Stock cannot be negative.");
            return false;
        }
        Product product = hashTable.search(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        product.setStock(newStock);
        return true;
    }

    public Product getProductById(int productId) {
        return hashTable.search(productId);
    }

    public int count() { return bst.count(); }
    public void display() { bst.display(); }
}
