package shop.gui;

import shop.exception.ShopException;
import shop.model.*;
import shop.service.Shop;

import javax.swing.*;
<<<<<<< HEAD
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;
import java.util.List;

/** Role-based entry point: customers see a storefront; managers see administration tools. */
public class ShopApp extends JFrame {
    static final Color NAVY = new Color(20, 33, 61);
    static final Color BLUE = new Color(49, 94, 180);
    static final Color BG = new Color(245, 247, 251);
    static final Color TEXT = new Color(37, 47, 63);
    static final Color MUTED = new Color(112, 123, 140);
    static final File DATA_FILE = new File("shop.dat");
    private final Shop shop;

    public ShopApp(Shop shop) {
        super("ShopEase | Welcome"); this.shop = shop;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(620, 430); setLocationRelativeTo(null); getContentPane().setBackground(BG);
        JPanel root = new JPanel(new GridBagLayout()); root.setBackground(BG);
        JPanel card = new JPanel(); card.setBackground(Color.WHITE); card.setBorder(new EmptyBorder(34, 42, 34, 42));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("ShopEase"); brand.setFont(new Font("SansSerif", Font.BOLD, 34)); brand.setForeground(NAVY); brand.setAlignmentX(.5f);
        JLabel sub = new JLabel("A simpler way to shop"); sub.setForeground(MUTED); sub.setAlignmentX(.5f);
        JButton customer = button("Continue as Customer", BLUE); customer.setAlignmentX(.5f);
        JButton manager = button("Shop Manager Login", NAVY); manager.setAlignmentX(.5f);
        JLabel note = new JLabel("Choose how you want to access the store"); note.setForeground(MUTED); note.setAlignmentX(.5f);
        card.add(brand); card.add(Box.createVerticalStrut(5)); card.add(sub); card.add(Box.createVerticalStrut(28)); card.add(customer); card.add(Box.createVerticalStrut(12)); card.add(manager); card.add(Box.createVerticalStrut(20)); card.add(note);
        customer.addActionListener(e -> { new CustomerWindow(shop).setVisible(true); dispose(); });
        manager.addActionListener(e -> managerLogin());
        root.add(card); add(root);
    }
    private void managerLogin() {
        JPasswordField pass = new JPasswordField(18);
        int result = JOptionPane.showConfirmDialog(this, pass, "Manager authentication", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String expected = System.getenv().getOrDefault("SHOP_MANAGER_PASSWORD", "admin123");
            if (Arrays.equals(pass.getPassword(), expected.toCharArray())) { new ManagerWindow(shop).setVisible(true); dispose(); }
            else JOptionPane.showMessageDialog(this, "Incorrect manager password.", "Access denied", JOptionPane.ERROR_MESSAGE);
        }
    }
    static JButton button(String label, Color color) { JButton b = new JButton(label); b.setFont(new Font("SansSerif", Font.BOLD, 13)); b.setForeground(Color.WHITE); b.setBackground(color); b.setFocusPainted(false); b.setBorder(new EmptyBorder(12, 18, 12, 18)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b; }
    static JLabel heading(String s, int size) { JLabel l = new JLabel(s); l.setFont(new Font("SansSerif", Font.BOLD, size)); l.setForeground(NAVY); return l; }
    static void save(Shop shop) { try { shop.save(DATA_FILE); } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Could not save data: " + ex.getMessage()); } }
}

class CustomerWindow extends JFrame {
    private final Shop shop; private final List<CartItem> cart = new ArrayList<>();
    private final JPanel productsPanel = new JPanel(new GridLayout(0, 3, 16, 16));
    private final DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Product", "Qty", "Price", "Total"}, 0) { public boolean isCellEditable(int r,int c){return false;} };
    private final JLabel totalLabel = new JLabel("Total: ৳0.00"); private final JTextField search = new JTextField(18); private final JComboBox<String> category = new JComboBox<>(new String[]{"All categories", "Grocery", "Electronics", "Clothing"});
    CustomerWindow(Shop shop) {
        super("ShopEase | Store"); this.shop=shop; setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1180,760); setMinimumSize(new Dimension(900,620)); setLocationRelativeTo(null); getContentPane().setBackground(ShopApp.BG);
        JPanel root = new JPanel(new BorderLayout(22,18)); root.setBorder(new EmptyBorder(22,26,22,26)); root.setBackground(ShopApp.BG); setContentPane(root);
        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false); JLabel logo=ShopApp.heading("ShopEase",29); JLabel tagline=new JLabel("  Discover products you'll love"); tagline.setForeground(ShopApp.MUTED); JPanel left=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); left.setOpaque(false); left.add(logo); left.add(tagline); header.add(left,BorderLayout.WEST);
        JButton back=ShopApp.button("Sign out",ShopApp.NAVY); back.addActionListener(e->{new ShopApp(shop).setVisible(true);dispose();}); header.add(back,BorderLayout.EAST); root.add(header,BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(18,12)); center.setOpaque(false);
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); filters.setOpaque(false); search.setPreferredSize(new Dimension(260,36)); search.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,225,234)),new EmptyBorder(6,10,6,10))); filters.add(new JLabel("Search")); filters.add(search); filters.add(category); center.add(filters,BorderLayout.NORTH);
        productsPanel.setBackground(ShopApp.BG); JScrollPane scroll=new JScrollPane(productsPanel); scroll.setBorder(null); scroll.getViewport().setBackground(ShopApp.BG); center.add(scroll,BorderLayout.CENTER); root.add(center,BorderLayout.CENTER);
        JPanel cartBox=new JPanel(new BorderLayout(8,10)); cartBox.setBackground(Color.WHITE); cartBox.setBorder(new EmptyBorder(18,18,18,18)); cartBox.setPreferredSize(new Dimension(310,0)); cartBox.add(ShopApp.heading("Your Cart",20),BorderLayout.NORTH); JTable table=new JTable(cartModel); table.setRowHeight(30); cartBox.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(); bottom.setOpaque(false); bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS)); totalLabel.setFont(new Font("SansSerif",Font.BOLD,18)); totalLabel.setForeground(ShopApp.NAVY); JTextField customer=new JTextField(); customer.setBorder(BorderFactory.createTitledBorder("Your name")); JButton checkout=ShopApp.button("Place Order",ShopApp.BLUE); JButton clear=ShopApp.button("Clear cart",new Color(110,120,138)); checkout.setAlignmentX(Component.CENTER_ALIGNMENT); clear.setAlignmentX(Component.CENTER_ALIGNMENT); checkout.addActionListener(e->placeOrder(customer.getText())); clear.addActionListener(e->{cart.clear();refreshCart();}); bottom.add(totalLabel); bottom.add(Box.createVerticalStrut(12)); bottom.add(customer); bottom.add(Box.createVerticalStrut(12)); bottom.add(checkout); bottom.add(Box.createVerticalStrut(8)); bottom.add(clear); cartBox.add(bottom,BorderLayout.SOUTH); root.add(cartBox,BorderLayout.EAST);
        search.getDocument().addDocumentListener(new SimpleDocListener(this::refreshProducts)); category.addActionListener(e->refreshProducts()); refreshProducts();
    }
    private void refreshProducts(){ productsPanel.removeAll(); String key=search.getText().trim().toLowerCase(); String cat=(String)category.getSelectedItem(); int count=0;
        for(Product p:shop.getAllProducts()){ if(!p.getName().toLowerCase().contains(key)&&!p.getCategory().toLowerCase().contains(key))continue; if(!"All categories".equals(cat)&&!p.getCategory().equals(cat))continue; if(p.getQuantity()<=0)continue; count++;
            JPanel card=new JPanel(new BorderLayout(8,10)); card.setBackground(Color.WHITE); card.setBorder(new EmptyBorder(16,16,16,16)); JPanel art=new JPanel(new GridBagLayout()); art.setBackground(new Color(235,241,251)); JLabel emoji=new JLabel(icon(p)); emoji.setFont(new Font("SansSerif",Font.PLAIN,42)); art.add(emoji); art.setPreferredSize(new Dimension(180,110)); card.add(art,BorderLayout.NORTH);
            JPanel info=new JPanel(); info.setOpaque(false); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS)); JLabel name=ShopApp.heading(p.getName(),16); JLabel catLabel=new JLabel(p.getCategory()); catLabel.setForeground(ShopApp.MUTED); JLabel price=new JLabel(String.format("৳ %.2f",p.getFinalUnitPrice())); price.setFont(new Font("SansSerif",Font.BOLD,17)); price.setForeground(ShopApp.BLUE); info.add(name);info.add(Box.createVerticalStrut(4));info.add(catLabel);info.add(Box.createVerticalStrut(8));info.add(price);card.add(info,BorderLayout.CENTER);
            JButton add=ShopApp.button("Add to Cart",ShopApp.BLUE); add.addActionListener(e->{try{shop.addToCart(cart,p.getId(),1);refreshCart();}catch(ShopException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}});card.add(add,BorderLayout.SOUTH); productsPanel.add(card);
        }
        if(count==0){JLabel empty=new JLabel("No products found. Try another search.");empty.setForeground(ShopApp.MUTED);productsPanel.add(empty);} productsPanel.revalidate();productsPanel.repaint(); }
    private String icon(Product p){return switch(p.getCategory()){case "Grocery"->"🛒";case "Electronics"->"🎧";default->"👕";};}
    private void refreshCart(){cartModel.setRowCount(0);double total=0;for(CartItem c:cart){cartModel.addRow(new Object[]{c.getProductName(),c.getQuantity(),String.format("৳%.2f",c.getUnitPrice()),String.format("৳%.2f",c.getTotal())});total+=c.getTotal();}totalLabel.setText(String.format("Total: ৳%.2f",total));}
    private void placeOrder(String name){if(cart.isEmpty()){JOptionPane.showMessageDialog(this,"Your cart is empty.");return;}try{Sale sale=shop.checkout(name,cart);JTextArea receipt=new JTextArea(sale.toReceipt());receipt.setEditable(false);JOptionPane.showMessageDialog(this,new JScrollPane(receipt),"Order placed successfully",JOptionPane.INFORMATION_MESSAGE);cart.clear();refreshCart();refreshProducts();ShopApp.save(shop);}catch(ShopException ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Order could not be placed",JOptionPane.ERROR_MESSAGE);}}
}

class ManagerWindow extends JFrame {
    private final Shop shop; private final DefaultTableModel model=new DefaultTableModel(new String[]{"ID","Product","Category","Price","Stock","Details"},0){public boolean isCellEditable(int r,int c){return false;}}; private final JTable table=new JTable(model); private final JLabel stats=new JLabel(); private final JTextField search=new JTextField(20);
    ManagerWindow(Shop shop){super("ShopEase | Manager Dashboard");this.shop=shop;setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1100,700);setLocationRelativeTo(null);getContentPane().setBackground(ShopApp.BG);JPanel root=new JPanel(new BorderLayout(16,16));root.setBorder(new EmptyBorder(22,24,22,24));root.setBackground(ShopApp.BG);setContentPane(root);
        JPanel header=new JPanel(new BorderLayout());header.setOpaque(false);JPanel titles=new JPanel();titles.setOpaque(false);titles.setLayout(new BoxLayout(titles,BoxLayout.Y_AXIS));titles.add(ShopApp.heading("Manager Dashboard",27));JLabel hint=new JLabel("Manage products, stock and store performance");hint.setForeground(ShopApp.MUTED);titles.add(hint);header.add(titles,BorderLayout.WEST);JButton signout=ShopApp.button("Sign out",ShopApp.NAVY);signout.addActionListener(e->{new ShopApp(shop).setVisible(true);dispose();});header.add(signout,BorderLayout.EAST);root.add(header,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();tabs.addTab("Inventory",inventory());tabs.addTab("Sales Overview",reports());root.add(tabs,BorderLayout.CENTER);refresh();}
    private JPanel inventory(){JPanel p=new JPanel(new BorderLayout(10,12));p.setBorder(new EmptyBorder(14,14,14,14));p.setBackground(Color.WHITE);JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));top.setOpaque(false);top.add(new JLabel("Search products"));top.add(search);JButton add=ShopApp.button("+ Add Product",ShopApp.BLUE),restock=ShopApp.button("Restock",new Color(31,133,100)),del=ShopApp.button("Remove Product",new Color(180,65,75));top.add(add);top.add(restock);top.add(del);p.add(top,BorderLayout.NORTH);table.setRowHeight(34);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);p.add(new JScrollPane(table),BorderLayout.CENTER);add.addActionListener(e->addProduct());restock.addActionListener(e->restock());del.addActionListener(e->remove());search.getDocument().addDocumentListener(new SimpleDocListener(this::refresh));return p;}
    private JPanel reports(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBorder(new EmptyBorder(20,20,20,20));p.setBackground(Color.WHITE);stats.setFont(new Font("SansSerif",Font.BOLD,17));stats.setForeground(ShopApp.NAVY);p.add(stats,BorderLayout.NORTH);DefaultTableModel sm=new DefaultTableModel(new String[]{"Order #","Date","Customer","Total"},0){public boolean isCellEditable(int r,int c){return false;}};for(Sale s:shop.getSales())sm.addRow(new Object[]{s.getSaleNo(),s.getDateTime(),s.getCustomerName(),String.format("৳%.2f",s.getTotal())});JTable sales=new JTable(sm);sales.setRowHeight(32);p.add(new JScrollPane(sales),BorderLayout.CENTER);return p;}
    private void refresh(){model.setRowCount(0);String q=search.getText().trim().toLowerCase();for(Product p:shop.getAllProducts())if(p.getName().toLowerCase().contains(q)||p.getId().toLowerCase().contains(q)||p.getCategory().toLowerCase().contains(q))model.addRow(new Object[]{p.getId(),p.getName(),p.getCategory(),String.format("৳%.2f",p.getPrice()),p.getQuantity(),p.getDetails()});stats.setText(String.format("Revenue: ৳%.2f     Inventory value: ৳%.2f     Products: %d",shop.getTotalRevenue(),shop.getInventoryValue(),shop.getAllProducts().size()));}
    private String selected(){int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a product first.");return null;}return (String)model.getValueAt(table.convertRowIndexToModel(r),0);}
    private void remove(){String id=selected();if(id==null)return;if(JOptionPane.showConfirmDialog(this,"Remove product "+id+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)try{shop.removeProduct(id);refresh();ShopApp.save(shop);}catch(ShopException ex){error(ex.getMessage());}}
    private void restock(){String id=selected();if(id==null)return;String v=JOptionPane.showInputDialog(this,"Units to add:");if(v==null)return;try{shop.restock(id,Integer.parseInt(v.trim()));refresh();ShopApp.save(shop);}catch(Exception ex){error("Enter a valid positive whole number.");}}
    private void addProduct(){JComboBox<String> cat=new JComboBox<>(new String[]{"Grocery","Electronics","Clothing"});JTextField id=new JTextField(),name=new JTextField(),price=new JTextField(),qty=new JTextField(),extra=new JTextField();JLabel extraLabel=new JLabel("Expiry date:");cat.addActionListener(e->extraLabel.setText(switch((String)cat.getSelectedItem()){case "Electronics"->"Warranty (months):";case "Clothing"->"Size:";default->"Expiry date:";}));JPanel f=new JPanel(new GridLayout(0,2,8,8));f.add(new JLabel("Category"));f.add(cat);f.add(new JLabel("Product ID"));f.add(id);f.add(new JLabel("Name"));f.add(name);f.add(new JLabel("Price (৳)"));f.add(price);f.add(new JLabel("Quantity"));f.add(qty);f.add(extraLabel);f.add(extra);if(JOptionPane.showConfirmDialog(this,f,"Add new product",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;try{String c=(String)cat.getSelectedItem();Product p=switch(c){case "Grocery"->new GroceryProduct(id.getText().trim(),name.getText().trim(),Double.parseDouble(price.getText()),Integer.parseInt(qty.getText()),extra.getText().trim());case "Electronics"->new ElectronicsProduct(id.getText().trim(),name.getText().trim(),Double.parseDouble(price.getText()),Integer.parseInt(qty.getText()),Integer.parseInt(extra.getText()));default->new ClothingProduct(id.getText().trim(),name.getText().trim(),Double.parseDouble(price.getText()),Integer.parseInt(qty.getText()),extra.getText().trim());};if(p.getId().isBlank()||p.getName().isBlank())throw new ShopException("Product ID and name are required.");shop.addProduct(p);refresh();ShopApp.save(shop);}catch(Exception ex){error("Could not add product: "+ex.getMessage());}}
    private void error(String s){JOptionPane.showMessageDialog(this,s,"Error",JOptionPane.ERROR_MESSAGE);}
=======
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ShopApp extends JFrame {

    private static final File DATA_FILE = new File("shop.dat");
    private static final int LOW_STOCK_LIMIT = 5;

    private Shop shop;

    private DefaultTableModel productModel;
    private JTable productTable;
    private JTextField searchField;

    // sell tab
    private JComboBox<Product> productCombo;
    private JSpinner qtySpinner;
    private DefaultTableModel cartModel;
    private final List<CartItem> cart = new ArrayList<>();
    private JLabel cartTotalLabel;
    private JTextField customerField;

    // reports tab
    private DefaultTableModel salesModel;
    private JTable salesTable;
    private JTextArea receiptArea;
    private JLabel revenueLabel, inventoryLabel, lowStockLabel;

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

        setSize(900, 560);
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
        productTable.setRowHeight(24);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Product");
        JButton restock = new JButton("Restock");
        JButton delete = new JButton("Delete");
        add.addActionListener(e -> showAddDialog());
        restock.addActionListener(e -> restockSelected());
        delete.addActionListener(e -> deleteSelected());
        buttons.add(add);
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
        return (String) productModel.getValueAt(row, 0);
    }

    private void restockSelected() {
        String id = selectedProductId();
        if (id == null) return;
        String input = JOptionPane.showInputDialog(this, "How many units to add?");
        if (input == null) return;
        try {
            shop.restock(id, Integer.parseInt(input.trim()));
            refreshProductsAll();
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
            refreshProductsAll();
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
    }

    private void showAddDialog() {
        JComboBox<String> category = new JComboBox<>(new String[]{"Grocery", "Electronics", "Clothing"});
        JTextField id = new JTextField(10);
        JTextField name = new JTextField(10);
        JTextField price = new JTextField(10);
        JTextField qty = new JTextField(10);
        JTextField extra = new JTextField(10);
        JLabel extraLabel = new JLabel("Expiry date (yyyy-mm-dd):");

        category.addActionListener(e -> {
            switch ((String) category.getSelectedItem()) {
                case "Grocery" -> extraLabel.setText("Expiry date (yyyy-mm-dd):");
                case "Electronics" -> extraLabel.setText("Warranty (months):");
                default -> extraLabel.setText("Size (S/M/L/...):");
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Category:"));       form.add(category);
        form.add(new JLabel("ID:"));             form.add(id);
        form.add(new JLabel("Name:"));           form.add(name);
        form.add(new JLabel("Price:"));          form.add(price);
        form.add(new JLabel("Quantity:"));       form.add(qty);
        form.add(extraLabel);                    form.add(extra);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String pid = id.getText().trim();
            String pname = name.getText().trim();
            if (pid.isEmpty() || pname.isEmpty()) throw new ShopException("ID and name are required.");
            double pprice = Double.parseDouble(price.getText().trim());
            int pqty = Integer.parseInt(qty.getText().trim());
            String ex = extra.getText().trim();

            Product p;
            switch ((String) category.getSelectedItem()) {
                case "Grocery" -> p = new GroceryProduct(pid, pname, pprice, pqty, ex);
                case "Electronics" -> p = new ElectronicsProduct(pid, pname, pprice, pqty, Integer.parseInt(ex));
                default -> p = new ClothingProduct(pid, pname, pprice, pqty, ex);
            }
            shop.addProduct(p);
            refreshProductsAll();
        } catch (NumberFormatException ex) {
            error("Price, quantity and warranty must be valid numbers.");
        } catch (ShopException ex) {
            error(ex.getMessage());
        }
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
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(24);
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
        right.add(clear);
        right.add(checkout);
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

    private void clearCart() {
        cart.clear();
        refreshCart();
    }

    private void checkout() {
        try {
            Sale sale = shop.checkout(customerField.getText(), cart);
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

        JPanel stats = new JPanel(new GridLayout(3, 1));
        revenueLabel = new JLabel();
        inventoryLabel = new JLabel();
        lowStockLabel = new JLabel();
        stats.add(revenueLabel);
        stats.add(inventoryLabel);
        stats.add(lowStockLabel);
        panel.add(stats, BorderLayout.NORTH);

        salesModel = new DefaultTableModel(new String[]{"Sale #", "Date", "Customer", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        salesTable = new JTable(salesModel);
        salesTable.setRowHeight(24);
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
        int saleNo = (Integer) salesModel.getValueAt(row, 0);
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
>>>>>>> b4c37f14d88aa9a02f65d59734e805a2d1a32f0e
}
