package shop.gui;

import shop.exception.ShopException;
import shop.model.*;
import shop.service.Shop;

import javax.swing.*;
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
}
