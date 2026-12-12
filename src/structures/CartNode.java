package structures;

import models.CartItem;

public class CartNode {

    CartItem data;
    CartNode next;

    public CartNode(CartItem data) {
        this.data = data;
        this.next = null;
    }

    public CartItem getItem() {
        return data;
    }

    public CartNode getNext() {
        return next;
    }
}
