package models;

/** Immutable checkout-time snapshot of a purchased product. */
public final class OrderItem {
    private final int productId;
    private final String productName;
    private final int quantity;
    private final int unitPrice;

    public OrderItem(String productName, int quantity, int unitPrice) {
        this(0, productName, quantity, unitPrice);
    }

    public OrderItem(int productId, String productName, int quantity, int unitPrice) {
        if (productId < 0) throw new IllegalArgumentException("Product ID cannot be negative.");
        if (productName == null || productName.trim().isEmpty()) throw new IllegalArgumentException("Product name is required.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        if (unitPrice <= 0) throw new IllegalArgumentException("Unit price must be positive.");
        this.productId = productId;
        this.productName = productName.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public int getUnitPrice() { return unitPrice; }
    public long getLineTotal() { return (long) unitPrice * quantity; }
}
