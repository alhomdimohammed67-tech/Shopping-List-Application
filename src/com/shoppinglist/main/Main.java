
package com.shoppinglist.main;

import com.shoppinglist.gui.ShoppingListApp;

import javax.swing.*;

public class Main {
        public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ShoppingListApp app = new ShoppingListApp();
            app.setVisible(true);
        });
    }
}
