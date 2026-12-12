package services;

import models.Product;
import structures.Cart;
import structures.OrderQueue;
import structures.ProductBST;
import structures.ProductHashTable;

/**
 * Member 7 - Product and Inventory Management.
 * Keeps the BST and the Hash Table synchronized (same Product objects).
 *
 * Errors are reported with exceptions (IllegalArgumentException for bad input,
 * IllegalStateException for rule violations). The UI should catch them and
 * show e.getMessage().
 */
public class InventoryManager {

    public static final int FIRST_PRODUCT_ID = 1001;

    private final ProductBST bst;
    private final ProductHashTable hashTable;
    private final Cart cart;
    private final OrderQueue orderQueue;

    private int nextProductId = FIRST_PRODUCT_ID; // never decreases -> IDs never reused

    public InventoryManager(ProductBST bst, ProductHashTable hashTable,
                            Cart cart, OrderQueue orderQueue) {
        this.bst = bst;
        this.hashTable = hashTable;
        this.cart = cart;
        this.orderQueue = orderQueue;
    }

    // ---------------------------------------------------------------- add
    public Product addProduct(String name, String category, int price, int stock) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Product name cannot be empty.");
        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("Category cannot be empty.");
        validatePrice(price);
        validateStock(stock);

        // ID is consumed only after all validation passed
        Product product = new Product(nextProductId, name.trim(), category.trim(), price, stock);
        nextProductId++;

        // SAME object goes into both structures
        bst.insert(product);
        hashTable.insert(product);
        return product;
    }

    // ------------------------------------------------------------- remove
    public void removeProduct(int productId) {
        Product product = requireProduct(productId);

        if (cart.findItem(productId) != null)
            throw new IllegalStateException(
                    "Cannot remove product " + productId + ": it is in the cart.");
        if (orderQueue.containsProduct(productId))
            throw new IllegalStateException(
                    "Cannot remove product " + productId + ": it is in a pending order.");

        bst.delete(product.getPrice(), product.getProductId());
        hashTable.delete(productId);
    }

    // -------------------------------------------------------- update price
    public void updatePrice(int productId, int newPrice) {
        validatePrice(newPrice);
        Product product = requireProduct(productId);

        if (product.getPrice() == newPrice) return; // nothing to do

        // The BST is ordered by price: delete with the OLD price,
        // change the price, then reinsert with the NEW price.
        bst.delete(product.getPrice(), product.getProductId());
        product.setPrice(newPrice);
        bst.insert(product);
        // Hash table holds the same object, so it already sees the new price.
    }

    // -------------------------------------------------------- update stock
    public void updateStock(int productId, int newStock) {
        validateStock(newStock);
        Product product = requireProduct(productId);
        product.setStock(newStock);
    }

    // --------------------------------------------------------------- query
    /** Lookup through the Hash Table. Returns null if not found. */
    public Product getProductById(int productId) {
        return hashTable.search(productId);
    }

    // ------------------------------------------------------------- helpers
    private Product requireProduct(int productId) {
        Product product = hashTable.search(productId);
        if (product == null)
            throw new IllegalArgumentException("Product " + productId + " not found.");
        return product;
    }

    private void validatePrice(int price) {
        if (price <= 0)
            throw new IllegalArgumentException("Price must be a positive whole number.");
    }

    private void validateStock(int stock) {
        if (stock < 0)
            throw new IllegalArgumentException("Stock cannot be negative.");
    }
}
