package core;

import services.CheckoutService;
import services.CustomerService;
import services.InventoryManager;
import structures.BSTAlgorithms;
import structures.Cart;
import structures.OrderQueue;
import structures.ProductBST;
import structures.ProductHashTable;
import structures.RecentStack;

/** Composition root: creates each shared structure once and wires all services to it. */
public final class Store {
    private final ProductBST productBST;
    private final BSTAlgorithms bstAlgorithms;
    private final ProductHashTable productHashTable;
    private final Cart cart;
    private final OrderQueue orderQueue;
    private final RecentStack recentStack;
    private final InventoryManager inventoryManager;
    private final CheckoutService checkoutService;
    private final CustomerService customerService;

    public Store() {
        productBST = new ProductBST();
        bstAlgorithms = new BSTAlgorithms();
        productHashTable = new ProductHashTable();
        cart = new Cart();
        orderQueue = new OrderQueue();
        recentStack = new RecentStack();
        inventoryManager = new InventoryManager(productBST, productHashTable, cart, orderQueue);
        checkoutService = new CheckoutService(cart, orderQueue, inventoryManager);
        customerService = new CustomerService(cart, productBST, bstAlgorithms,
                productHashTable, recentStack, checkoutService);
    }

    public ProductBST getProductBST() { return productBST; }
    public BSTAlgorithms getBstAlgorithms() { return bstAlgorithms; }
    public ProductHashTable getProductHashTable() { return productHashTable; }
    public Cart getCart() { return cart; }
    public OrderQueue getOrderQueue() { return orderQueue; }
    public RecentStack getRecentStack() { return recentStack; }
    public InventoryManager getInventoryManager() { return inventoryManager; }
    public CheckoutService getCheckoutService() { return checkoutService; }
    public CustomerService getCustomerService() { return customerService; }
}
