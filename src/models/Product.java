package models;

/** Shared product object referenced by both the BST and the ID hash table. */
public final class Product {
    private final int productId;
    private final String name;
    private final String category;
    private int price;
    private int stock;

    public Product(int productId, String name, String category, int price, int stock) {
        if (productId <= 0) throw new IllegalArgumentException("Product ID must be positive.");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required.");
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Category is required.");
        if (price <= 0) throw new IllegalArgumentException("Price must be positive.");
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        this.productId = productId;
        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
        this.stock = stock;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void setPrice(int price) {
        if (price <= 0) throw new IllegalArgumentException("Price must be positive.");
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        this.stock = stock;
    }
}
