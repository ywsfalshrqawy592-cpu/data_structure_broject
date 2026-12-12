package services;

import models.CartItem;
import models.Product;
import structures.BSTAlgorithms;
import structures.Cart;
import structures.ProductBST;
import structures.ProductHashTable;
import structures.RecentStack;

/** Customer-facing operations over the store's shared structures. */
public final class CustomerService {
    private final Cart cart;
    private final ProductBST bst;
    private final BSTAlgorithms algorithms;
    private final ProductHashTable hashTable;
    private final RecentStack recent;
    private final CheckoutService checkoutService;

    public CustomerService(Cart cart, ProductBST bst, BSTAlgorithms algorithms,
                           ProductHashTable hashTable, RecentStack recent,
                           CheckoutService checkoutService) {
        if (cart == null || bst == null || algorithms == null || hashTable == null
                || recent == null || checkoutService == null) {
            throw new IllegalArgumentException("Customer service dependencies cannot be null.");
        }
        this.cart = cart;
        this.bst = bst;
        this.algorithms = algorithms;
        this.hashTable = hashTable;
        this.recent = recent;
        this.checkoutService = checkoutService;
    }

    public boolean addToCart(int productId, int quantity) {
        Product product = hashTable.search(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }
        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return false;
        }
        CartItem existing = cart.findItem(productId);
        int alreadyInCart = existing == null ? 0 : existing.getQuantity();
        if (alreadyInCart > product.getStock()
                || quantity > product.getStock() - alreadyInCart) {
            System.out.println("Not enough stock. Available: " + product.getStock()
                    + ", already in cart: " + alreadyInCart);
            return false;
        }
        if (!cart.addItem(productId, quantity, product.getStock())) {
            System.out.println("Could not add the requested quantity to the cart.");
            return false;
        }
        System.out.println("Added to cart: " + product.getName());
        return true;
    }

    public boolean removeFromCart(int productId) {
        if (!cart.removeItem(productId)) {
            System.out.println("Product is not in the cart.");
            return false;
        }
        System.out.println("Removed from cart.");
        return true;
    }

    public void displayCart() {
        cart.display();
    }

    public boolean checkout() {
        return checkoutService.checkout();
    }

    public boolean processNextOrder() {
        return checkoutService.processNextOrder();
    }

    public void browseProducts() {
        browseProducts(true);
    }

    public void browseProducts(boolean ascending) {
        if (isCatalogEmpty()) return;
        if (ascending) bst.inorder();
        else bst.reverseInorder();
    }

    public Product searchById(int productId) {
        Product product = hashTable.search(productId);
        if (product == null) {
            System.out.println("Product not found.");
            return null;
        }
        recent.push(productId);
        displayProduct(product);
        return product;
    }

    public void searchByPrice(int price) {
        if (price <= 0) {
            System.out.println("Price must be positive.");
            return;
        }
        if (isCatalogEmpty()) return;
        if (bst.searchPrice(price) == null) {
            System.out.println("No products found at that price.");
        }
    }

    public void searchByRange(int minimum, int maximum) {
        if (minimum <= 0 || maximum <= 0 || minimum > maximum) {
            System.out.println("Enter a valid positive price range.");
            return;
        }
        if (isCatalogEmpty()) return;
        Product[] matches = algorithms.searchRange(bst.getRoot(), minimum, maximum);
        displayProducts(matches);
    }

    public void recommendProducts(int budget) {
        if (budget <= 0) {
            System.out.println("Budget must be positive.");
            return;
        }
        if (isCatalogEmpty()) return;
        Product recommendation = algorithms.findClosest(bst.getRoot(), budget);
        if (recommendation == null) {
            System.out.println("No products match the recommendation request.");
            return;
        }
        displayProduct(recommendation);
    }

    public void showCheapest(int k) {
        if (k <= 0) {
            System.out.println("K must be positive.");
            return;
        }
        if (isCatalogEmpty()) return;
        displayProducts(algorithms.topKCheapest(bst.getRoot(), k));
    }

    public void showMostExpensive(int k) {
        if (k <= 0) {
            System.out.println("K must be positive.");
            return;
        }
        if (isCatalogEmpty()) return;
        displayProducts(algorithms.topKExpensive(bst.getRoot(), k));
    }

    public void viewRecentProducts() {
        boolean displayed = false;
        for (int i = 0; i < recent.size(); i++) {
            Product product = hashTable.search(recent.getAt(i));
            if (product != null) {
                displayProduct(product);
                displayed = true;
            }
        }
        if (!displayed) System.out.println("No recently viewed products.");
    }

    private boolean isCatalogEmpty() {
        if (bst.count() == 0) {
            System.out.println("The catalog is empty.");
            return true;
        }
        return false;
    }

    private void displayProducts(Product[] products) {
        if (products == null || products.length == 0) {
            System.out.println("No matching products.");
            return;
        }
        for (Product product : products) displayProduct(product);
    }

    private void displayProduct(Product product) {
        System.out.println(product.getProductId() + " | " + product.getName() + " | "
                + product.getCategory() + " | Price: " + product.getPrice()
                + (product.getStock() == 0 ? " | OUT OF STOCK"
                : " | Stock: " + product.getStock()));
    }
}
