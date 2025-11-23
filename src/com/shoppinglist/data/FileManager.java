package com.shoppinglist.data;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String FILENAME = "shopping_list.txt";

    public static List<ShoppingItem> loadList() {
        List<ShoppingItem> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length == 8) {
                    String name = parts[0];
                    int quantity = Integer.parseInt(parts[1]);
                    double price = Double.parseDouble(parts[2]);
                    boolean purchased = Boolean.parseBoolean(parts[3]);
                    String category = parts[4];
                    String notes = parts[5];
                    int priority = Integer.parseInt(parts[6]);
                    String store = parts[7];

                    ShoppingItem item = new ShoppingItem(name, price, quantity, category, notes, priority, store);
                    item.setPurchased(purchased);
                    list.add(item);
                }
            }
        } catch (IOException | NumberFormatException e) {
        }
        return list;
    }

    public static void saveList(List<ShoppingItem> list) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILENAME))) {
            for (ShoppingItem item : list) {
                writer.write(String.format("%s,%d,%.2f,%b,%s,%s,%d,%s\n",
                        item.getName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.isPurchased(),
                        item.getCategory(),
                        item.getNotes(),
                        item.getPriority(),
                        item.getStore()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
