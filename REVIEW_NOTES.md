# Closed Review Notes

Items previously tracked as pending have been implemented or are covered by `tests/ProjectIntegrationTests.java`.

- **Member 1:** BST node and price/ID ordering, exact-price search, traversals, safe empty-tree operations, and all deletion shapes.
- **Member 4:** Cart quantity validation, duplicate-line merging, stock limits, and overflow-safe quantity updates.
- **Member 5:** Immutable checkout snapshots and a capacity-five circular FIFO queue with wraparound.
- **Member 2:** Empty-tree behavior, duplicate prices, inclusive price-range boundaries, budget tie-breaking, and out-of-stock recommendation display.
- **Member 3:** Collision handling, lookup, deletion, empty-table display, fixed capacity, and shared `Product` references.
- **Member 6:** Successful ID lookup pushes onto recent history; recent history displays current product details and skips deleted products.
- **Member 7:** Shared product references, monotonic product IDs, price reindexing, and removal restrictions for cart/pending orders.
- **Member 8:** Successful checkout, empty cart, missing product, insufficient stock, full queue, unchanged failure state, checkout-time price snapshots, order ID sequence, and stock reduction exactly once.
- **Member 9:** Admin and customer menus call the shared services through `Store`.
- **Member 10:** Product and order lifecycle checks, queue restrictions, and project integration.
