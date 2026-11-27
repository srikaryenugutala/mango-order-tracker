# Mango Order Tracker

A Java terminal program for tracking mango orders, delivery dates, and boxes in stock.

## The Problem

During mango season, orders for Sri Fruits N Fun can come in through texts, calls, and spreadsheets. That makes it hard to tell how many boxes are still available and when orders are due. This tracker keeps the stock count and delivery dates in one place. Each order reduces the available stock as soon as it is logged.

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

The tracker starts with zero boxes on a fresh clone and creates `inventory.txt` after the first successful change. Launch it from the same directory to reopen that inventory.

### Example

Add 20 boxes, then log an order for 4 boxes. The menu is shown between actions.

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

## Roadmap

- [x] Add stock and record orders with delivery dates.
- [x] Save stock and order history between runs.
- [x] Add a low-stock warning at five boxes or fewer (Schedule feature).
- [ ] Add a weekly summary of orders and boxes sold.

## Demo

Walkthrough video pending.
