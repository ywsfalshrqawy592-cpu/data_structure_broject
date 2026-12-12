package structures;

import models.Product;

/** Chaining node that keeps the shared Product reference. */
final class HashNode {
    final Product product;
    HashNode next;

    HashNode(Product product) {
        this.product = product;
    }
}
