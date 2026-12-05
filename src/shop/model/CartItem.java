package shop.model;

import java.io.Serializable;


public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String productId;
    private final String productName;
    private final double unitPrice; 
    private int quantity;

    public CartItem(String productId, String productName, double unitPrice, int quantity) {
        this.productId = productId; this.productName = productName; this.unitPrice = unitPrice; this.quantity = quantity;
    }

    public CartItem(Product product, int quantity) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.unitPrice = product.getFinalUnitPrice();
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public void addQuantity(int more) { quantity += more; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotal() { return unitPrice * quantity; }
}
