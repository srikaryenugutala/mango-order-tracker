# Mango Order Tracker

A Java terminal program for tracking mango orders, delivery dates, and boxes in stock.

## The Problem

Sri Fruits N Fun takes mango orders by text and phone and tracks them in spreadsheets. The tracker keeps available stock and delivery dates together. Logging an order deducts its boxes from stock.

## How It Works

`MangoOrderTracker.java` runs the menu and checks the quantity and delivery date before recording an order. `InventoryFile.java` loads the stock and order history when the program opens and saves both after a successful change. The tracker displays a low-stock warning when five boxes or fewer remain.

![System diagram showing the terminal menu passing inventory changes to InventoryFile, which reads and writes inventory.txt](docs/system-diagram.svg)

## Tech Stack

- Java 17 or later, using the standard library for terminal input, dates, and file storage
- A local text file named `inventory.txt` in the directory where you run the program
- Git and GitHub for version control

## Setup and Run

1. Install a JDK version 17 or later and Git. Check that `java -version` and `javac -version` both run in your terminal.
2. Clone the repository and enter its directory.

   ```sh
   git clone https://github.com/srikaryenugutala/mango-order-tracker.git
   cd mango-order-tracker
   ```

3. Compile and start the tracker.

   ```sh
   javac MangoOrderTracker.java InventoryFile.java
   java MangoOrderTracker
   ```

The first run starts with zero boxes. The tracker creates `inventory.txt` when you add stock. Run the program from the same directory each time to load the same inventory.

### Example

Add 20 boxes, then log an order for 4 boxes. Enter delivery dates as `YYYY-MM-DD`. The menu is shown between actions.

```text
Choose an option: 1
Number of boxes: 20
Boxes in stock: 20

Choose an option: 2
Number of boxes: 4
Delivery date (YYYY-MM-DD): 2026-12-01
Order logged: 4 boxes for delivery on 2026-12-01.
Boxes in stock: 16
```

Select **4. Exit**, then run `java MangoOrderTracker` again. Select **3. View stock** to see 16 boxes and **5. View orders** to see the order.

```text
Choose an option: 5
Delivery date | Boxes
2026-12-01 | 4
```

### Try the low-stock warning

Continuing from 16 boxes, select **2. Log an order** and enter **11** boxes with a delivery date of `2026-12-02`. The tracker displays:

```text
Boxes in stock: 5
Low stock: 5 boxes or fewer. Consider restocking.
```

Add one box to bring stock back to six and clear the warning.

## Roadmap

- [x] Add stock and record orders with delivery dates.
- [x] Save stock and order history between runs.
- [x] Add a low-stock warning at five boxes or fewer (Schedule feature).
- [ ] Add a weekly summary of orders and boxes sold.

## Demo

[Watch the Mango Order Tracker walkthrough](https://youtu.be/-QqMCnac_2I)
