package shop.service;

import shop.exception.OutOfStockException;
import shop.exception.ProductNotFoundException;
import shop.exception.ShopException;
import shop.model.*;

import java.io.*;
import java.util.*;

/**
 * Core business logic: holds the inventory and sales history.
 * The GUI only talks to this class, so logic and interface stay separate.
 */
public class Shop implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Product> products = new LinkedHashMap<>();
    private final List<Sale> sales = new ArrayList<>();
    private int nextSaleNo = 1;

    // ---------------- products ----------------
    public void addProduct(Product p) throws ShopException {
        if (products.containsKey(p.getId()))
            throw new ShopException("A product with ID " + p.getId() + " already exists.");
        if (p.getPrice() < 0 || p.getQuantity() < 0)
            throw new ShopException("Price and quantity cannot be negative.");
        products.put(p.getId(), p);
    }

    public void removeProduct(String id) throws ProductNotFoundException {
        if (products.remove(id) == null) throw new ProductNotFoundException(id);
    }

    public Product getProduct(String id) throws ProductNotFoundException {
        Product p = products.get(id);
        if (p == null) throw new ProductNotFoundException(id);
        return p;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public List<Product> searchProducts(String keyword) {
        String k = keyword.toLowerCase().trim();
        List<Product> result = new ArrayList<>();
        for (Product p : products.values()) {
            if (p.getName().toLowerCase().contains(k)
                    || p.getId().toLowerCase().contains(k)
                    || p.getCategory().toLowerCase().contains(k)) {
                result.add(p);
            }
        }
        return result;
    }

    public void restock(String id, int amount) throws ShopException {
        if (amount <= 0) throw new ShopException("Restock amount must be positive.");
        getProduct(id).addStock(amount);
    }

    public List<Product> getLowStock(int threshold) {
        List<Product> low = new ArrayList<>();
        for (Product p : products.values()) if (p.getQuantity() <= threshold) low.add(p);
        return low;
    }

    // ---------------- selling ----------------
    /** Checks stock, adds to cart list (does not change stock yet). */
    public void addToCart(List<CartItem> cart, String productId, int qty) throws ShopException {
        if (qty <= 0) throw new ShopException("Quantity must be at least 1.");
        Product p = getProduct(productId);
        int alreadyInCart = 0;
        for (CartItem c : cart) if (c.getProductId().equals(productId)) alreadyInCart = c.getQuantity();
        if (alreadyInCart + qty > p.getQuantity())
            throw new OutOfStockException(p.getName(), p.getQuantity() - alreadyInCart, qty);
        for (CartItem c : cart) {
            if (c.getProductId().equals(productId)) { c.addQuantity(qty); return; }
        }
        cart.add(new CartItem(p, qty));
    }

    /** Completes the sale: reduces stock and records the receipt. */
    public Sale checkout(String customerName, List<CartItem> cart) throws ShopException {
        if (cart.isEmpty()) throw new ShopException("Cart is empty.");
        // verify again before touching stock
        for (CartItem c : cart) {
            Product p = getProduct(c.getProductId());
            if (c.getQuantity() > p.getQuantity())
                throw new OutOfStockException(p.getName(), p.getQuantity(), c.getQuantity());
        }
        for (CartItem c : cart) getProduct(c.getProductId()).reduceStock(c.getQuantity());
        String name = customerName == null || customerName.isBlank() ? "Walk-in customer" : customerName.trim();
        Sale sale = new Sale(nextSaleNo++, name, cart);
        sales.add(sale);
        return sale;
    }

    // ---------------- reports ----------------
    public List<Sale> getSales() { return new ArrayList<>(sales); }

    public double getTotalRevenue() {
        double t = 0;
        for (Sale s : sales) t += s.getTotal();
        return t;
    }

    public double getInventoryValue() {
        double t = 0;
        for (Product p : products.values()) t += p.getPrice() * p.getQuantity();
        return t;
    }

    // ---------------- file storage (serialization) ----------------
    public void save(File file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(this);
        }
    }

    public static Shop load(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Shop) in.readObject();
        }
    }


    public static Shop withSampleData() {
        Shop s = new Shop();
        try {
            s.addProduct(new GroceryProduct("G001", "Rice 5kg", 450, 40, "2027-06-30"));
            s.addProduct(new GroceryProduct("G002", "Milk 1L", 90, 8, "2026-12-20"));
            s.addProduct(new ElectronicsProduct("E001", "USB Cable", 250, 25, 6));
            s.addProduct(new ElectronicsProduct("E002", "Power Bank", 1800, 4, 12));
            s.addProduct(new ClothingProduct("C001", "T-Shirt", 600, 30, "M"));
            s.addProduct(new ClothingProduct("C002", "Jeans", 1500, 12, "32"));
        } catch (ShopException ignored) { }
        return s;
    }
}
