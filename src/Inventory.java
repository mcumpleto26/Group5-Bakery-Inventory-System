import java.io.*;
import java.util.ArrayList;

public class Inventory {
    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<StockTransaction> transactions = new ArrayList<>();
    private int nextSequenceNo = 1;

    // Saves one stock movement or change in the history
    private void recordTransaction(String type, String productId, int qty) {
        transactions.add(new StockTransaction(nextSequenceNo++, type, productId, qty));
    }

    // Recursive search: returns the index of the product, or -1 if not found
    private int findIndexById(String id, int index) {
        if (index >= products.size()) {
            return -1;                          // base case: not found
        }
        if (products.get(index).getId().equalsIgnoreCase(id)) {
            return index;                       // base case: found
        }
        return findIndexById(id, index + 1);    // recursive case: check the next one
    }

    // Case-insensitive lookup; returns null if not found
    public Product findById(String id) {
        if (id == null) {
            return null;
        }
        int index = findIndexById(id.trim(), 0);
        return (index == -1) ? null : products.get(index);
    }

    // Returns false for null or a duplicate ID
    public boolean addProduct(Product p) {
        if (p == null || findById(p.getId()) != null) {
            return false;
        }
        products.add(p);
        recordTransaction("ADD", p.getId(), p.getQuantity());
        return true;
    }

