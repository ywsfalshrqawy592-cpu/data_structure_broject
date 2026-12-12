package structures;

public class StackNode {
    int productId;
    StackNode next;

    public StackNode(int productId) {
        this.productId = productId;
        this.next = null;
    }
}
