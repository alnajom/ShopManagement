package shop.model;

public class ElectronicsProduct extends Product {
    private static final long serialVersionUID = 1L;
    private int warrantyMonths;

    public ElectronicsProduct(String id, String name, double price, int quantity, int warrantyMonths) {
        super(id, name, price, quantity);
        this.warrantyMonths = warrantyMonths;
    }

    public int getWarrantyMonths() { return warrantyMonths; }
    public void setWarrantyMonths(int warrantyMonths) { this.warrantyMonths = warrantyMonths; }

    @Override public String getCategory() { return "Electronics"; }
    @Override public String getDetails() { return "Warranty: " + warrantyMonths + " months"; }
    @Override public double getTaxRate() { return 0.15; }
    @Override public double getDiscountRate() { return 0.0; }
}
