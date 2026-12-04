package shop.model;

import java.io.Serializable;

public abstract class Product implements Serializable, Discountable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private double price;
    private int quantity;

    protected Product(String id, String name, double price, int quantity){
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public abstract String getCategory();
    public abstract String getDetails();
    public abstract double getTaxRate();


    public double getFinalUnitPrice(){
        double discounted = price - price * getDiscountRate();
        return discounted + discounted * getTaxRate();
    }

    public void reduceStock(int amount){
        quantity -= amount;
    }

    public void addStock(int amount){
        quantity += amount;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return id + " - " + name + " (" + getCategory() + ")";
    }
}

