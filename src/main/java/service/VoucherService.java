package service;

import java.sql.SQLException;
import java.util.List;
import db.DatabaseManager;
import model.Voucher;

public class VoucherService {

    public List<Voucher> getAllVouchers() {
        return DatabaseManager.loadAllVouchers();
    }

    public List<Voucher> getActiveVouchers() {
        return DatabaseManager.loadActiveVouchers();
    }

    public Voucher findByCode(String code) {
        return DatabaseManager.findVoucherByCode(code);
    }

    public void saveVoucher(Voucher voucher) throws SQLException {
        DatabaseManager.saveVoucher(voucher);
    }

    public void toggleActive(String code, boolean active) throws SQLException {
        DatabaseManager.toggleVoucherActive(code, active);
    }

    public void deleteVoucher(String code) throws SQLException {
        DatabaseManager.deleteVoucher(code);
    }
}