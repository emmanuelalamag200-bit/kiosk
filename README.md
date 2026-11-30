# ☕ Cafe Kiosk

A Java-based self-service kiosk desktop application built with Swing for **OOP 101** (Batangas State University).  
Demonstrates core Object-Oriented Programming concepts through a realistic café ordering experience.

---

## 📸 Features

| Feature | Description |
|---|---|
| Drink menu | 8 drinks with Small / Medium / Large size selection and automatic price adjustment |
| Pastry menu | 6 pastries with optional "warm it up" toggle |
| Live cart | Add, remove, and review items instantly |
| Totals | Subtotal + 12% VAT computed in real time |
| Digital receipt | On-screen receipt with order ID and timestamp |
| Exception handling | Graceful validation on invalid quantity input |

---

## 🏗️ OOP Concepts Applied

| Concept | Where |
|---|---|
| **Classes & Objects** | `Product`, `Drink`, `Pastry`, `CartItem`, `CustomerOrder` |
| **Inheritance** | `Drink` and `Pastry` both extend `Product` |
| **Polymorphism** | `getDescription()` and `calculateTotal()` overridden per subclass |
| **Abstraction** | `Product` is an abstract class enforcing the interface |
| **Encapsulation** | Private fields with public getters/setters throughout |
| **Exception Handling** | `InvalidQuantityException` catches bad input gracefully |
| **Arrays** | Fixed arrays in `MenuData` store the core menu |

---

## 📁 Project Structure

```
CafeKiosk/
├── src/
│   └── cafekiosk/
│       ├── Main.java                   ← Entry point
│       ├── CafeKioskFrame.java         ← Main Swing GUI
│       ├── Product.java                ← Abstract base class
│       ├── Drink.java                  ← Drink subclass (size customization)
│       ├── Pastry.java                 ← Pastry subclass (warm toggle)
│       ├── CartItem.java               ← Line item in the cart
│       ├── CustomerOrder.java          ← Session backend (totals, receipt)
│       ├── MenuData.java               ← Static menu data (arrays)
│       └── InvalidQuantityException.java ← Custom exception
├── .gitignore
└── README.md
```

---

## 🚀 How to Run

### Option A — Command Line (javac)

```bash
# 1. Clone the repo
git clone https://github.com/YOUR_USERNAME/CafeKiosk.git
cd CafeKiosk

# 2. Compile all source files
javac -d out src/cafekiosk/*.java

# 3. Run
java -cp out cafekiosk.Main
```

### Option B — NetBeans

1. Open NetBeans → **File → Open Project**
2. Select the `CafeKiosk` folder
3. Set `cafekiosk.Main` as the main class
4. Press **F6** to run

### Option C — IntelliJ IDEA

1. **File → Open** → select `CafeKiosk`
2. Mark `src/` as the Sources Root
3. Run `cafekiosk.Main`

---

## 👥 Team — Syntax Bandits (IT2106)

| Member | Role |
|---|---|
| De Castro, Dustyn Gaverielle B. | Programming |
| Aclan, Kenneth D. | Quality Assurance |
| Alamag, Emmanuel C. | Designer |
| Ramos, Kim Charlie R. | Programming |

---

## ⚠️ Limitations

- No physical receipt printing (on-screen only)
- In-person ordering only — no online/delivery
- No online payment or e-wallet support
- No real-time inventory database
- Academic / demonstration purposes only

---

## 📋 Requirements

- Java 17 or later (uses `instanceof` pattern matching)
- No external libraries — standard JDK only
