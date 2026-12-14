import java.util.ArrayList;
import java.util.List;

// ABSTRACTION: abstract base class
abstract class LibraryItem {
    private final String id;          // ENCAPSULATION: private fields
    private String title;
    private boolean available = true;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    // POLYMORPHISM: abstract method overridden by subclasses
    public abstract String getType();
    public abstract double lateFeePerDay();

    @Override
    public String toString() {
        return String.format("[%s] %s (id=%s) available=%s",
                getType(), title, id, available);
    }
}

class Book extends LibraryItem {
    private final int pages;
    public Book(String id, String title, int pages) {
        super(id, title);
        this.pages = pages;
    }
    @Override public String getType() { return "Book"; }
    @Override public double lateFeePerDay() { return 0.50; }
    public int getPages() { return pages; }
}

class DVD extends LibraryItem {
    private final int minutes;
    public DVD(String id, String title, int minutes) {
        super(id, title);
        this.minutes = minutes;
    }
    @Override public String getType() { return "DVD"; }
    @Override public double lateFeePerDay() { return 1.50; }
    public int getMinutes() { return minutes; }
}

class Magazine extends LibraryItem {
    public Magazine(String id, String title) { super(id, title); }
    @Override public String getType() { return "Magazine"; }
    @Override public double lateFeePerDay() { return 0.25; }
}

// Composition: Library HAS-A collection of items
class Library {
    private final List<LibraryItem> items = new ArrayList<>();

    public void add(LibraryItem item) { items.add(item); }

    public LibraryItem findById(String id) {
        return items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
    }

    public void checkout(String id) {
        LibraryItem item = findById(id);
        if (!item.isAvailable()) throw new IllegalStateException("Already checked out");
        item.setAvailable(false);
        System.out.println("Checked out: " + item.getTitle());
    }

    public void returnItem(String id, int daysLate) {
        LibraryItem item = findById(id);
        item.setAvailable(true);
        // POLYMORPHISM in action: lateFeePerDay resolves at runtime
        double fee = item.lateFeePerDay() * daysLate;
        System.out.printf("Returned '%s' — late fee: $%.2f%n", item.getTitle(), fee);
    }

    public void report() {
        System.out.println("\n--- Library Report ---");
        items.forEach(System.out::println);
        double totalLateRate = items.stream()
                .mapToDouble(LibraryItem::lateFeePerDay)
                .sum();
        System.out.printf("Sum of daily late fees across catalog: $%.2f%n", totalLateRate);
    }
}

public class LibraryDemo {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.add(new Book("B1", "Effective Java", 416));
        lib.add(new DVD("D1", "Inception", 148));
        lib.add(new Magazine("M1", "National Geographic"));

        lib.report();
        lib.checkout("B1");
        lib.returnItem("B1", 3);
        lib.returnItem("D1", 2);
        lib.report();
    }
}