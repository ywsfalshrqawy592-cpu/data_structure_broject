import core.Store;
import models.Order;
import models.OrderItem;
import models.Product;
import structures.BSTAlgorithms;
import structures.Cart;
import structures.OrderQueue;
import structures.ProductBST;
import structures.ProductHashTable;
import structures.RecentStack;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/** Dependency-free regression checks for the manually implemented project modules. */
public final class ProjectIntegrationTests {
    private ProjectIntegrationTests() { }

    public static void main(String[] args) {
        testBstCoreAndAlgorithms();
        testHashTable();
        testCartAndRecentHistory();
        testOrderQueueAndSnapshots();
        testInventorySynchronizationAndRestrictions();
        testCheckoutLifecycleAndFailures();
        testQueueFullCheckoutAndIdRules();
        System.out.println("All project integration checks passed.");
    }

    private static void testBstCoreAndAlgorithms() {
        ProductBST tree = new ProductBST();
        BSTAlgorithms algorithms = new BSTAlgorithms();
        check(tree.count() == 0 && tree.findMin() == null && tree.findMax() == null,
                "empty BST behavior");
        check(algorithms.height(tree.getRoot()) == 0 && algorithms.countLeaves(tree.getRoot()) == 0,
                "empty BST statistics");
        check(algorithms.searchRange(tree.getRoot(), 10, 20).length == 0
                && algorithms.findClosest(tree.getRoot(), 10) == null,
                "empty BST algorithms");

        Product cheapHighId = product(1002, "cheap-high-id", 10, 0);
        Product cheapLowId = product(1001, "cheap-low-id", 10, 3);
        Product middle = product(1003, "middle", 20, 1);
        Product expensive = product(1004, "expensive", 30, 2);
        check(tree.insert(cheapHighId) && tree.insert(cheapLowId)
                && tree.insert(middle) && tree.insert(expensive), "BST insertion");
        check(!tree.insert(product(1001, "duplicate-id", 15, 1)), "BST rejects duplicate IDs");
        check(tree.count() == 4 && algorithms.size(tree.getRoot()) == 4, "BST count and size");
        check(tree.findMin() == cheapLowId && tree.findMax() == expensive,
                "BST orders equal prices by product ID");

        Product[] exactBoundary = algorithms.searchRange(tree.getRoot(), 10, 10);
        check(exactBoundary.length == 2 && exactBoundary[0] == cheapLowId
                && exactBoundary[1] == cheapHighId, "inclusive range with duplicate prices");
        check(algorithms.searchRange(tree.getRoot(), 21, 29).length == 0,
                "range with no matches");
        check(algorithms.findClosest(tree.getRoot(), 25) == middle,
                "closest-price tie chooses the lower price");
        check(algorithms.findClosest(tree.getRoot(), 10) == cheapLowId,
                "closest-price tie at equal price chooses lower product ID");
        check(algorithms.topKCheapest(tree.getRoot(), 2)[0] == cheapLowId,
                "cheapest traversal includes out-of-stock products");
        check(algorithms.topKCheapest(tree.getRoot(), 10).length == 4,
                "top K returns fewer results when the tree is smaller than K");
        check(algorithms.topKExpensive(tree.getRoot(), 2)[0] == expensive,
                "most expensive traversal");
        String exactPriceOutput = capture(() -> tree.searchPrice(10));
        check(exactPriceOutput.contains("cheap-low-id") && exactPriceOutput.contains("cheap-high-id"),
                "exact-price lookup displays all products with equal prices");

        ProductBST deletionTree = new ProductBST();
        Product root = product(1100, "root", 20, 1);
        Product left = product(1101, "left", 10, 1);
        Product right = product(1102, "right", 30, 1);
        Product successorRight = product(1103, "successor-right", 40, 1);
        deletionTree.insert(root);
        deletionTree.insert(left);
        deletionTree.insert(right);
        deletionTree.insert(successorRight);
        check(deletionTree.delete(left) && deletionTree.count() == 3,
                "delete leaf node");
        check(deletionTree.delete(right) && deletionTree.count() == 2
                && deletionTree.searchById(successorRight.getProductId()) == successorRight,
                "delete node with one child");

        ProductBST twoChildTree = new ProductBST();
        twoChildTree.insert(root);
        twoChildTree.insert(left);
        twoChildTree.insert(right);
        check(twoChildTree.delete(root) && twoChildTree.count() == 2
                && twoChildTree.searchById(root.getProductId()) == null,
                "delete node with two children");
        check(!twoChildTree.delete(9999), "delete missing ID safely");
    }

