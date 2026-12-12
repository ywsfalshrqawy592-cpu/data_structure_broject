package structures;

import models.Product;

/** Product catalog ordered by price, then by product ID. */
public class ProductBST {
    private BSTNode root;
    private int size;

    public BSTNode getRoot() { return root; }

    public boolean insert(Product product) {
        if (product == null) return false;
        if (searchById(product.getProductId()) != null) return false;
        root = insert(root, product);
        size++;
        return true;
    }

    private BSTNode insert(BSTNode node, Product product) {
        if (node == null) return new BSTNode(product);
        if (compare(product, node.product) < 0) node.left = insert(node.left, product);
        else node.right = insert(node.right, product);
        return node;
    }

    public Product searchById(int productId) {
        return searchById(root, productId);
    }

    private Product searchById(BSTNode node, int productId) {
        if (node == null) return null;
        if (node.product.getProductId() == productId) return node.product;
        Product found = searchById(node.left, productId);
        return found != null ? found : searchById(node.right, productId);
    }

    public boolean delete(Product product) {
        if (product == null) return false;
        boolean[] removed = {false};
        root = delete(root, product, removed);
        if (removed[0]) size--;
        return removed[0];
    }

    public boolean delete(int productId) {
        Product product = searchById(productId);
        return product != null && delete(product);
    }

    private BSTNode delete(BSTNode node, Product product, boolean[] removed) {
        if (node == null) return null;
        int comparison = compare(product, node.product);
        if (comparison < 0) node.left = delete(node.left, product, removed);
        else if (comparison > 0) node.right = delete(node.right, product, removed);
        else {
            removed[0] = true;
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            BSTNode successor = findMinNode(node.right);
            node.product = successor.product;
            boolean[] successorRemoved = {false};
            node.right = delete(node.right, successor.product, successorRemoved);
        }
        return node;
    }

    public Product searchPrice(int price) {
        return searchPrice(root, price);
    }

    private Product searchPrice(BSTNode node, int price) {
        if (node == null) return null;
        int nodePrice = node.product.getPrice();
        if (nodePrice == price) {
            displayPriceMatches(root, price);
            return node.product;
        }
        return price < nodePrice ? searchPrice(node.left, price) : searchPrice(node.right, price);
    }

    private void displayPriceMatches(BSTNode node, int price) {
        if (node == null) return;
        int nodePrice = node.product.getPrice();
        if (price <= nodePrice) displayPriceMatches(node.left, price);
        if (nodePrice == price) displayProduct(node.product);
        if (price >= nodePrice) displayPriceMatches(node.right, price);
    }

    public Product findMin() {
        return root == null ? null : findMinNode(root).product;
    }

    private BSTNode findMinNode(BSTNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    public Product findMax() {
        if (root == null) return null;
        BSTNode node = root;
        while (node.right != null) node = node.right;
        return node.product;
    }

    public void inorder() { traverseInorder(root, false); }
    public void reverseInorder() { traverseInorder(root, true); }
    public void preorder() { traversePreorder(root); }
    public void postorder() { traversePostorder(root); }

    private void traverseInorder(BSTNode node, boolean reverse) {
        if (node == null) return;
        traverseInorder(reverse ? node.right : node.left, reverse);
        displayProduct(node.product);
        traverseInorder(reverse ? node.left : node.right, reverse);
    }

    private void traversePreorder(BSTNode node) {
        if (node == null) return;
        displayProduct(node.product);
        traversePreorder(node.left);
        traversePreorder(node.right);
    }

    private void traversePostorder(BSTNode node) {
        if (node == null) return;
        traversePostorder(node.left);
        traversePostorder(node.right);
        displayProduct(node.product);
    }

    public int count() { return size; }
    public int size() { return size; }

    public void display() {
        if (root == null) {
            System.out.println("Product catalog is empty.");
            return;
        }
        inorder();
    }

    private int compare(Product first, Product second) {
        int byPrice = Integer.compare(first.getPrice(), second.getPrice());
        return byPrice != 0 ? byPrice : Integer.compare(first.getProductId(), second.getProductId());
    }

    private void displayProduct(Product product) {
        System.out.println(product.getProductId() + " | " + product.getName() + " | "
                + product.getCategory() + " | Price: " + product.getPrice()
                + (product.getStock() == 0 ? " | OUT OF STOCK" : " | Stock: " + product.getStock()));
    }
}