    // Case-insensitive "contains" search on the name
    public ArrayList<Product> searchByName(String keyword) {
        ArrayList<Product> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String needle = keyword.trim().toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(needle)) {
                results.add(p);
            }
        }
        return results;
    }

    // The update methods return false if the product is not found.
    // Invalid values make Product throw IllegalArgumentException, which the menu catches.
    public boolean updateName(String id, String name) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.setName(name);
        recordTransaction("UPDATE", p.getId(), 0);
        return true;
    }

    public boolean updatePrice(String id, double price) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.setUnitPrice(price);
        recordTransaction("UPDATE", p.getId(), 0);
        return true;
    }

    public boolean updateReorderLevel(String id, int level) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.setReorderLevel(level);
        recordTransaction("UPDATE", p.getId(), 0);
        return true;
    }

    // Polymorphic call: Inventory never needs to know the category
    public boolean updateCategoryDetail(String id, String value) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.updateCategoryDetail(value);
        recordTransaction("UPDATE", p.getId(), 0);
        return true;
    }

    // The history keeps the DELETE record after the product is gone
    public boolean deleteProduct(String id) {
        if (id == null) {
            return false;
        }
        int index = findIndexById(id.trim(), 0);
        if (index == -1) {
            return false;
        }
        Product p = products.get(index);
        int leftInStock = p.getQuantity();
        products.remove(index);
        recordTransaction("DELETE", p.getId(), leftInStock);
        return true;
    }

    public boolean stockIn(String id, int qty) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.addStock(qty);
        recordTransaction("STOCK_IN", p.getId(), qty);
        return true;
    }

    public boolean stockOut(String id, int qty) {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        p.removeStock(qty);   // throws IllegalArgumentException if qty is invalid or too large
        recordTransaction("STOCK_OUT", p.getId(), qty);
        return true;
    }

    public boolean isLowStock(String id) {
        Product p = findById(id);
        return p != null && p.isLowStock();
    }

    public ArrayList<Product> getProducts() {
        return new ArrayList<>(products);
    }

    public ArrayList<StockTransaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

       // Team products plus ingredients. BG004, BV005, and IN002 start at or below
    // their reorder level on purpose, so the low-stock alert has something to show.
    public void loadSampleData() {
        addProduct(new BakedGood("BG001", "Cookies", 90, 40, 10, 5));
        addProduct(new BakedGood("BG002", "Chocolate Muffins", 75, 30, 10, 3));
        addProduct(new BakedGood("BG003", "Cinnamon Rolls", 80, 25, 8, 2));
        addProduct(new BakedGood("BG004", "Croissants", 95, 6, 8, 2));

        addProduct(new Beverage("BV001", "Brewed Coffee", 60, 50, 15, 240));
        addProduct(new Beverage("BV002", "Iced Tea", 55, 45, 12, 350));
        addProduct(new Beverage("BV003", "Hot Chocolate", 85, 35, 10, 300));
        addProduct(new Beverage("BV004", "Mango Smoothie", 110, 30, 8, 450));
        addProduct(new Beverage("BV005", "Iced Latte", 95, 9, 11, 400));
        addProduct(new Beverage("BV006", "Orange Juice", 70, 28, 9, 330));

        addProduct(new Ingredient("IN001", "All-Purpose Flour", 48.00, 50, 20, "kg"));
        addProduct(new Ingredient("IN002", "White Sugar", 62.00, 6, 10, "kg"));
        addProduct(new Ingredient("IN003", "Fresh Milk", 95.00, 18, 8, "L"));
    }

    // OPTIONAL FEATURES
    // Checked add/stock-out operations and undo support for recent stock movements
    public void addProductChecked(Product p) throws DuplicateProductIdException {
        if (p == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findById(p.getId()) != null) {
            throw new DuplicateProductIdException("Product ID " + p.getId() + " already exists.");
        }
        products.add(p);
        recordTransaction("ADD", p.getId(), p.getQuantity());
    }

    public boolean stockOutChecked(String id, int qty) throws InsufficientStockException {
        Product p = findById(id);
        if (p == null) {
            return false;
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (qty > p.getQuantity()) {
            throw new InsufficientStockException("Insufficient stock. Available: " + p.getQuantity());
        }
        p.removeStock(qty);
        recordTransaction("STOCK_OUT", p.getId(), qty);
        return true;
    }

    public String undoLastStockMovement() throws InsufficientStockException {
        for (int i = transactions.size() - 1; i >= 0; i--) {
            StockTransaction last = transactions.get(i);
            if ("STOCK_IN".equals(last.getType())) {
                Product p = findById(last.getProductId());
                if (p == null) {
                    throw new IllegalStateException("Product no longer exists.");
                }
                if (last.getQuantity() > p.getQuantity()) {
                    throw new InsufficientStockException("Cannot undo STOCK_IN: current stock is too low.");
                }
                p.removeStock(last.getQuantity());
                recordTransaction("UNDO_IN", p.getId(), last.getQuantity());
                return "Reversed STOCK_IN #" + last.getSequenceNo() + " for " + p.getId() + " (qty " + last.getQuantity() + ").";
            }
            if ("STOCK_OUT".equals(last.getType())) {
                Product p = findById(last.getProductId());
                if (p == null) {
                    throw new IllegalStateException("Product no longer exists.");
                }
                p.addStock(last.getQuantity());
                recordTransaction("UNDO_OUT", p.getId(), last.getQuantity());
                return "Reversed STOCK_OUT #" + last.getSequenceNo() + " for " + p.getId() + " (qty " + last.getQuantity() + ").";
            }
        }
        return "No STOCK_IN or STOCK_OUT transaction available to undo.";
    }

    // CSV file persistence for saving/loading products and transactions plus quoted CSV parsing
    public void saveToFiles(String productsFile, String transactionsFile) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(productsFile))) {
            pw.println("category,id,name,unitPrice,quantity,reorderLevel,detail");
            for (Product p : products) {
                pw.println(p.toCsvRow());
            }
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(transactionsFile))) {
            pw.println("sequenceNo,type,productId,quantity");
            for (StockTransaction t : transactions) {
                pw.println(t.toCsvRow());
            }
        }
    }

    public boolean loadFromFiles(String productsFile, String transactionsFile) throws IOException {
        File pFile = new File(productsFile);
        if (!pFile.exists()) {
            return false;
        }
        ArrayList<Product> loaded = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(pFile))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] c = parseCsvLine(line);
                double price = Double.parseDouble(c[3]);
                int qty = Integer.parseInt(c[4]);
                int reorder = Integer.parseInt(c[5]);
                if ("Baked Good".equals(c[0])) {
                    loaded.add(new BakedGood(c[1], c[2], price, qty, reorder, Integer.parseInt(c[6])));
                } else if ("Beverage".equals(c[0])) {
                    loaded.add(new Beverage(c[1], c[2], price, qty, reorder, Integer.parseInt(c[6])));
                } else if ("Ingredient".equals(c[0])) {
                    loaded.add(new Ingredient(c[1], c[2], price, qty, reorder, c[6]));
                }
            }
        }
        this.products = loaded;
        this.transactions.clear();
        this.nextSequenceNo = 1;
        File tFile = new File(transactionsFile);
        if (tFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(tFile))) {
                String line = br.readLine();
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] c = parseCsvLine(line);
                    int seq = Integer.parseInt(c[0]);
                    transactions.add(new StockTransaction(seq, c[1], c[2], Integer.parseInt(c[3])));
                    if (seq >= nextSequenceNo) {
                        nextSequenceNo = seq + 1;
                    }
                }
            }
        }
        return true;
    }

    private String[] parseCsvLine(String line) {
        ArrayList<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}