    private static void testHashTable() {
        ProductHashTable table = new ProductHashTable();
        check(ProductHashTable.CAPACITY == 11 && table.count() == 0
                && table.search(1001) == null, "empty hash table and fixed capacity");
        check(capture(table::display).contains("empty"), "display empty hash table");

        Product first = product(1001, "bucket-a", 10, 1);
        Product collision = product(1012, "bucket-b", 11, 1);
        check(table.hashFunction(first.getProductId()) == table.hashFunction(collision.getProductId()),
                "test products collide");
        check(table.insert(first) && table.insert(collision), "separate chaining insertion");
        check(table.search(first.getProductId()) == first
                && table.search(collision.getProductId()) == collision,
                "hash lookup returns shared product references");
        check(!table.insert(product(1001, "duplicate", 99, 1)), "reject duplicate product ID");
        check(table.delete(collision.getProductId()) && table.search(first.getProductId()) == first,
                "delete chain head and preserve collision neighbor");
        check(table.delete(first.getProductId()) && table.count() == 0,
                "delete final hash entry");
    }

    private static void testCartAndRecentHistory() {
        Cart cart = new Cart();
        check(cart.isEmpty() && cart.count() == 0, "empty cart");
        check(cart.addItem(1001, 2, 5) && cart.addItem(1001, 1, 5)
                && cart.count() == 1 && cart.findItem(1001).getQuantity() == 3,
                "duplicate cart items merge");
        check(!cart.addItem(1001, Integer.MAX_VALUE, Integer.MAX_VALUE),
                "cart addition avoids integer overflow and excess stock");
        check(!cart.addItem(1002, 0, 5) && !cart.addItem(1002, 2, 1),
                "cart rejects invalid quantity and insufficient stock");
        expectIllegalArgument(() -> new models.CartItem(1001, 0), "CartItem rejects zero quantity");
        expectIllegalArgument(() -> cart.findItem(1001).setQuantity(0), "CartItem rejects invalid updates");
        check(cart.updateQuantity(1001, 5, 5) && !cart.updateQuantity(1001, 6, 5),
                "cart quantity update validation");
        check(cart.removeItem(1001) && cart.isEmpty(), "remove cart item");
        check(cart.addItem(1001, 1, 1), "cart can be reused after removal");
        cart.clear();
        check(cart.isEmpty() && cart.count() == 0, "clear cart");

        RecentStack recent = new RecentStack();
        check(recent.isEmpty() && recent.pop() == -1, "empty recent stack");
        for (int id = 1; id <= RecentStack.CAPACITY; id++) recent.push(id);
        check(recent.isFull() && recent.peek() == 10 && recent.getAt(0) == 10
                && recent.getAt(9) == 1, "recent stack order and capacity");
        recent.push(11);
        check(recent.size() == 1 && recent.peek() == 11,
                "full recent stack clears before pushing new ID");

        Store store = new Store();
        Product viewed = store.getInventoryManager().addProduct("viewed", "C", 15, 1);
        store.getCustomerService().searchById(viewed.getProductId());
        check(store.getRecentStack().peek() == viewed.getProductId(),
                "successful ID lookup pushes recent history");
        check(store.getInventoryManager().removeProduct(viewed.getProductId()),
                "delete product that is not in cart or a pending order");
        String history = capture(store.getCustomerService()::viewRecentProducts);
        check(!history.contains("1001 | viewed") && history.contains("No recently viewed products"),
                "recent view skips deleted products");

        Product outOfStock = store.getInventoryManager().addProduct("unavailable", "C", 20, 0);
        Product available = store.getInventoryManager().addProduct("available", "C", 25, 1);
        String recommendation = capture(() -> store.getCustomerService().recommendProducts(20));
        check(outOfStock != null && available != null && recommendation.contains("OUT OF STOCK"),
                "recommendation marks out-of-stock products");
    }

