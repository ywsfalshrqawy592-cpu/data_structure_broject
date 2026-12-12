package models;

/** Cart line model; implementation owned by the cart module. */

public class CartItem {

    private int productId;
    private int quantity;

    public CartItem(int productId, int quantity) {
        if (productId <= 0) throw new IllegalArgumentException("Product ID must be positive.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.quantity = quantity;
    }
}
