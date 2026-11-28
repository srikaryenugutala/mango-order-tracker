import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MangoOrderTracker {
    private static final int LOW_STOCK_THRESHOLD = 5;

    public static void main(String[] args) {
        InventoryFile storage = new InventoryFile(Path.of("inventory.txt"));
        InventoryFile.Inventory inventory;
        try {
            inventory = storage.load();
        } catch (IOException exception) {
            System.err.println("Could not load inventory: " + exception.getMessage());
            return;
        }

        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Mango Order Tracker");
            while (true) {
                System.out.println("\n1. Add stock");
                System.out.println("2. Log an order");
                System.out.println("3. View stock");
                System.out.println("4. Exit");
                System.out.println("5. View orders");

                String choice = readLine(input, "Choose an option: ");
                if (choice == null || choice.equals("4")) {
                    return;
                }

                try {
                    switch (choice) {
                        case "1" -> inventory = addStock(input, storage, inventory);
                        case "2" -> inventory = logOrder(input, storage, inventory);
                        case "3" -> printStock(inventory.stock());
                        case "5" -> printOrders(inventory.orders());
                        default -> System.out.println("Choose an option from 1 to 5.");
                    }
                } catch (IOException exception) {
                    System.err.println("Could not save inventory: " + exception.getMessage());
                }
            }
        }
    }

    private static InventoryFile.Inventory addStock(Scanner input, InventoryFile storage,
                                                     InventoryFile.Inventory inventory) throws IOException {
        int boxes = readBoxCount(input);
        if (boxes == 0) {
            return inventory;
        }
        if (boxes > Integer.MAX_VALUE - inventory.stock()) {
            System.out.println("That would exceed the stock limit.");
            return inventory;
        }

        InventoryFile.Inventory updated = new InventoryFile.Inventory(
                inventory.stock() + boxes, inventory.orders());
        storage.save(updated);
        printStock(updated.stock());
        return updated;
    }

    private static InventoryFile.Inventory logOrder(Scanner input, InventoryFile storage,
                                                     InventoryFile.Inventory inventory) throws IOException {
        int boxes = readBoxCount(input);
        if (boxes == 0) {
            return inventory;
        }
        if (boxes > inventory.stock()) {
            System.out.printf("Order rejected. Only %d boxes are in stock.%n", inventory.stock());
            return inventory;
        }

        String dateInput = readLine(input, "Delivery date (YYYY-MM-DD): ");
        if (dateInput == null) {
            return inventory;
        }

        if (!dateInput.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            System.out.println("Enter a valid delivery date in YYYY-MM-DD format.");
            return inventory;
        }

        LocalDate deliveryDate;
        try {
            deliveryDate = LocalDate.parse(dateInput);
        } catch (DateTimeParseException exception) {
            System.out.println("Enter a valid delivery date in YYYY-MM-DD format.");
            return inventory;
        }

        // Work on a copy so a failed save leaves the current order history unchanged.
        List<InventoryFile.Order> orders = new ArrayList<>(inventory.orders());
        orders.add(new InventoryFile.Order(boxes, deliveryDate));
        InventoryFile.Inventory updated = new InventoryFile.Inventory(inventory.stock() - boxes, orders);
        storage.save(updated);
        System.out.printf("Order logged: %d boxes for delivery on %s.%n", boxes, deliveryDate);
        printStock(updated.stock());
        return updated;
    }

    private static void printOrders(List<InventoryFile.Order> orders) {
        if (orders.isEmpty()) {
            System.out.println("No orders logged yet.");
            return;
        }
        System.out.println("Delivery date | Boxes");
        for (InventoryFile.Order order : orders) {
            System.out.printf("%s | %d%n", order.deliveryDate(), order.boxes());
        }
    }

    private static int readBoxCount(Scanner input) {
        String quantity = readLine(input, "Number of boxes: ");
        if (quantity == null) {
            return 0;
        }
        try {
            int boxes = Integer.parseInt(quantity);
            if (boxes > 0) {
                return boxes;
            }
        } catch (NumberFormatException exception) {
            // Non-numeric input gets the same message as a non-positive quantity.
        }
        System.out.println("Enter a positive whole number of boxes.");
        return 0;
    }

    private static String readLine(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.hasNextLine() ? input.nextLine().trim() : null;
    }

    private static void printStock(int boxesInStock) {
        System.out.printf("Boxes in stock: %d%n", boxesInStock);
        if (boxesInStock <= LOW_STOCK_THRESHOLD) {
            System.out.printf("Low stock: %d boxes or fewer. Consider restocking.%n",
                    LOW_STOCK_THRESHOLD);
        }
    }
}