    private static void testOrderQueueAndSnapshots() {
        OrderQueue queue = new OrderQueue();
        check(queue.isEmpty() && queue.peek() == null && queue.dequeue() == null,
                "empty circular queue");
        Order[] firstFive = new Order[5];
        for (int i = 0; i < firstFive.length; i++) {
            firstFive[i] = new Order(5001 + i);
            check(queue.enqueue(firstFive[i]), "enqueue within capacity");
        }
        check(queue.isFull() && queue.count() == 5 && !queue.enqueue(new Order(5006)),
                "circular queue capacity five");
        check(queue.dequeue() == firstFive[0] && queue.dequeue() == firstFive[1],
                "queue processes FIFO");
        Order sixth = new Order(5006);
        Order seventh = new Order(5007);
        check(queue.enqueue(sixth) && queue.enqueue(seventh), "circular wraparound enqueue");
        Order[] expected = {firstFive[2], firstFive[3], firstFive[4], sixth, seventh};
        for (Order order : expected) check(queue.dequeue() == order, "FIFO after wraparound");
        check(queue.isEmpty() && queue.size() == 0, "queue empty after drain");

        Product source = product(1200, "snapshot", 99, 1);
        Order snapshotOrder = new Order(5010);
        snapshotOrder.addItem(new OrderItem(source.getProductId(), source.getName(), 2, source.getPrice()));
        source.setPrice(150);
        OrderItem snapshot = snapshotOrder.getItem(0);
        check(snapshot.getProductId() == 1200 && snapshot.getProductName().equals("snapshot")
                && snapshot.getQuantity() == 2 && snapshot.getUnitPrice() == 99,
                "order item preserves checkout-time values");
        check(capture(snapshotOrder::display).contains("Unit price: 99"),
                "receipt displays checkout-time price");
    }

    private static void testInventorySynchronizationAndRestrictions() {
        Store store = new Store();
        Product first = store.getInventoryManager().addProduct("first-indexed", "C", 50, 3);
        Product second = store.getInventoryManager().addProduct("second-indexed", "C", 100, 3);
        check(first == store.getProductBST().searchById(first.getProductId())
                && first == store.getProductHashTable().search(first.getProductId()),
                "BST and hash table share the same Product object");
        check(store.getInventoryManager().updatePrice(second.getProductId(), 20)
                && store.getProductBST().findMin() == second
                && store.getProductHashTable().search(second.getProductId()) == second,
                "price update reorders BST while preserving the shared object");
        check(store.getCustomerService().addToCart(first.getProductId(), 1)
                && !store.getInventoryManager().removeProduct(first.getProductId()),
                "active cart blocks product removal");
        store.getCart().clear();
        check(store.getInventoryManager().removeProduct(first.getProductId())
                && store.getProductBST().searchById(first.getProductId()) == null
                && store.getProductHashTable().search(first.getProductId()) == null,
                "removal deletes product from both indexes");
        Product next = store.getInventoryManager().addProduct("next-id", "C", 1, 1);
        check(next.getProductId() == 1003, "removal never makes product IDs reusable");
    }

