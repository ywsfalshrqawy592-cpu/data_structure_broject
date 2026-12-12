package structures;

import models.Product;

public class BSTAlgorithms {

    private int count; // عدد النتايج اللي جمعناها

    public int height(BSTNode node) {
        if (node == null) return 0;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    public int size(BSTNode node) {
        if (node == null) return 0;
        return 1 + size(node.left) + size(node.right);
    }

    public int countLeaves(BSTNode node) {
        if (node == null) return 0;
        if (node.left == null && node.right == null) return 1;
        return countLeaves(node.left) + countLeaves(node.right);
    }

    public Product[] searchRange(BSTNode root, int min, int max) {
        Product[] result = new Product[countRange(root, min, max)];
        count = 0;
        range(root, min, max, result);
        return result;
    }

    private int countRange(BSTNode node, int min, int max) {
        if (node == null) return 0;
        int price = node.product.getPrice();
        if (price < min) return countRange(node.right, min, max);
        if (price > max) return countRange(node.left, min, max);
        return 1 + countRange(node.left, min, max) + countRange(node.right, min, max);
    }

    private void range(BSTNode node, int min, int max, Product[] result) {
        if (node == null) return;
        int price = node.product.getPrice();
        if (price >= min) range(node.left, min, max, result);
        if (price >= min && price <= max) result[count++] = node.product;
        if (price <= max) range(node.right, min, max, result);
    }

    public Product findClosest(BSTNode root, int budget) {
        if (root == null) return null;

        int best = root.product.getPrice();
        BSTNode node = root;
        while (node != null) {
            int price = node.product.getPrice();
            int diff = Math.abs(price - budget);
            int bestDiff = Math.abs(best - budget);
            if (diff < bestDiff || (diff == bestDiff && price < best)) best = price;
            node = (budget <= price) ? node.left : node.right;
        }

        Product answer = null;
        node = root;
        while (node != null) {
            int price = node.product.getPrice();
            if (price == best) answer = node.product;
            node = (price >= best) ? node.left : node.right;
        }
        return answer;
    }

    public Product[] topKCheapest(BSTNode root, int k) {
        Product[] result = new Product[Math.max(0, k)];
        count = 0;
        cheapest(root, result);
        return trim(result);
    }

    private void cheapest(BSTNode node, Product[] result) {
        if (node == null || count == result.length) return;
        cheapest(node.left, result);
        if (count < result.length) result[count++] = node.product;
        cheapest(node.right, result);
    }

    public Product[] topKExpensive(BSTNode root, int k) {
        Product[] result = new Product[Math.max(0, k)];
        count = 0;
        expensive(root, result);
        return trim(result);
    }

    private void expensive(BSTNode node, Product[] result) {
        if (node == null || count == result.length) return;
        expensive(node.right, result);
        if (count < result.length) result[count++] = node.product;
        expensive(node.left, result);
    }

    private Product[] trim(Product[] full) {
        Product[] out = new Product[count];
        for (int i = 0; i < count; i++) out[i] = full[i];
        return out;
    }

    public void display(BSTNode node) {
        if (node == null) return;
        display(node.left);
        Product p = node.product;
        System.out.println(p.getProductId() + " - " + p.getName() + " - " + p.getPrice()
                + (p.getStock() == 0 ? " (Out of Stock)" : ""));
        display(node.right);
    }
}
