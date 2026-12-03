import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// Menu skeleton and console input validation helpers for Member 3
public class InventoryApp {
    private Scanner scanner = new Scanner(System.in);
    private Inventory inventory = new Inventory();
    private static final String PRODUCTS_FILE = "products_data.csv";
    private static final String TRANSACTIONS_FILE = "transactions_data.csv";

    public static void main(String[] args) {
        InventoryApp app = new InventoryApp();
        app.run();
    }

    private void run() {
        loadData();
        int choice;
        do {
            printMenu();
            choice = readInt("Choose an option: ");
            try {
                handleChoice(choice);
            } catch (IllegalArgumentException e) {
                // Product throws this for bad values, such as a negative price
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);
    }

    // Bonus: loads the saved CSV files, or the sample data if they are missing
    private void loadData() {
        try {
            if (!inventory.loadFromFiles(PRODUCTS_FILE, TRANSACTIONS_FILE)) {
                inventory.loadSampleData();
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Load warning: " + e.getMessage() + ". Loading sample data.");
            inventory.loadSampleData();
        }
    }

    // Bonus: saves products and transactions to CSV files when the program exits
    private void saveData() {
        try {
            inventory.saveToFiles(PRODUCTS_FILE, TRANSACTIONS_FILE);
            System.out.println("Data saved.");
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1: addProduct(); break;
            case 2: viewAllProducts(); break;
            case 3: searchProduct(); break;
            case 4: updateProduct(); break;
            case 5: deleteProduct(); break;
            case 6: stockIn(); break;
            case 7: stockOut(); break;
            case 8: showLowStock(); break;
            case 9: sortProducts(); break;
            case 10: showSummary(); break;
            case 11: showHistory(); break;
            case 12: undoLastTransaction(); break;
            case 13: exportSummaryReport(); break;
            case 0: saveData(); System.out.println("Goodbye!"); break;
            default: System.out.println("Choose a number from 0 to 13."); break;
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== BAKERY & CAFE INVENTORY =====");
        System.out.println("1. Add product");
        System.out.println("2. View all products");
        System.out.println("3. Search product");
        System.out.println("4. Update product");
        System.out.println("5. Delete product");
        System.out.println("6. Stock in");
        System.out.println("7. Stock out");
        System.out.println("8. Low-stock alerts");
        System.out.println("9. Sort products");
        System.out.println("10. Summary report");
        System.out.println("11. Transaction history");
        System.out.println("12. Undo last stock transaction");
        System.out.println("13. Export summary report");
        System.out.println("0. Exit");
    }

    // Reads a whole number safely using nextLine() to avoid scanner skip issues
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Reads a decimal number safely
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // Ensures non-empty trimmed text input
    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    // Reads Y or N confirmation case-insensitively
    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }
    private void printHeader() {
        System.out.printf("%-8s %-20s %-12s %10s %6s %s%n",
                "ID", "Name", "Category", "Price", "Qty", "Details");
        System.out.println("------------------------------------------------------------------------");
    }

    private void printRow(Product p) {
        System.out.printf("%-8s %-20s %-12s %10.2f %6d %s%n",
                truncate(p.getId(), 8), truncate(p.getName(), 20),
                truncate(p.getCategory(), 12), p.getUnitPrice(),
                p.getQuantity(), p.getCategoryDetails());
    }

    // Keeps long text from pushing the other columns out of line
    private String truncate(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 3) + "...";
    }

    // Menu option 2: shows every product in a table
    private void viewAllProducts() {
        ArrayList<Product> items = inventory.getProducts();
        if (items.isEmpty()) {
            System.out.println("No products in inventory.");
            return;
        }
        printHeader();
        for (Product p : items) {
            printRow(p);
        }
    }

    // Menu option 1: adds a new baked good, beverage, or ingredient
    private void addProduct() {
        System.out.println("--- Add product ---");
        System.out.println("1. Baked Good");
        System.out.println("2. Beverage");
        System.out.println("3. Ingredient");
        int type;
        while (true) {
            type = readInt("Choose a category (1-3): ");
            if (type >= 1 && type <= 3) {
                break;
            }
            System.out.println("Please choose 1, 2, or 3.");
        }

        String id = readNonEmpty("Enter ID: ");
        String name = readNonEmpty("Enter name: ");
        double price = readDouble("Enter unit price: ");
        int quantity = readInt("Enter starting quantity: ");
        int reorderLevel = readInt("Enter reorder level: ");

        try {
            Product p;
            if (type == 1) {
                int shelfLife = readInt("Enter shelf life in days: ");
                p = new BakedGood(id, name, price, quantity, reorderLevel, shelfLife);
            } else if (type == 2) {
                int sizeMl = readInt("Enter size in ml: ");
                p = new Beverage(id, name, price, quantity, reorderLevel, sizeMl);
            } else {
                String unit = readNonEmpty("Enter unit (for example kg or L): ");
                p = new Ingredient(id, name, price, quantity, reorderLevel, unit);
            }

            inventory.addProductChecked(p);
            System.out.println("Product added successfully.");
        } catch (DuplicateProductIdException e) {
            System.out.println("Could not add product: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add product: " + e.getMessage());
        }
    }

    // Menu option 3: search by exact ID or by part of the name
    private void searchProduct() {
        System.out.println("1. Search by ID");
        System.out.println("2. Search by name");
        int choice = readInt("Choose: ");
        if (choice == 1) {
            Product p = inventory.findById(readNonEmpty("Enter ID: "));
            if (p == null) {
                System.out.println("No product found with that ID.");
                return;
            }
            printHeader();
            printRow(p);
        } else if (choice == 2) {
            ArrayList<Product> matches =
                    inventory.searchByName(readNonEmpty("Enter name or part of a name: "));
            if (matches.isEmpty()) {
                System.out.println("No product matches that name.");
                return;
            }
            printHeader();
            for (Product p : matches) {
                printRow(p);
            }
        } else {
            System.out.println("Choose 1 or 2.");
        }
    }

    // Menu option 4: changes one field of an existing product
    private void updateProduct() {
        String id = readNonEmpty("Enter the ID of the product to update: ");
        Product p = inventory.findById(id);
        if (p == null) {
            System.out.println("No product found with ID " + id + ".");
            return;
        }

        printHeader();
        printRow(p);
        System.out.println();
        System.out.println("1. Name");
        System.out.println("2. Unit price");
        System.out.println("3. Reorder level");
        System.out.println("4. " + p.getCategory() + " detail");
        System.out.println("0. Cancel");
        int field = readInt("What do you want to update? ");

        try {
            switch (field) {
                case 1:
                    inventory.updateName(id, readNonEmpty("Enter new name: "));
                    break;
                case 2:
                    inventory.updatePrice(id, readDouble("Enter new unit price: "));
                    break;
                case 3:
                    inventory.updateReorderLevel(id, readInt("Enter new reorder level: "));
                    break;
                case 4:
                    inventory.updateCategoryDetail(id, readNonEmpty(p.getDetailPrompt()));
                    break;
                case 0:
                    System.out.println("Update cancelled.");
                    return;
                default:
                    System.out.println("Choose a number from 0 to 4.");
                    return;
            }
            System.out.println("Product updated successfully.");
            printHeader();
            printRow(p);
        } catch (NumberFormatException e) {
            System.out.println("Update failed: please enter a valid whole number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    // Menu option 5: removes a product after confirmation
    private void deleteProduct() {
        String id = readNonEmpty("Enter the ID of the product to delete: ");
        Product p = inventory.findById(id);
        if (p == null) {
            System.out.println("No product found with ID " + id + ".");
            return;
        }

        printHeader();
        printRow(p);
        if (readYesNo("Delete this product? (Y/N): ")) {
            inventory.deleteProduct(id);
            System.out.println("Product deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // Menu option 6: adds stock to an existing product
    private void stockIn() {
        String id = readNonEmpty("Enter product ID: ");
        Product p = inventory.findById(id);
        if (p == null) {
            System.out.println("No product found with that ID.");
            return;
        }
        int qty = readInt("Quantity to add: ");
        inventory.stockIn(id, qty);
        System.out.println("Stock updated. New quantity: " + p.getQuantity());
    }

    // Menu option 7: removes stock and warns when it falls to the reorder level
    private void stockOut() {
        String id = readNonEmpty("Enter product ID: ");
        Product p = inventory.findById(id);
        if (p == null) {
            System.out.println("No product found with that ID.");
            return;
        }
        int qty = readInt("Quantity to remove: ");
        try {
            inventory.stockOutChecked(id, qty);
        } catch (InsufficientStockException e) {
            System.out.println("Stock out failed: " + e.getMessage());
            return;
        }
        System.out.println("Stock updated. New quantity: " + p.getQuantity());
        if (inventory.isLowStock(id)) {
            System.out.println("WARNING: " + p.getName()
                    + " is at or below its reorder level (" + p.getReorderLevel() + ").");
        }
    }

    // Menu option 8: lists every product at or below its reorder level
    private void showLowStock() {
        InventoryReport report = new InventoryReport(inventory.getProducts());
        ArrayList<Product> low = report.getLowStockProducts();
        if (low.isEmpty()) {
            System.out.println("No products are low on stock.");
            return;
        }
        printHeader();
        for (Product p : low) {
            printRow(p);
        }
    }

    // Menu option 9: shows a sorted copy; the stored order does not change
    private void sortProducts() {
        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Quantity");
        int fieldChoice = readInt("Sort by: ");
        String field;
        if (fieldChoice == 1) {
            field = "name";
        } else if (fieldChoice == 2) {
            field = "price";
        } else if (fieldChoice == 3) {
            field = "quantity";
        } else {
            System.out.println("Choose 1, 2, or 3.");
            return;
        }
        boolean ascending = readYesNo("Ascending? (Y = ascending, N = descending): ");
        InventoryReport report = new InventoryReport(inventory.getProducts());
        printHeader();
        for (Product p : report.sortBy(field, ascending)) {
            printRow(p);
        }
    }

    // Menu option 12 (bonus): reverses the most recent stock in or stock out
    private void undoLastTransaction() {
        try {
            System.out.println(inventory.undoLastStockMovement());
        } catch (InsufficientStockException | IllegalStateException e) {
            System.out.println("Undo failed: " + e.getMessage());
        }
    }

    // Menu option 13 (bonus): writes the summary report to summary_report.txt
    private void exportSummaryReport() {
        try {
            InventoryReport report = new InventoryReport(inventory.getProducts());
            report.exportSummaryToFile("summary_report.txt");
            System.out.println("Summary report exported to summary_report.txt.");
        } catch (IOException e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    // Menu option 10: prints the summary report
    private void showSummary() {
        InventoryReport report = new InventoryReport(inventory.getProducts());
        System.out.println(report.buildSummary());
    }

    // Menu option 11: prints every stock movement in order
    private void showHistory() {
        ArrayList<StockTransaction> history = inventory.getTransactions();
        if (history.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.printf("%-6s %-10s %-8s %8s%n", "No.", "Type", "Product", "Qty");
        for (StockTransaction t : history) {
            System.out.printf("%-6d %-10s %-8s %8d%n",
                    t.getSequenceNo(), t.getType(), t.getProductId(), t.getQuantity());
        }
    }
}