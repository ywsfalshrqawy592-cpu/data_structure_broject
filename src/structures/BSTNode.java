package structures;

import models.Product;

/** Node in the product catalog BST. */
public final class BSTNode {
    Product product;
    BSTNode left;
    BSTNode right;

    public BSTNode(Product product) {
        if (product == null) throw new IllegalArgumentException("Product cannot be null.");
        this.product = product;
    }

    public Product getProduct() { return product; }
    public BSTNode getLeft() { return left; }
    public BSTNode getRight() { return right; }
}
