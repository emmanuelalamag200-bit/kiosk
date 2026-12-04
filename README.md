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
Data is kept `private` and is only accessed through methods and getters. The GUI never touches the order's internal list directly. It calls methods like `addItem()` and `calculateTotal()` instead.

```java
// CafeFrame.java: private state
private CustomerOrder order;
private boolean placed = false;
private String placedReceipt = "";
private String placedId = "";

// Accessing data only through methods/getters
order.addItem(new CartItem(p, k.size, k.flavor, k.warm, k.qty));
String receipt = order.printReceipt();
double total = order.calculateTotal();

String[] sizes = d.getSizeNames();     // Drink exposes data through a getter
int qty = item.getQuantity();          // CartItem exposes data through a getter
```

### 🧬 Inheritance
`Drink` and `Pastry` inherit from the `Product` class, and the GUI classes inherit from Swing classes.

```java
// Menu items inherit from Product
public class Drink extends Product { ... }
public class Pastry extends Product { ... }

// GUI classes inherit from Swing
public class CafeFrame extends JFrame { ... }
private static class RoundPanel extends JPanel { ... }
private static class Section extends JPanel { ... }
private static class IconDot extends JComponent { ... }
```

### 🎭 Polymorphism
The menu is one `Product[]` array that holds both `Drink` and `Pastry` objects. The same method calls work on every item, and each subclass responds in its own way.

```java
private static final Product[] MENU = {
    new Drink("Caramel Macchiato",
            new String[]{"Small", "Medium", "Large"}, new String[]{"S", "M", "L"},
            new double[]{135, 150, 165}, new String[]{"Caramel", "Vanilla", "Hazelnut"}),
    new Drink("Iced Americano", ... ),
    new Pastry("Butter Croissant", 85),
    new Pastry("Blueberry Muffin", 95)
};

// The same calls work for any Product (Drink or Pastry)
for (Product p : MENU) {
    if (p.getCategory().equals(category)) {
        menuGrid.add(productCard(p));
    }
}

double unit = p.getUnitPrice(k.size);                 // price depends on the actual type
String text = p.getDescription(k.size, k.warm);       // description depends on the actual type
```

### 🎨 Abstraction
`Product` defines what every menu item must be able to do, while hiding how each type does it. The GUI only needs to know *what* to call, not *how* the price is computed.

```java
// Product.java: abstract base class
public abstract class Product {
    private final String name;

    public Product(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public abstract String getCategory();
    public abstract double getUnitPrice(String size);
    public abstract String getDescription(String size, boolean warm);
}
```

```java
// The GUI uses the abstraction without knowing the details
order.calculateSubtotal();   // how items are summed is hidden
order.calculateTax();        // how the 12% tax is applied is hidden
order.calculateTotal();      // the final computation is hidden
```

---

## Project Structure

```
SyntaxBanditsCafe/
├── src/
│   └── kiosk/
│       ├── CafeFrame.java                 # Main GUI (landing page + ordering + cart)
│       ├── Product.java                   # Abstract base class for menu items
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
| ![Landing](<img width="1447" height="782" alt="Screenshot 2026-12-04 165716" src="https://github.com/user-attachments/assets/3361d8e0-ba36-489b-b6e7-4b67aca014a2" />
) | ![Menu](<img width="1887" height="878" alt="Screenshot 2026-12-04 165739" src="https://github.com/user-attachments/assets/730edbf8-cc84-47bb-9038-baedadfde058" />
<img width="1892" height="800" alt="Screenshot 2026-12-04 165748" src="https://github.com/user-attachments/assets/76f3d097-ee47-4d8a-b3fb-f95de6475b8b" />
) |

| Cart / Your Order | Order Placed + Receipt |
|---|---|
| ![Cart](<img width="527" height="740" alt="Screenshot 2026-12-04 170005" src="https://github.com/user-attachments/assets/fb20a289-3992-4937-9991-07e4bb621ebe" />
) | ![Receipt](<img width="553" height="722" alt="Screenshot 2026-12-04 170045" src="https://github.com/user-attachments/assets/62c43f41-c0d4-446a-8491-67862ea6218c" />
) |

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

| Member | Assigned Task |
|---|---|
| De Castro, Dustyn Gaverielle B. | Programming |
| Aclan, Kenneth D. | Quality Assurance |
| Alamag, Emmanuel C. | Designer |
| Ramos, Kim Charlie R. | Programming |

---

## Acknowledgment

We would like to thank our instructor, Ms. FATIMA MARIE P. AGDON for the guidance throughout this course, and our classmates, families, and friends for their support. Special thanks to the Java and Swing documentation for being our go-to reference while building this project.
