import java.util.ArrayList;
import java.util.HashMap; 
import java.io.FileWriter;
import  java.io.IOException;
import java.io.PrintWriter;
// Generates inventory totals, low-stock lists, sorted lists, and summary reports.
public class InventoryReport {
// Stores the products included in the report.
private ArrayList<Product> products;

// Receives the product list from Inventory and stores it for report calculations.
public InventoryReport(ArrayList<Product> products) {
this.products = products;
}


// Finds and returns products whose quantity is at or below the reorder level.
public ArrayList<Product> getLowStockProducts() {
ArrayList<Product> low = new ArrayList<>();
for (Product p : products) {
if (p.isLowStock()) {
low.add(p);
}
}
return low;
}

// Adds the quantity of every product to calculate the total number of units.
public int getTotalUnits() {
int total = 0;
for (Product p : products) {
total += p.getQuantity();
}
return total;
}

// Recursively adds the inventory value of each product starting at the given index.
private double computeTotalValue(int index) {
if (index == products.size()) {
return 0;
}
return products.get(index).getInventoryValue() + computeTotalValue(index + 1);
}

// Starts the recursive calculation from the first product in the list.
public double getTotalValue() {
return computeTotalValue(0);
}

// Creates a sorted copy of the products without changing the original list.
public ArrayList<Product> sortBy(String field, boolean ascending) {
ArrayList<Product> sorted = new ArrayList<>(products);
for (int i = 0; i < sorted.size() - 1; i++) {
int best = i;
for (int j = i + 1; j < sorted.size(); j++) {
int cmp = compare(sorted.get(j), sorted.get(best), field);
if ((ascending && cmp < 0) || (!ascending && cmp > 0)) {
best = j;
}
}
Product temp = sorted.get(i);
sorted.set(i, sorted.get(best));
sorted.set(best, temp);
}
return sorted;
}

// Compares two products by name, price, or quantity depending on the field.
private int compare(Product a, Product b, String field) {
if (field.equals("name")) {
return a.getName().compareToIgnoreCase(b.getName());
}
if (field.equals("price")) {
return Double.compare(a.getUnitPrice(), b.getUnitPrice());
}
return Integer.compare(a.getQuantity(), b.getQuantity());
}

// Builds a formatted summary containing totals, category totals, and low-stock products.
public String buildSummary() {
    HashMap<String, Integer> countByCategory = new HashMap<>();
    HashMap<String, Double> valueByCategory = new HashMap<String, Double>();
    for (Product p : products) {
        String cat = p.getCategory();
        countByCategory.put(cat, countByCategory.getOrDefault(cat, 0) + 1);
        valueByCategory.put(cat, valueByCategory.getOrDefault(cat, 0.0) + p.getInventoryValue());
    }
    StringBuilder sb = new StringBuilder();
    sb.append("===== SUMMARY REPORT =====\n");
    sb.append("Total products: ").append(products.size()).append("\n");
    sb.append("Total units: ").append(getTotalUnits()).append("\n");
    sb.append(String.format("Total inventory value: PHP %.2f%n", getTotalValue()));
    sb.append("\nBy category:\n");
    for (String cat : countByCategory.keySet()) {
        sb.append(String.format("  %-12s %3d product(s)  PHP %.2f%n",cat, countByCategory.get(cat), valueByCategory.get(cat)));
    }
    sb.append("\nLow-stock products:\n");
    ArrayList<Product> low = getLowStockProducts();
    if (low.isEmpty()) {
        sb.append("  None\n");
    }
    for (Product p : low) {
        sb.append("  " + p.getId() + " " + p.getName() + " (qty " + p.getQuantity() + ", reorder level " + p.getReorderLevel() + ")\n");
    }
    return sb.toString();
}


public void exportSummaryToFile(String fileName) throws IOException {
    try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
        pw.print(buildSummary());
    }
}
}