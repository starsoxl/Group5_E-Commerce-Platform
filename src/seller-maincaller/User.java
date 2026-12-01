import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Customer account with an order history. */
public class User {
    private final String id;
    private String name;
    private String email;
    private final List<Order> orderHistory = new ArrayList<Order>();

    public User(String id, String name, String email) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("User ID is required.");
        this.id = id.trim();
        updateProfile(name, email);
    }

    public void updateProfile(String name, String email) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required.");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("A valid email is required.");
        this.name = name.trim();
        this.email = email.trim();
    }

    public void addOrder(Order order) {
        if (order != null) orderHistory.add(order);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }
}
