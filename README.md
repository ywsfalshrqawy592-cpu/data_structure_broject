# Smart E-Commerce System

Java console application for a manually implemented e-commerce data-structures project.

## Planned source layout

```text
src/
├── models/       # Shared Product, cart, and order models
├── structures/   # BST, hash table, cart, queue, and recent-history stack
├── services/     # Inventory, customer, and checkout logic
├── ui/           # Admin menu, customer menu, and dashboard
├── core/         # Store composition and shared application state
└── Main.java     # Application entry point (coordinate with UI owner)
```

See the team's task distribution document for ownership, method contracts, and project rules. Keep data structures manual; do not use Java collection classes for the required structures.

## Current status

The `src/Member9/` directory contains the current UI contribution. It is still a UI scaffold: menu actions print integration placeholders and are not wired to application services yet. The target package layout above is initialized for the team's implementation and integration work.
