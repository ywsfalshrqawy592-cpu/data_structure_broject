package structures;

import models.Product;

public class ProductBST {

    private BSTNode root;
    private int count;
    private final BSTAlgorithms algorithms = new BSTAlgorithms();

    public BSTNode getRoot() {
        return root;
    }

    private int compare(Product a, Product b) {
        if (a.getPrice() != b.getPrice()) return Integer.compare(a.getPrice(), b.getPrice());
        return Integer.compare(a.getProductId(), b.getProductId());
    }

    public void insert(Product product) {
        root = insert(root, product);
    }

    private BSTNode insert(BSTNode node, Product product) {
        if (node == null) {
            count++;
            return new BSTNode(product);
        }
        int c = compare(product, node.product);
        if (c < 0) node.left = insert(node.left, product);
        else if (c > 0) node.right = insert(node.right, product);
        return node;
    }

    public Product[] searchPrice(int price) {
        Product[] all = new Product[count];
        int found = collect(root, price, all, 0);
        Product[] result = new Product[found];
        for (int i = 0; i < found; i++) result[i] = all[i];
        return result;
    }

    private int collect(BSTNode node, int price, Product[] result, int i) {
        if (node == null) return i;
        int p = node.product.getPrice();
        if (p >= price) i = collect(node.left, price, result, i);
        if (p == price) result[i++] = node.product;
        if (p <= price) i = collect(node.right, price, result, i);
        return i;
    }

    public void delete(Product product) {
        root = delete(root, product);
    }

    private BSTNode delete(BSTNode node, Product product) {
        if (node == null) return null;
        int c = compare(product, node.product);
        if (c < 0) {
            node.left = delete(node.left, product);
        } else if (c > 0) {
            node.right = delete(node.right, product);
        } else {
            if (node.left == null) {
                count--;
                return node.right;
            }
            if (node.right == null) {
                count--;
                return node.left;
            }

            BSTNode next = node.right;
            while (next.left != null) next = next.left;
            node.product = next.product;
            node.right = delete(node.right, next.product);
        }
        return node;
    }

    public void inorder() {
        inorder(root);
    }

    private void inorder(BSTNode node) {
        if (node == null) return;
        inorder(node.left);
        print(node.product);
        inorder(node.right);
    }

    public void preorder() {
        preorder(root);
    }

    private void preorder(BSTNode node) {
        if (node == null) return;
        print(node.product);
        preorder(node.left);
        preorder(node.right);
    }

    public void postorder() {
        postorder(root);
    }

    private void postorder(BSTNode node) {
        if (node == null) return;
        postorder(node.left);
        postorder(node.right);
        print(node.product);
    }

    private void print(Product p) {
        System.out.println(p.getProductId() + " - " + p.getName() + " - " + p.getPrice());
    }

    public Product findMin() {
        if (root == null) return null;
        BSTNode node = root;
        while (node.left != null) node = node.left;
        return node.product;
    }

    public Product findMax() {
        if (root == null) return null;
        BSTNode node = root;
        while (node.right != null) node = node.right;
        return node.product;
    }

    public int count() {
        return count;
    }

    public void display() {
        if (root == null) System.out.println("No products in the catalog.");
        else algorithms.display(root);
    }
}
