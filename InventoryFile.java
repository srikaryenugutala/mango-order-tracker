import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

final class InventoryFile {
    record Order(int boxes, LocalDate deliveryDate) {}
    record Inventory(int stock, List<Order> orders) {}

    private final Path file;

    InventoryFile(Path file) {
        this.file = file.toAbsolutePath();
    }

    Inventory load() throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (NoSuchFileException exception) {
            return new Inventory(0, List.of());
        }
        // Treat an empty file as damaged so the next stock update can't silently overwrite it.
        if (lines.isEmpty()) {
            throw new IOException("The inventory file is empty.");
        }

        try {
            int stock = Integer.parseInt(lines.get(0));
            if (stock < 0) {
                throw new IOException("Saved stock cannot be negative.");
            }
            List<Order> orders = new ArrayList<>();
            for (String line : lines.subList(1, lines.size())) {
                String[] fields = line.split(",", -1);
                if (fields.length != 2) {
                    throw new IOException("A saved order must contain a quantity and a delivery date.");
                }
                int boxes = Integer.parseInt(fields[0]);
                if (boxes <= 0) {
                    throw new IOException("A saved order must contain a positive quantity.");
                }
                orders.add(new Order(boxes, LocalDate.parse(fields[1])));
            }
            return new Inventory(stock, orders);
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw new IOException("The inventory file contains an invalid quantity or date.", exception);
        }
    }

    void save(Inventory inventory) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(Integer.toString(inventory.stock()));
        for (Order order : inventory.orders()) {
            lines.add(order.boxes() + "," + order.deliveryDate());
        }

        // Write beside the existing file so we can replace it in one move after the write succeeds.
        Path temporaryFile = Files.createTempFile(file.getParent(), "inventory-", ".tmp");
        try {
            Files.write(temporaryFile, lines);
            Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
