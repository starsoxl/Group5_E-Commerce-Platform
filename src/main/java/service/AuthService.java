package service;

import java.sql.SQLException;
import db.DatabaseManager;
import gui.seller.Seller;
import model.Account;

public class AuthService {

    public Account login(String emailOrUsername, String password) throws SQLException {
        return DatabaseManager.authenticateUser(emailOrUsername, password);
    }

    public Account registerBuyer(String fullName, String username, String email,
                                 String phone, String password) throws SQLException {
        return DatabaseManager.registerUser(fullName, username, email, phone, password, "BUYER");
    }

    public Seller upgradeToSeller(String userId, String storeName, String ownerName,
                                  String email, String phone, String address) throws SQLException {
        return DatabaseManager.upgradeUserToSeller(userId, storeName, ownerName, email, phone, address);
    }

    public Seller findSellerProfile(Account account) {
        return DatabaseManager.loadSellerByUser(account);
    }
}