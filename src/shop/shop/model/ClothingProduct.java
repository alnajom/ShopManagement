package shop.model;

public class ClothingProduct extends Product {
    private static final long serialVersionUID = 1L;
    private String size;

    public ClothingProduct(String id, String name, double price, int quantity, String size) {
        super(id, name, price, quantity);
        this.size = size;
    }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    @Override public String getCategory() { return "Clothing"; }
    @Override public String getDetails() { return "Size: " + size; }
    @Override public double getTaxRate() { return 0.05; }
    @Override public double getDiscountRate() { return 0.10; }
}
