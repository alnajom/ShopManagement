package shop;

import shop.gui.ShopApp;
import shop.service.Shop;
import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        File database = new File("data/shop.db");
        Shop shop;
        if (database.exists()) {
            try { shop = Shop.load(database); }
            catch (Exception e) { JOptionPane.showMessageDialog(null, "Could not open database: " + e.getMessage() + "\\nStarting with sample data.", "Database warning", JOptionPane.WARNING_MESSAGE); shop = Shop.withSampleData(); }
        } else {
            File legacy = new File("shop.dat");
            if (legacy.exists()) {
                try { shop = Shop.loadLegacy(legacy); shop.save(database); }
                catch (Exception e) { shop = Shop.withSampleData(); JOptionPane.showMessageDialog(null, "Legacy data could not be imported: " + e.getMessage(), "Migration warning", JOptionPane.WARNING_MESSAGE); }
            } else shop = Shop.withSampleData();
            try { shop.save(database); } catch (Exception e) { JOptionPane.showMessageDialog(null, "Could not initialize database: " + e.getMessage()); }
        }
        Shop finalShop=shop;
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception ignored) { }
            new ShopApp(finalShop).setVisible(true);
        });
    }
}
