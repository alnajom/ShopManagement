package shop.service;

import shop.exception.OutOfStockException;
import shop.exception.ProductNotFoundException;
import shop.exception.ShopException;
import shop.model.*;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.io.ObjectInputStream;
import java.io.FileInputStream;
import java.sql.*;
import java.util.*;

/** Application service and SQLite persistence boundary. */
public class Shop implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<String, Product> products = new LinkedHashMap<>();
    private final List<Sale> sales = new ArrayList<>();
    private int nextSaleNo = 1;

    public void addProduct(Product p) throws ShopException {
        validateProduct(p);
        if (products.containsKey(p.getId())) throw new ShopException("A product with ID " + p.getId() + " already exists.");
        products.put(p.getId(), p);
    }

    public void updateProduct(String id, Product updated) throws ShopException {
        if (!products.containsKey(id)) throw new ProductNotFoundException(id);
        if (!id.equals(updated.getId())) throw new ShopException("Product ID cannot be changed.");
        validateProduct(updated);
        products.put(id, updated);
    }

    private void validateProduct(Product p) throws ShopException {
        if (p == null) throw new ShopException("Product is required.");
        if (p.getId() == null || p.getId().isBlank() || p.getName() == null || p.getName().isBlank())
            throw new ShopException("Product ID and name are required.");
        if (!Double.isFinite(p.getPrice()) || p.getPrice() < 0 || p.getQuantity() < 0)
            throw new ShopException("Price and quantity must be valid and cannot be negative.");
    }

    public void removeProduct(String id) throws ProductNotFoundException {
        if (products.remove(id) == null) throw new ProductNotFoundException(id);
    }
    public Product getProduct(String id) throws ProductNotFoundException {
        Product p = products.get(id); if (p == null) throw new ProductNotFoundException(id); return p;
    }
    public List<Product> getAllProducts() { return new ArrayList<>(products.values()); }
    public List<Product> searchProducts(String keyword) {
        String k = keyword == null ? "" : keyword.toLowerCase(Locale.ROOT).trim();
        List<Product> result = new ArrayList<>();
        for (Product p : products.values()) if (p.getName().toLowerCase(Locale.ROOT).contains(k)
                || p.getId().toLowerCase(Locale.ROOT).contains(k) || p.getCategory().toLowerCase(Locale.ROOT).contains(k)) result.add(p);
        return result;
    }
    public void restock(String id, int amount) throws ShopException {
        if (amount <= 0) throw new ShopException("Restock amount must be positive.");
        Product p = getProduct(id); p.addStock(amount);
    }
    public List<Product> getLowStock(int threshold) {
        List<Product> low = new ArrayList<>(); for (Product p : products.values()) if (p.getQuantity() <= threshold) low.add(p); return low;
    }

    public void addToCart(List<CartItem> cart, String productId, int qty) throws ShopException {
        if (qty <= 0) throw new ShopException("Quantity must be at least 1.");
        Product p = getProduct(productId); int already = 0;
        for (CartItem c : cart) if (c.getProductId().equals(productId)) already += c.getQuantity();
        if (already + qty > p.getQuantity()) throw new OutOfStockException(p.getName(), p.getQuantity() - already, qty);
        for (CartItem c : cart) if (c.getProductId().equals(productId)) { c.addQuantity(qty); return; }
        cart.add(new CartItem(p, qty));
    }
    public void setCartQuantity(List<CartItem> cart, int index, int qty) throws ShopException {
        if (index < 0 || index >= cart.size()) throw new ShopException("Select a cart item first.");
        if (qty <= 0) throw new ShopException("Quantity must be at least 1.");
        CartItem item = cart.get(index); Product p = getProduct(item.getProductId());
        if (qty > p.getQuantity()) throw new OutOfStockException(p.getName(), p.getQuantity(), qty);
        item.setQuantity(qty);
    }
    public void removeCartItem(List<CartItem> cart, int index) throws ShopException {
        if (index < 0 || index >= cart.size()) throw new ShopException("Select a cart item first.");
        cart.remove(index);
    }
    public Sale checkout(String customerName, List<CartItem> cart) throws ShopException { return checkout(customerName, cart, "Cash"); }
    public Sale checkout(String customerName, List<CartItem> cart, String paymentMethod) throws ShopException {
        if (cart.isEmpty()) throw new ShopException("Cart is empty.");
        for (CartItem c : cart) { Product p = getProduct(c.getProductId()); if (c.getQuantity() > p.getQuantity()) throw new OutOfStockException(p.getName(), p.getQuantity(), c.getQuantity()); }
        for (CartItem c : cart) getProduct(c.getProductId()).reduceStock(c.getQuantity());
        String name = customerName == null || customerName.isBlank() ? "Walk-in customer" : customerName.trim();
        Sale sale = new Sale(nextSaleNo++, name, cart, paymentMethod == null ? "Cash" : paymentMethod);
        sales.add(sale); return sale;
    }
    public List<Sale> getSales() { return new ArrayList<>(sales); }
    public double getTotalRevenue() { double t=0; for (Sale s:sales) t+=s.getTotal(); return t; }
    public double getInventoryValue() { double t=0; for(Product p:products.values()) t+=p.getPrice()*p.getQuantity(); return t; }
    public int getProductCount() { return products.size(); }
    public int getUnitsInStock() { int n=0; for(Product p:products.values()) n+=p.getQuantity(); return n; }
    public double getTodayRevenue() {
        String today = java.time.LocalDate.now().toString(); double total=0;
        for(Sale s:sales) if(s.getDateTime().startsWith(today)) total+=s.getTotal(); return total;
    }

    /** Saves a consistent snapshot to a SQLite database. */
    public void save(File file) throws IOException {
        try {
            File absolute = file.getAbsoluteFile(); File parent = absolute.getParentFile(); if(parent!=null) parent.mkdirs();
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + absolute)) {
                try (Statement st=c.createStatement()) {
                    st.execute("PRAGMA foreign_keys=ON");
                    st.execute("CREATE TABLE IF NOT EXISTS products(id TEXT PRIMARY KEY,name TEXT NOT NULL,category TEXT NOT NULL,price REAL NOT NULL,quantity INTEGER NOT NULL,detail TEXT NOT NULL)");
                    st.execute("CREATE TABLE IF NOT EXISTS sales(sale_no INTEGER PRIMARY KEY,customer TEXT NOT NULL,date_time TEXT NOT NULL,payment_method TEXT NOT NULL)");
                    st.execute("CREATE TABLE IF NOT EXISTS sale_items(id INTEGER PRIMARY KEY AUTOINCREMENT,sale_no INTEGER NOT NULL,product_id TEXT NOT NULL,product_name TEXT NOT NULL,unit_price REAL NOT NULL,quantity INTEGER NOT NULL,FOREIGN KEY(sale_no) REFERENCES sales(sale_no) ON DELETE CASCADE)");
                }
                c.setAutoCommit(false);
                try (Statement st=c.createStatement()) { st.executeUpdate("DELETE FROM sale_items"); st.executeUpdate("DELETE FROM sales"); st.executeUpdate("DELETE FROM products"); }
                try (PreparedStatement ps=c.prepareStatement("INSERT INTO products VALUES(?,?,?,?,?,?)")) {
                    for(Product p:products.values()) { ps.setString(1,p.getId()); ps.setString(2,p.getName()); ps.setString(3,p.getCategory()); ps.setDouble(4,p.getPrice()); ps.setInt(5,p.getQuantity());
                        String detail = p instanceof GroceryProduct ? ((GroceryProduct)p).getExpiryDate() : p instanceof ElectronicsProduct ? Integer.toString(((ElectronicsProduct)p).getWarrantyMonths()) : ((ClothingProduct)p).getSize();
                        ps.setString(6,detail); ps.addBatch(); } ps.executeBatch();
                }
                try (PreparedStatement salePs=c.prepareStatement("INSERT INTO sales VALUES(?,?,?,?)"); PreparedStatement itemPs=c.prepareStatement("INSERT INTO sale_items(sale_no,product_id,product_name,unit_price,quantity) VALUES(?,?,?,?,?)")) {
                    for(Sale s:sales) { salePs.setInt(1,s.getSaleNo()); salePs.setString(2,s.getCustomerName()); salePs.setString(3,s.getDateTime()); salePs.setString(4,s.getPaymentMethod()); salePs.addBatch();
                        for(CartItem i:s.getItems()) { itemPs.setInt(1,s.getSaleNo()); itemPs.setString(2,i.getProductId()); itemPs.setString(3,i.getProductName()); itemPs.setDouble(4,i.getUnitPrice()); itemPs.setInt(5,i.getQuantity()); itemPs.addBatch(); } }
                    salePs.executeBatch(); itemPs.executeBatch();
                }
                c.commit();
            }
        } catch (SQLException e) { throw new IOException("SQLite save failed: " + e.getMessage(), e); }
    }

    /** One-time import helper for data files created by the original serialization-based version. */
    public static Shop loadLegacy(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object value = in.readObject();
            if (!(value instanceof Shop)) throw new IOException("Legacy file does not contain a Shop instance.");
            return (Shop)value;
        }
    }

    public static Shop load(File file) throws IOException {
        Shop shop=new Shop();
        try (Connection c=DriverManager.getConnection("jdbc:sqlite:"+file.getAbsolutePath())) {
            try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT id,name,category,price,quantity,detail FROM products ORDER BY rowid")) {
                while(rs.next()) { String id=rs.getString(1),name=rs.getString(2),cat=rs.getString(3),detail=rs.getString(6); double price=rs.getDouble(4); int qty=rs.getInt(5); Product p;
                    switch(cat) { case "Grocery": p=new GroceryProduct(id,name,price,qty,detail); break; case "Electronics": p=new ElectronicsProduct(id,name,price,qty,Integer.parseInt(detail)); break; default: p=new ClothingProduct(id,name,price,qty,detail); }
                    shop.products.put(id,p); }
            }
            Map<Integer,Sale> loaded=new LinkedHashMap<>();
            try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT sale_no,customer,date_time,payment_method FROM sales ORDER BY sale_no")) {
                while(rs.next()) { Sale s=new Sale(rs.getInt(1),rs.getString(2),new ArrayList<>(),rs.getString(3),rs.getString(4)); loaded.put(s.getSaleNo(),s); shop.nextSaleNo=Math.max(shop.nextSaleNo,s.getSaleNo()+1); }
            }
            try (Statement st=c.createStatement(); ResultSet rs=st.executeQuery("SELECT sale_no,product_id,product_name,unit_price,quantity FROM sale_items ORDER BY id")) {
                while(rs.next()) { Sale s=loaded.get(rs.getInt(1)); if(s!=null) s.addItem(new CartItem(rs.getString(2),rs.getString(3),rs.getDouble(4),rs.getInt(5))); }
            }
            shop.sales.addAll(loaded.values());
        } catch (SQLException e) { throw new IOException("SQLite load failed: " + e.getMessage(),e); }
        return shop;
    }

    public static Shop withSampleData() {
        Shop s=new Shop(); try { s.addProduct(new GroceryProduct("G001","Rice 5kg",450,40,"2027-06-30")); s.addProduct(new GroceryProduct("G002","Milk 1L",90,8,"2026-12-20")); s.addProduct(new ElectronicsProduct("E001","USB Cable",250,25,6)); s.addProduct(new ElectronicsProduct("E002","Power Bank",1800,4,12)); s.addProduct(new ClothingProduct("C001","T-Shirt",600,30,"M")); s.addProduct(new ClothingProduct("C002","Jeans",1500,12,"32")); } catch(ShopException ignored){} return s;
    }
}
