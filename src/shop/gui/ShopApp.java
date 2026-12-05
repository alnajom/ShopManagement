package shop.gui;

import shop.exception.ShopException;
import shop.model.*;
import shop.service.Shop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ShopApp extends JFrame {

    private static final File DATA_FILE = new File("data/shop.db");
    private static final int LOW_STOCK_LIMIT = 5;

    private Shop shop;

    private DefaultTableModel productModel;
    private JTable productTable;
    private JTextField searchField;

    // sell tab
    private JComboBox<Product> productCombo;
    private JSpinner qtySpinner;
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JComboBox<String> paymentCombo;
    private final List<CartItem> cart = new ArrayList<>();
    private JLabel cartTotalLabel;
    private JTextField customerField;

    // reports tab
    private DefaultTableModel salesModel;
    private JTable salesTable;
    private JTextArea receiptArea;
    private JLabel revenueLabel, inventoryLabel, lowStockLabel, todayRevenueLabel, productCountLabel;

    public ShopApp(Shop shop) {
        super("Shop Management System");
        this.shop = shop;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { saveAndExit(); }
        });

        setJMenuBar(buildMenuBar());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", buildProductsTab());
        tabs.addTab("Sell", buildSellTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addChangeListener(e -> { refreshSellCombo(); refreshReports(); });
        add(tabs);

        refreshProducts(shop.getAllProducts());
        refreshSellCombo();
        refreshReports();

        setMinimumSize(new Dimension(900, 600));
        setSize(1120, 720);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // Menu
    // =====================================================================
    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem save = new JMenuItem("Save");
        save.addActionListener(e -> saveNow());
        JMenuItem exit = new JMenuItem("Save & Exit");
        exit.addActionListener(e -> saveAndExit());
        file.add(save);
        file.addSeparator();
        file.add(exit);
        bar.add(file);
        return bar;
    }

    private void saveNow() {
        try {
            shop.save(DATA_FILE);
            JOptionPane.showMessageDialog(this, "Saved to " + DATA_FILE.getAbsolutePath());
        } catch (Exception ex) {
            error("Could not save: " + ex.getMessage());
        }
    }

    private void saveAndExit() {
        try {
            shop.save(DATA_FILE);
        } catch (Exception ex) {
            error("Could not save: " + ex.getMessage());
        }
        dispose();
        System.exit(0);
    }

    // =====================================================================
    // Products tab
    // =====================================================================
    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // search bar
        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.add(new JLabel("Search:"), BorderLayout.WEST);
        searchField = new JTextField();
        searchField.getDocument().addDocumentListener(new SimpleDocListener(() ->
                refreshProducts(shop.searchProducts(searchField.getText()))));
        top.add(searchField, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        // table
        productModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Category", "Price", "Qty", "Details"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setRowHeight(28);
        productTable.setAutoCreateRowSorter(true);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Product");
        JButton edit = new JButton("Edit Product");
        JButton restock = new JButton("Restock");
        JButton delete = new JButton("Delete");
        add.addActionListener(e -> showProductDialog(null));
        edit.addActionListener(e -> { String id = selectedProductId(); if (id != null) { try { showProductDialog(shop.getProduct(id)); } catch (ShopException ex) { error(ex.getMessage()); } } });
        restock.addActionListener(e -> restockSelected());
        delete.addActionListener(e -> deleteSelected());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(restock);
        buttons.add(delete);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshProducts(List<Product> list) {
        productModel.setRowCount(0);
        for (Product p : list) {
            productModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getPrice()), p.getQuantity(), p.getDetails()});
        }
    }

    private void refreshProductsAll() {
        String key = searchField.getText();
        refreshProducts(key.isBlank() ? shop.getAllProducts() : shop.searchProducts(key));
    }

    private String selectedProductId() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            error("Please select a product first.");
            return null;
        }
        return (String) productModel.getValueAt(productTable.convertRowIndexToModel(row), 0);
    }

    private void restockSelected() {
        String id = selectedProductId();
        if (id == null) return;
        String input = JOptionPane.showInputDialog(this, "How many units to add?");
        if (input == null) return;
        try {
            shop.restock(id, Integer.parseInt(input.trim()));
            refreshProductsAll(); refreshReports();
        } catch (NumberFormatException ex) {
            error("Please enter a whole number.");
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
    }

    private void deleteSelected() {
        String id = selectedProductId();
        if (id == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete product " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            shop.removeProduct(id);
            refreshProductsAll(); refreshReports();
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
    }

    private void showProductDialog(Product existing) {
        JComboBox<String> category = new JComboBox<>(new String[]{"Grocery", "Electronics", "Clothing"});
        JTextField id = new JTextField(12), name = new JTextField(16), price = new JTextField(10), qty = new JTextField(8), extra = new JTextField(12);
        JLabel extraLabel = new JLabel("Expiry date (yyyy-mm-dd):");
        if (existing != null) {
            category.setSelectedItem(existing.getCategory()); id.setText(existing.getId()); id.setEditable(false);
            name.setText(existing.getName()); price.setText(Double.toString(existing.getPrice())); qty.setText(Integer.toString(existing.getQuantity()));
            if (existing instanceof GroceryProduct) extra.setText(((GroceryProduct)existing).getExpiryDate());
            else if (existing instanceof ElectronicsProduct) extra.setText(Integer.toString(((ElectronicsProduct)existing).getWarrantyMonths()));
            else extra.setText(((ClothingProduct)existing).getSize());
        }
        Runnable updateExtra = () -> { String c=(String)category.getSelectedItem(); extraLabel.setText("Grocery".equals(c)?"Expiry date (yyyy-mm-dd):":"Electronics".equals(c)?"Warranty (months):":"Size:"); };
        category.addActionListener(e -> updateExtra.run()); updateExtra.run(); category.setEnabled(existing == null);
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.add(new JLabel("Category:")); form.add(category); form.add(new JLabel("Product ID:")); form.add(id);
        form.add(new JLabel("Name:")); form.add(name); form.add(new JLabel("Base price:")); form.add(price);
        form.add(new JLabel("Quantity:")); form.add(qty); form.add(extraLabel); form.add(extra);
        int result=JOptionPane.showConfirmDialog(this,form,existing==null?"Add Product":"Edit Product",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(result!=JOptionPane.OK_OPTION)return;
        try {
            String pid=id.getText().trim(), pname=name.getText().trim(), detail=extra.getText().trim();
            if(pid.isEmpty()||pname.isEmpty())throw new ShopException("Product ID and name are required.");
            double pprice=Double.parseDouble(price.getText().trim()); int pqty=Integer.parseInt(qty.getText().trim());
            Product p; switch((String)category.getSelectedItem()) {
                case "Grocery": p=new GroceryProduct(pid,pname,pprice,pqty,detail); break;
                case "Electronics": p=new ElectronicsProduct(pid,pname,pprice,pqty,Integer.parseInt(detail)); break;
                default: p=new ClothingProduct(pid,pname,pprice,pqty,detail);
            }
            if(existing==null)shop.addProduct(p);else shop.updateProduct(existing.getId(),p);
            refreshProductsAll(); refreshSellCombo(); refreshReports();
        } catch(NumberFormatException ex){error("Enter valid numeric values for price, quantity and warranty.");}
          catch(ShopException ex){error(ex.getMessage());}
    }

    // =====================================================================
    // Sell tab
    // =====================================================================
    private JPanel buildSellTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // top: choose product
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Product:"));
        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(280, 26));
        top.add(productCombo);
        top.add(new JLabel("Qty:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        top.add(qtySpinner);
        JButton addBtn = new JButton("Add to Cart");
        addBtn.addActionListener(e -> addToCart());
        top.add(addBtn);
        panel.add(top, BorderLayout.NORTH);

        // center: cart table
        cartModel = new DefaultTableModel(new String[]{"Product", "Unit Price", "Qty", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);
        cartTable.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // bottom: customer, total, buttons
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(new JLabel("Customer name:"));
        customerField = new JTextField(16);
        left.add(customerField);
        bottom.add(left, BorderLayout.WEST);

        cartTotalLabel = new JLabel("Total: 0.00");
        cartTotalLabel.setFont(cartTotalLabel.getFont().deriveFont(Font.BOLD, 16f));
        bottom.add(cartTotalLabel, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clear = new JButton("Clear Cart");
        JButton checkout = new JButton("Checkout");
        clear.addActionListener(e -> clearCart());
        checkout.addActionListener(e -> checkout());
        paymentCombo = new JComboBox<>(new String[]{"Cash", "Card", "Mobile Banking", "Bank Transfer"});
        right.add(new JLabel("Payment:")); right.add(paymentCombo);
        JButton removeItem = new JButton("Remove Item");
        JButton changeQty = new JButton("Change Qty");
        removeItem.addActionListener(e -> removeCartSelection());
        changeQty.addActionListener(e -> changeCartQuantity());
        right.add(changeQty); right.add(removeItem); right.add(clear); right.add(checkout);
        bottom.add(right, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshSellCombo() {
        Product selected = (Product) productCombo.getSelectedItem();
        productCombo.removeAllItems();
        for (Product p : shop.getAllProducts()) productCombo.addItem(p);
        if (selected != null) productCombo.setSelectedItem(selected);
    }

    private void addToCart() {
        Product p = (Product) productCombo.getSelectedItem();
        if (p == null) {
            error("There are no products to sell.");
            return;
        }
        try {
            shop.addToCart(cart, p.getId(), (Integer) qtySpinner.getValue());
            refreshCart();
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        double total = 0;
        for (CartItem c : cart) {
            cartModel.addRow(new Object[]{c.getProductName(),
                    String.format("%.2f", c.getUnitPrice()), c.getQuantity(),
                    String.format("%.2f", c.getTotal())});
            total += c.getTotal();
        }
        cartTotalLabel.setText(String.format("Total: %.2f", total));
    }

    private void removeCartSelection() {
        try { shop.removeCartItem(cart, cartTable.convertRowIndexToModel(cartTable.getSelectedRow())); refreshCart(); }
        catch (ShopException ex) { error(ex.getMessage()); }
    }
    private void changeCartQuantity() {
        int viewRow=cartTable.getSelectedRow(); if(viewRow<0){error("Select a cart item first.");return;}
        int row=cartTable.convertRowIndexToModel(viewRow);
        String value=JOptionPane.showInputDialog(this,"New quantity:",cart.get(row).getQuantity()); if(value==null)return;
        try { shop.setCartQuantity(cart,row,Integer.parseInt(value.trim())); refreshCart(); }
        catch(NumberFormatException ex){error("Quantity must be a whole number.");} catch(ShopException ex){error(ex.getMessage());}
    }

    private void clearCart() {
        cart.clear();
        refreshCart();
    }

    private void checkout() {
        try {
            Sale sale = shop.checkout(customerField.getText(), cart, (String) paymentCombo.getSelectedItem());
            JTextArea area = new JTextArea(sale.toReceipt());
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Sale complete",
                    JOptionPane.INFORMATION_MESSAGE);
            cart.clear();
            refreshCart();
            customerField.setText("");
            refreshProductsAll();
            refreshSellCombo();
            refreshReports();
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
    }

    // =====================================================================
    // Reports tab
    // =====================================================================
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel stats = new JPanel(new GridLayout(0, 1, 2, 2));
        revenueLabel = new JLabel();
        todayRevenueLabel = new JLabel();
        productCountLabel = new JLabel();
        inventoryLabel = new JLabel();
        lowStockLabel = new JLabel();
        stats.add(revenueLabel);
        stats.add(todayRevenueLabel);
        stats.add(inventoryLabel);
        stats.add(productCountLabel);
        stats.add(lowStockLabel);
        panel.add(stats, BorderLayout.NORTH);

        salesModel = new DefaultTableModel(new String[]{"Sale #", "Date", "Customer", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        salesTable = new JTable(salesModel);
        salesTable.setRowHeight(28);
        salesTable.setAutoCreateRowSorter(true);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        salesTable.getSelectionModel().addListSelectionListener(e -> showSelectedReceipt());

        receiptArea = new JTextArea();
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        receiptArea.setEditable(false);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(salesTable), new JScrollPane(receiptArea));
        split.setResizeWeight(0.55);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshReports() {
        revenueLabel.setText(String.format("Total revenue: %.2f", shop.getTotalRevenue()));
        todayRevenueLabel.setText(String.format("Today's revenue: %.2f", shop.getTodayRevenue()));
        productCountLabel.setText("Products: " + shop.getProductCount() + " | Units in stock: " + shop.getUnitsInStock());
        inventoryLabel.setText(String.format("Inventory value (at base price): %.2f", shop.getInventoryValue()));

        List<Product> low = shop.getLowStock(LOW_STOCK_LIMIT);
        if (low.isEmpty()) {
            lowStockLabel.setText("Low stock: none");
        } else {
            StringBuilder sb = new StringBuilder("Low stock (" + LOW_STOCK_LIMIT + " or fewer): ");
            for (int i = 0; i < low.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(low.get(i).getName()).append(" (").append(low.get(i).getQuantity()).append(")");
            }
            lowStockLabel.setText(sb.toString());
        }

        salesModel.setRowCount(0);
        for (Sale s : shop.getSales()) {
            salesModel.addRow(new Object[]{s.getSaleNo(), s.getDateTime(), s.getCustomerName(),
                    String.format("%.2f", s.getTotal())});
        }
        receiptArea.setText("");
    }

    private void showSelectedReceipt() {
        int row = salesTable.getSelectedRow();
        if (row < 0) return;
        int saleNo = (Integer) salesModel.getValueAt(salesTable.convertRowIndexToModel(row), 0);
        for (Sale s : shop.getSales()) {
            if (s.getSaleNo() == saleNo) {
                receiptArea.setText(s.toReceipt());
                receiptArea.setCaretPosition(0);
            }
        }
    }

    // =====================================================================
    // helpers
    // =====================================================================
    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
