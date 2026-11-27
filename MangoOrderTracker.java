import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class MangoOrderTracker {
    public static void main(String[] args) {
        int boxesInStock = 0;

        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Mango Order Tracker");
            while (true) {
                System.out.println("\n1. Add stock");
                System.out.println("2. Log an order");
                System.out.println("3. View stock");
                System.out.println("4. Exit");

                String choice = readLine(input, "Choose an option: ");
                if (choice == null || choice.equals("4")) {
                    return;
                }

                switch (choice) {
                    case "1" -> {
                        int boxes = readBoxCount(input);
                        if (boxes > Integer.MAX_VALUE - boxesInStock) {
                            System.out.println("That would exceed the stock limit.");
                        } else if (boxes > 0) {
                            boxesInStock += boxes;
                            printStock(boxesInStock);
                        }
                    }
                    case "2" -> boxesInStock = logOrder(input, boxesInStock);
                    case "3" -> printStock(boxesInStock);
                    default -> System.out.println("Choose an option from 1 to 4.");
                }
            }
        }
    }

    private static int logOrder(Scanner input, int boxesInStock) {
        int boxes = readBoxCount(input);
        if (boxes == 0) {
            return boxesInStock;
        }
        if (boxes > boxesInStock) {
            System.out.printf("Order rejected. Only %d boxes are in stock.%n", boxesInStock);
            return boxesInStock;
        }

        String dateInput = readLine(input, "Delivery date (YYYY-MM-DD): ");
        if (dateInput == null) {
            return boxesInStock;
        }

        try {
            LocalDate deliveryDate = LocalDate.parse(dateInput);
            System.out.printf("Order logged: %d boxes for delivery on %s.%n", boxes, deliveryDate);
            int boxesRemaining = boxesInStock - boxes;
            printStock(boxesRemaining);
            return boxesRemaining;
        } catch (DateTimeParseException exception) {
            System.out.println("Enter a valid delivery date in YYYY-MM-DD format.");
            return boxesInStock;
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
    }
}
