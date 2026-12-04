package shop.model;

public class GroceryProduct extends Product {
    private static final long serialVersionUID = 1L;
    private String expiryDate;

    public GroceryProduct(String id, String name, double price, int quantity, String expiryDate) {
        super(id, name, price, quantity);
        this.expiryDate = expiryDate;
    }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    @Override public String getCategory() { return "Grocery"; }
    @Override public String getDetails() { return "Expiry: " + expiryDate; }
    @Override public double getTaxRate() { return 0.0; }
    @Override public double getDiscountRate() { return 0.05; } 
}
