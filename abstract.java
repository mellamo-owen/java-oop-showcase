import java.util.*;

abstract class Entity<T> {
    private T id;
    public Entity(T id) { this.id = id; }
    public T getId() { return id; }
}

class Product extends Entity<Long> {
    private final String name;
    private final double price;
    public Product(Long id, String name, double price) {
        super(id); this.name = name; this.price = price;
    }
    public String getName() { return name; }
    public double getPrice() { return price; }
    @Override public String toString() { return name + " ($" + price + ")"; }
}

// Generic repository: reusable CRUD abstraction
class Repository<T extends Entity<ID>, ID> {
    private final Map<ID, T> store = new HashMap<>();

    public void save(T entity) { store.put(entity.getId(), entity); }

    public Optional<T> findById(ID id) { return Optional.ofNullable(store.get(id)); }

    public List<T> findAll() { return new ArrayList<>(store.values()); }

    public boolean delete(ID id) { return store.remove(id) != null; }
}

public class GenericDemo {
    public static void main(String[] args) {
        Repository<Product, Long> repo = new Repository<>();
        repo.save(new Product(1L, "Laptop", 1299.99));
        repo.save(new Product(2L, "Mouse", 29.99));
        repo.save(new Product(3L, "Keyboard", 89.99));

        System.out.println("All products:");
        repo.findAll().forEach(System.out::println);

        repo.findById(2L).ifPresentOrElse(
                p -> System.out.println("Found: " + p),
                () -> System.out.println("Not found")
        );

        repo.delete(1L);
        System.out.println("After delete, count = " + repo.findAll().size());
    }
}