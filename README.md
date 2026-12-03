# ☕ Syntax Bandits Cafe

> *Coffee, brewed with care. Order right here, no waiting in line.*

## Project Overview

**Syntax Bandits Cafe** is a Java Swing desktop kiosk application that works like a cafe landing page and an online ordering system in one. Customers can browse the menu, customize their drinks and pastries, review their order with tax already computed, and place it to receive an order number. No account needed.

---

## Project Features

- 🏠 **Landing page** with a hero section, "How we brew" guide, and "Visit" section, plus smooth scroll navigation.
- 📋 **Menu by category** (Drinks and Pastries) using tab buttons.
- 🎛️ **Customizable items**
  - Drinks: choose a size (Small / Medium / Large) and a flavor (e.g. Caramel, Vanilla, Hazelnut).
  - Pastries: choose a serving style (As is / Warm).
  - Quantity stepper (1 to 20) on every item.
- 🛒 **Order cart dialog** where customers can change quantities, remove items, and see the live subtotal.
- 💸 **Automatic computation** of subtotal, 12% tax, and total.
- 🧾 **Receipt and order number** (e.g. `A-0042`) after placing an order.
- 🔔 **Toast notifications** when an item is added.
- 🚫 **Input validation** through a custom `InvalidQuantityException`.
- 🔁 **Start new order** flow after checkout.

### Default Menu

| Item | Category | Price |
|---|---|---|
| Caramel Macchiato | Drink | P135 / P150 / P165 |
| Iced Americano | Drink | P110 / P130 |
| Matcha Latte | Drink | P145 / P160 / P175 |
| Butter Croissant | Pastry | P85 |
| Blueberry Muffin | Pastry | P95 |
| Chocolate Chip Cookie | Pastry | P70 |

---

## OOP Principles Applied

### 🔒 Encapsulation
Class data is kept private and accessed through getters and methods. For example, `CustomerOrder` hides its list of items and exposes methods like `addItem()`, `removeItem()`, `calculateSubtotal()`, `calculateTax()`, and `calculateTotal()`. `Drink` exposes its sizes, prices, and flavors through `getSizeNames()` and `getFlavors()`. In `CafeFrame`, the customer's temporary choices are stored in a private inner class `Pick`.

### 🧬 Inheritance
`Drink` and `Pastry` both extend the base `Product` class, so they inherit shared attributes and behavior such as the product name and category. Custom UI components also inherit from Swing classes: `CafeFrame extends JFrame`, `RoundPanel` and `Section` extend `JPanel`, and `IconDot` extends `JComponent`.

### 🎭 Polymorphism
The menu is a single `Product[]` array that holds both `Drink` and `Pastry` objects. Methods such as `getUnitPrice()`, `getDescription()`, and `getCategory()` are called on a `Product` reference and behave differently depending on the actual object (drink prices depend on size, pastries have a fixed price). `CartItem` also treats every product the same way regardless of its type.

### 🎨 Abstraction
`Product` defines what every menu item must be able to do, without exposing how each type does it. The GUI only needs to call `p.getUnitPrice(size)` or `order.calculateTotal()` and doesn't need to know how the computation is done. Order logic (`CustomerOrder`, `CartItem`) is also separated from the UI (`CafeFrame`).

---

## Project Structure

```
SyntaxBanditsCafe/
├── src/
│   └── kiosk/
│       ├── CafeFrame.java                 # Main GUI (landing page + ordering + cart)
│       ├── Product.java                   # Base class for menu items
│       ├── Drink.java                     # Drink with sizes and flavors
│       ├── Pastry.java                    # Pastry with fixed price
│       ├── CartItem.java                  # One line item in an order
│       ├── CustomerOrder.java             # The order: items, subtotal, tax, receipt
│       ├── InvalidQuantityException.java  # Custom exception
│       └── Main.java                      # Entry point
├── screenshots/
└── README.md
```

### UML Class Diagram

```mermaid
classDiagram
    class Product {
        <<abstract>>
        -String name
        +getName() String
        +getCategory() String
        +getUnitPrice(size) double
        +getDescription(size, warm) String
    }
    class Drink {
        -String[] sizeNames
        -String[] sizeCodes
        -double[] prices
        -String[] flavors
        +getSizeNames() String[]
        +getFlavors() String[]
    }
    class Pastry {
        -double price
    }
    class CartItem {
        -Product product
        -String size
        -String flavor
        -boolean warm
        -int quantity
        +getSubtotal() double
        +updateQuantity(delta)
    }
    class CustomerOrder {
        -String orderId
        -double taxRate
        -List~CartItem~ items
        +addItem(CartItem)
        +removeItem(index)
        +calculateSubtotal() double
        +calculateTax() double
        +calculateTotal() double
        +printReceipt() String
    }
    class InvalidQuantityException
    class CafeFrame {
        -Product[] MENU
        -CustomerOrder order
    }

    Product <|-- Drink
    Product <|-- Pastry
    CartItem --> Product
    CustomerOrder "1" o-- "*" CartItem
    CafeFrame --> CustomerOrder
    CafeFrame --> Product
    CafeFrame ..> InvalidQuantityException
```

---

## How to Run the Program

### Requirements
- Java Development Kit (JDK) 11 or higher

### Using the command line
```bash
# 1. Clone the repository
git clone <your-repo-url>
cd SyntaxBanditsCafe

# 2. Compile
javac -d out src/kiosk/*.java

# 3. Run
java -cp out kiosk.Main
```

### Using an IDE (NetBeans / IntelliJ / Eclipse)
1. Open the project folder.
2. Make sure the `kiosk` package is inside the source folder.
3. Run `Main.java` (or the class that launches `CafeFrame`).

---

## Sample Screenshots / Output / Highlights

| Landing Page | Menu / Order Here |
|---|---|
| ![Landing](screenshots/landing.png) | ![Menu](screenshots/menu.png) |

| Cart / Your Order | Order Placed + Receipt |
|---|---|
| ![Cart](screenshots/cart.png) | ![Receipt](screenshots/receipt.png) |

**Sample receipt output**
```
Order No: A-0042
----------------------------
2 x Caramel Macchiato (M)   P300.00
1 x Butter Croissant        P 85.00
----------------------------
Subtotal                    P385.00
Tax (12%)                   P 46.20
TOTAL                       P431.20
```

---

## Thank You!

Thank you for checking out **Syntax Bandits Cafe**! We hope you enjoy the project as much as we enjoyed building it. ☕💚

---

## Team Members

| Name | Role |
|---|---|
| _Member 1_ | _e.g. Lead Developer / GUI_ |
| _Member 2_ | _e.g. Order Logic_ |
| _Member 3_ | _e.g. Documentation / UML_ |
| _Member 4_ | _e.g. Testing_ |

---

## Acknowledgment

We would like to thank our instructor, **_[Instructor's Name]_**, for the guidance throughout this course, and our classmates, families, and friends for their support. Special thanks to the Java and Swing documentation for being our go-to reference while building this project.
