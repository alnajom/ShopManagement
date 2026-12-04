package shop;

import shop.gui.ShopApp;
import shop.service.Shop;

import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        // load saved data if it exists, otherwise start with sample products
        File dataFile = new File("shop.dat");
        Shop shop;
        if (dataFile.exists()) {
            try {
                shop = Shop.load(dataFile);
            } catch (Exception e) {
                shop = Shop.withSampleData();
            }
        } else {
            shop = Shop.withSampleData();
        }

        final Shop finalShop = shop;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new ShopApp(finalShop).setVisible(true);
        });
    }
}
