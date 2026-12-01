import java.util.*;

//Handles checkout, stock deduction, and customer order history.
public class OrderService {
    private final List<Order> allOrders = new ArrayList<Order>();

    /**
     * Simulated payment checkout for coursework.
     * In a real system, payment must be confirmed by a payment provider first.
     */
    public Order checkout(User user, List<Product> products, List<Integer> quantities) {
        if (user == null) throw new IllegalArgumentException("Customer is required.");
        if (products == null || quantities == null || products.isEmpty()
                || products.size() != quantities.size()) {
            throw new IllegalArgumentException("Cart items and quantities are invalid.");
        }

        List<OrderItem> items = new ArrayList<OrderItem>();
        double total = 0.0;

        // Validate every item before changing any stock.
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            int quantity = quantities.get(i);
            if (product == null || quantity <= 0 || quantity > product.getStock()) {
                throw new IllegalArgumentException("Invalid quantity or insufficient stock.");
            }
            items.add(new OrderItem(product, quantity));
            total += product.getPrice() * quantity;
        }

        // Simulated payment is successful; deduct inventory only after validation.
        for (int i = 0; i < products.size(); i++) {
            products.get(i).reduceStock(quantities.get(i));
        }

        Order order = new Order("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                user.getId(), items, total);
        allOrders.add(order);
        user.addOrder(order);
        return order;
    }

    public List<Order> getAllOrders() {
        return new ArrayList<Order>(allOrders);
    }
}
