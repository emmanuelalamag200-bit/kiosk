# Syntax Bandits Cafe (Java Swing)

Swing version of the Syntax Bandits Cafe website: hero with a drawn latte, menu with
ordering, order dialog with 12% tax, and receipt.

## Run in NetBeans
1. File > New Project > Java with Ant > Java Application. Name it `SyntaxBanditsCafe`.
   Uncheck "Create Main Class".
2. Right-click Source Packages > New > Java Package > `kiosk`.
3. Copy all 11 `.java` files from `src/kiosk/` into that package.
4. Right-click `Main.java` > Run File (Shift+F6).

Needs JDK 11 or newer.

## Files
Main, CafeFrame (page + ordering), CoffeeArt (drawn latte), RoundButton,
Product / Drink / Pastry, CartItem, Order (abstract) / CustomerOrder, InvalidQuantityException.