    private static void testCheckoutLifecycleAndFailures() {
        Store store = new Store();
        Product product = store.getInventoryManager().addProduct("laptop", "Electronics", 100, 4);
        check(!store.getCheckoutService().checkout(), "empty cart checkout rejected");

        check(store.getCart().addItem(9999, 1, 1), "add stale item for missing-product validation");
        check(!store.getCheckoutService().checkout() && store.getCart().count() == 1
                && store.getOrderQueue().isEmpty(), "missing product leaves state unchanged");
        store.getCart().clear();

        check(store.getCustomerService().addToCart(product.getProductId(), 3), "add product to cart");
        check(store.getInventoryManager().updateStock(product.getProductId(), 2), "lower stock");
        check(!store.getCustomerService().checkout() && store.getCart().count() == 1
                && store.getOrderQueue().isEmpty() && product.getStock() == 2,
                "insufficient stock failure is atomic");

        check(store.getInventoryManager().updateStock(product.getProductId(), 4), "restore stock");
        check(store.getCustomerService().checkout(), "valid checkout succeeds");
        check(product.getStock() == 1 && store.getCart().isEmpty()
                && store.getOrderQueue().count() == 1, "checkout reserves stock and clears cart");
        Order pending = store.getOrderQueue().peek();
        check(pending.getOrderId() == 5001 && pending.getItem(0).getUnitPrice() == 100,
                "first order ID and price snapshot");
        check(!store.getInventoryManager().removeProduct(product.getProductId()),
                "pending order blocks product removal");
        store.getInventoryManager().updatePrice(product.getProductId(), 200);
        check(pending.getItem(0).getUnitPrice() == 100, "pending price stays unchanged");
        check(store.getCheckoutService().processNextOrder() && product.getStock() == 1
                && store.getOrderQueue().isEmpty(), "processing removes order without reducing stock again");

        check(store.getCustomerService().addToCart(product.getProductId(), 1), "second order cart add");
        check(store.getCustomerService().checkout()
                && store.getOrderQueue().peek().getOrderId() == 5002,
                "failed checkouts do not consume order IDs");
    }

    private static void testQueueFullCheckoutAndIdRules() {
        Store store = new Store();
        Product product = store.getInventoryManager().addProduct("queue-stock", "C", 9, 7);
        for (int i = 0; i < OrderQueue.CAPACITY; i++) {
            check(store.getCustomerService().addToCart(product.getProductId(), 1)
                    && store.getCustomerService().checkout(), "fill pending order queue");
        }
        check(store.getOrderQueue().isFull(), "queue reaches configured capacity");
        check(!store.getInventoryManager().removeProduct(product.getProductId()),
                "pending orders retain product restriction");
        check(store.getCustomerService().addToCart(product.getProductId(), 1), "cart item with full queue");
        int stockBeforeFailure = product.getStock();
        check(!store.getCustomerService().checkout() && store.getCart().count() == 1
                && product.getStock() == stockBeforeFailure,
                "full queue failure leaves cart and stock unchanged");
        check(store.getCheckoutService().processNextOrder(), "free a queue slot");
        check(store.getCustomerService().checkout() && store.getOrderQueue().count() == 5,
                "queue wraparound after a failed checkout");
        for (int expectedOrderId = 5002; expectedOrderId <= 5005; expectedOrderId++) {
            check(store.getCheckoutService().processNextOrder(), "drain FIFO orders after wraparound");
            if (expectedOrderId < 5005) {
                check(store.getOrderQueue().peek().getOrderId() == expectedOrderId + 1,
                        "FIFO sequence remains ordered");
            }
        }
        check(store.getOrderQueue().peek().getOrderId() == 5006,
                "failed checkout does not consume order ID");

        check(store.getInventoryManager().removeProduct(product.getProductId()) == false,
                "pending queue still blocks removal after wraparound");
        check(store.getProductHashTable().search(1001) == product,
                "store uses the shared product reference");
        check(store.getInventoryManager().updateStock(product.getProductId(), 0), "zero stock is allowed");
        check(!store.getInventoryManager().updateStock(product.getProductId(), -1),
                "negative stock is rejected");

        Store ids = new Store();
        Product first = ids.getInventoryManager().addProduct("first", "C", 1, 1);
        check(ids.getInventoryManager().removeProduct(first.getProductId()), "remove first product");
        Product next = ids.getInventoryManager().addProduct("next", "C", 1, 1);
        check(next.getProductId() == 1002, "deleted product IDs are never reused");
    }

    private static Product product(int id, String name, int price, int stock) {
        return new Product(id, name, "Test", price, stock);
    }

    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(output)) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(original);
        }
        return output.toString();
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }
}
