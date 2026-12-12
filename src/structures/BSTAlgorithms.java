package structures;

import models.Product;

/** Advanced operations over a ProductBST root. */
public class BSTAlgorithms {
    public int height(BSTNode node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    public int size(BSTNode node) {
        return node == null ? 0 : 1 + size(node.left) + size(node.right);
    }

    public int countLeaves(BSTNode node) {
        if (node == null) return 0;
        if (node.left == null && node.right == null) return 1;
        return countLeaves(node.left) + countLeaves(node.right);
    }

    public Product[] searchRange(BSTNode root, int min, int max) {
        if (min > max) return new Product[0];
        Product[] result = new Product[countRange(root, min, max)];
        fillRange(root, min, max, result, new int[]{0});
        return result;
    }

    private int countRange(BSTNode node, int min, int max) {
        if (node == null) return 0;
        int price = node.product.getPrice();
        if (price < min) return countRange(node.right, min, max);
        if (price > max) return countRange(node.left, min, max);
        return 1 + countRange(node.left, min, max) + countRange(node.right, min, max);
    }

    private void fillRange(BSTNode node, int min, int max, Product[] output, int[] index) {
        if (node == null) return;
        int price = node.product.getPrice();
        if (price >= min) fillRange(node.left, min, max, output, index);
        if (price >= min && price <= max) output[index[0]++] = node.product;
        if (price <= max) fillRange(node.right, min, max, output, index);
    }

    public Product findClosest(BSTNode root, int budget) {
        if (root == null) return null;
        Product candidate = root.product;
        BSTNode node = root;
        while (node != null) {
            Product current = node.product;
            long difference = Math.abs((long) current.getPrice() - budget);
            long bestDifference = Math.abs((long) candidate.getPrice() - budget);
            if (difference < bestDifference
                    || (difference == bestDifference && compare(current, candidate) < 0)) {
                candidate = current;
            }
            node = budget < current.getPrice() ? node.left : node.right;
        }
        return lowestIdAtPrice(root, candidate.getPrice());
    }

    private Product lowestIdAtPrice(BSTNode node, int price) {
        Product best = null;
        while (node != null) {
            int nodePrice = node.product.getPrice();
            if (nodePrice < price) node = node.right;
            else if (nodePrice > price) node = node.left;
            else {
                best = node.product;
                node = node.left;
            }
        }
        return best;
    }

    public Product[] topKCheapest(BSTNode root, int k) {
        Product[] output = new Product[Math.max(0, k)];
        int[] count = {0};
        cheapest(root, output, count);
        return trim(output, count[0]);
    }

    private void cheapest(BSTNode node, Product[] output, int[] count) {
        if (node == null || count[0] >= output.length) return;
        cheapest(node.left, output, count);
        if (count[0] < output.length) output[count[0]++] = node.product;
        cheapest(node.right, output, count);
    }

    public Product[] topKExpensive(BSTNode root, int k) {
        Product[] output = new Product[Math.max(0, k)];
        int[] count = {0};
        expensive(root, output, count);
        return trim(output, count[0]);
    }

    private void expensive(BSTNode node, Product[] output, int[] count) {
        if (node == null || count[0] >= output.length) return;
        expensive(node.right, output, count);
        if (count[0] < output.length) output[count[0]++] = node.product;
        expensive(node.left, output, count);
    }

    private Product[] trim(Product[] values, int count) {
        Product[] result = new Product[count];
        System.arraycopy(values, 0, result, 0, count);
        return result;
    }

    private int compare(Product first, Product second) {
        int byPrice = Integer.compare(first.getPrice(), second.getPrice());
        return byPrice != 0 ? byPrice : Integer.compare(first.getProductId(), second.getProductId());
    }
}
