# Smart E-Commerce System

Java console application for a manually implemented e-commerce data-structures project.

## Source layout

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

The console entry point creates a shared `core.Store` and passes its services to the admin and customer menus. The store starts empty. The project uses arrays and linked nodes for its required data structures.

## Build and run checks

Compile the application and its integration checks, then run the checks:

```sh
javac -d out $(find src tests -name '*.java' -print)
java -ea -cp out ProjectIntegrationTests
```
