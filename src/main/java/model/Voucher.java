package model;

public class Voucher {
    private final String code;
    private final String description;
    private final String discountType;
    private final double discountValue;
    private final double minSpend;
    private final double maxDiscount;
    private final int usageLimit;
    private final int usedCount;
    private final String applicableCategory;
    private boolean active;

    public Voucher(String code, String description, String discountType, double discountValue,
                   double minSpend, double maxDiscount, int usageLimit, int usedCount,
                   String applicableCategory, boolean active) {
        this.code = code.trim().toUpperCase();
        this.description = description != null ? description.trim() : "";
        this.discountType = "PERCENT".equalsIgnoreCase(discountType) ? "PERCENT" : "FIXED";
        this.discountValue = discountValue;
        this.minSpend = minSpend;
        this.maxDiscount = maxDiscount;
        this.usageLimit = usageLimit;
        this.usedCount = usedCount;
        this.applicableCategory = (applicableCategory == null || applicableCategory.trim().isEmpty())
                ? "ALL" : applicableCategory.trim();
        this.active = active;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }
    public String getDiscountType() { return discountType; }
    public double getDiscountValue() { return discountValue; }
    public double getMinSpend() { return minSpend; }
    public double getMaxDiscount() { return maxDiscount; }
    public int getUsageLimit() { return usageLimit; }
    public int getUsedCount() { return usedCount; }
    public String getApplicableCategory() { return applicableCategory; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isAvailable() {
        return active && usedCount < usageLimit;
    }

    public double calculateDiscount(double eligibleSubtotal) {
        if (!isAvailable() || eligibleSubtotal < minSpend) {
            return 0.0;
        }
        double discount = "PERCENT".equals(discountType)
                ? eligibleSubtotal * (discountValue / 100.0)
                : discountValue;
        if (maxDiscount > 0 && discount > maxDiscount) {
            discount = maxDiscount;
        }
        return Math.min(discount, eligibleSubtotal);
    }

    @Override
    public String toString() {
        String val = "PERCENT".equals(discountType)
                ? String.format("%.0f%% OFF", discountValue)
                : String.format("PHP %.2f OFF", discountValue);
        return code + " - " + val + " (Min: PHP " + String.format("%.0f", minSpend) + ")";
    }
}