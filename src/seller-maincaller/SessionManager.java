import java.util.HashMap;
import java.util.Map;

/**
 * HashMap-based session store.
 * Average lookup, insertion, and removal are O(1).
 */
public class SessionManager {
    private final Map<String, User> activeSessions = new HashMap<String, User>();

    public void login(User user) {
        if (user == null) throw new IllegalArgumentException("User is required.");
        activeSessions.put(user.getId(), user);
    }

    public User getUser(String userId) {
        return activeSessions.get(userId);
    }

    public boolean isLoggedIn(String userId) {
        return activeSessions.containsKey(userId);
    }

    public void logout(String userId) {
        activeSessions.remove(userId);
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }
}
