# Shop Management System (Java Swing)

OOP lab project: a desktop GUI app to manage products, sell items, and view sales reports.

## How to run

Requires JDK 17 or newer (`javac -version` to check).

From inside this folder:

    mkdir out
    javac -d out $(find src -name "*.java")      # Linux / macOS
    java -cp out shop.Main

On Windows (Command Prompt):

    mkdir out
    dir /s /b src\*.java > sources.txt
    javac -d out @sources.txt
    java -cp out shop.Main

Or open the folder in IntelliJ IDEA / Eclipse / VS Code, mark `src` as the source folder, and run `shop.Main`.

Data is saved to `shop.dat` (File > Save, or automatically when you close the window).
Delete `shop.dat` to reset to the sample products.

## Features

- Products tab: add, search, restock, delete (Grocery, Electronics, Clothing)
- Sell tab: cart, stock checking, customer name, receipt on checkout
- Reports tab: total revenue, inventory value, low-stock warning, receipt history
- Save / load using file serialization

## OOP concepts used (for your report / viva)

| Concept | Where |
|---|---|
| Abstraction | `Product` is abstract with abstract methods `getCategory()`, `getDetails()`, `getTaxRate()` |
| Inheritance | `GroceryProduct`, `ElectronicsProduct`, `ClothingProduct` extend `Product` |
| Polymorphism | `getFinalUnitPrice()` calls each subclass's own tax and discount; the GUI treats every item as a `Product` |
| Interface | `Discountable` (implemented by `Product`, defined per subclass) |
| Encapsulation | Private fields with getters/setters in all model classes |
| Custom exceptions | `ShopException`, `OutOfStockException`, `ProductNotFoundException` |
| Composition | `Shop` has products and sales; `Sale` has `CartItem`s |
| Collections | `LinkedHashMap`, `ArrayList` |
| File I/O | `Serializable` + `ObjectOutputStream` in `Shop.save()` / `Shop.load()` |
| Separation of concerns | `model` (data), `service` (logic), `gui` (Swing), `exception` |

## Pricing rules

| Category | Discount | Tax |
|---|---|---|
| Grocery | 5% | 0% |
| Electronics | 0% | 15% |
| Clothing | 10% | 5% |

Final unit price = (price - discount) + tax.
