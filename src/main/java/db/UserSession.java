package db;

import java.util.HashMap;
import java.util.Map;

import model.Account;

public class UserSession {
    // Non-static HashMap storing active session state
    private final Map<String, Account> activeAccounts = new HashMap<>();
    private final Map<String, ShippidieDAO.UserRecord> activeRecords = new HashMap<>();
    private static final String ACTIVE_KEY = "CURRENT_USER";

    public double PHP_PER_USD = 58.0;

    public void login(Account account) {
        if (account == null) return;
        activeAccounts.put(ACTIVE_KEY, account);
        activeAccounts.put(account.getUserId(), account);

        ShippidieDAO.INSTANCE.registerInMemoryUser(
                account.getUserId(), account.getFullName(), account.getEmail(), account.getRole());
        ShippidieDAO.UserRecord record = ShippidieDAO.INSTANCE.getUserByEmail(account.getEmail());
        if (record != null) {
            activeRecords.put(ACTIVE_KEY, record);
        }
    }

    public void login(ShippidieDAO.UserRecord record) {
        if (record == null) return;
        activeRecords.put(ACTIVE_KEY, record);
        String formattedId = (record.userIdStr != null && !record.userIdStr.isEmpty())
                ? record.userIdStr
                : "USR-00" + record.userId;
        Account acc = DatabaseManager.loadAccountById(formattedId);
        if (acc == null) {
            acc = new Account(formattedId, record.fullName, record.email, record.role, record.phone, "");
        }
        activeAccounts.put(ACTIVE_KEY, acc);
        activeAccounts.put(acc.getUserId(), acc);
    }

    public Account getCurrentAccount() {
        return activeAccounts.get(ACTIVE_KEY);
    }

    public ShippidieDAO.UserRecord getCurrentUser() {
        return activeRecords.get(ACTIVE_KEY);
    }

    public int getUserId() {
        ShippidieDAO.UserRecord rec = activeRecords.get(ACTIVE_KEY);
        if (rec != null && rec.userId > 0) return rec.userId;
        Account acc = activeAccounts.get(ACTIVE_KEY);
        if (acc != null) {
            try { return Integer.parseInt(acc.getUserId().replaceAll("[^0-9]", "")); }
            catch (NumberFormatException ignored) { }
        }
        return 0;
    }

    public String getUserIdString() {
        Account acc = activeAccounts.get(ACTIVE_KEY);
        return acc != null ? acc.getUserId() : "";
    }

    public boolean isLoggedIn() {
        return activeAccounts.containsKey(ACTIVE_KEY) || activeRecords.containsKey(ACTIVE_KEY);
    }

    public void logout() {
        activeAccounts.clear();
        activeRecords.clear();
    }
}