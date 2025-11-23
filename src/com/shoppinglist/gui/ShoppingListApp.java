package com.shoppinglist.gui;

import com.shoppinglist.data.FileManager;
import com.shoppinglist.data.ShoppingItem;
import com.shoppinglist.net.ListClient;
import com.shoppinglist.net.ListServer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ShoppingListApp extends JFrame {
    private JTable shoppingTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private List<ShoppingItem> allItems;
    private TableRowSorter<DefaultTableModel> sorter;
    private ListServer server;

    public ShoppingListApp() {
        setTitle("Shopping List");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columnNames = {"Purchased", "Name", "Quantity", "Price", "Category", "Store", "Priority", "Notes"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };

        shoppingTable = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        shoppingTable.setRowSorter(sorter);

        searchField = new JTextField();
        JButton searchButton = new JButton("Search");
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton removeButton = new JButton("Remove");

        setupLayout(searchField, searchButton, addButton, updateButton, removeButton);
        setupActions(searchField, searchButton, addButton, updateButton, removeButton);
        setupMenuBar();

        loadList();
    }

    private void setupLayout(JTextField search, JButton searchBtn, JButton add, JButton update, JButton remove) {
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(search, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3));
        buttonPanel.add(add);
        buttonPanel.add(update);
        buttonPanel.add(remove);

        add(new JScrollPane(shoppingTable), BorderLayout.CENTER);
        add(searchPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupActions(JTextField search, JButton searchBtn, JButton add, JButton update, JButton remove) {
        add.addActionListener(e -> addItem());
        update.addActionListener(e -> updateItem());
        remove.addActionListener(e -> removeItem());
        searchBtn.addActionListener(e -> searchItems(search.getText()));

        tableModel.addTableModelListener(e -> {
            if (e.getColumn() == 0) {
                int row = e.getFirstRow();
                int modelIndex = shoppingTable.convertRowIndexToModel(row);
                ShoppingItem item = allItems.get(modelIndex);
                boolean isPurchased = (boolean) tableModel.getValueAt(modelIndex, 0);
                item.setPurchased(isPurchased);
            }
        });

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                saveList();
            }
        });
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem loadItem = new JMenuItem("Load");
        saveItem.addActionListener(e -> saveList());
        loadItem.addActionListener(e -> loadList());
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);

        JMenu networkMenu = new JMenu("Network");
        JMenuItem shareListItem = new JMenuItem("Share List (Start Server)");
        JMenuItem receiveListItem = new JMenuItem("Receive List (Connect)");

        shareListItem.addActionListener(e -> startServer());
        receiveListItem.addActionListener(e -> connectAndReceive());

        networkMenu.add(shareListItem);
        networkMenu.add(receiveListItem);

        menuBar.add(fileMenu);
        menuBar.add(networkMenu);
        setJMenuBar(menuBar);
    }

    private void addItem() {
        ShoppingItem item = showItemDialog(null);
        if (item != null) {
            allItems.add(item);
            refreshTable();
        }
    }

    private void updateItem() {
        int selectedViewRow = shoppingTable.getSelectedRow();
        if (selectedViewRow != -1) {
            int modelIndex = shoppingTable.convertRowIndexToModel(selectedViewRow);
            ShoppingItem selectedItem = allItems.get(modelIndex);
            ShoppingItem updatedItem = showItemDialog(selectedItem);
            if (updatedItem != null) {
                allItems.set(modelIndex, updatedItem);
                refreshTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to update.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeItem() {
        int selectedViewRow = shoppingTable.getSelectedRow();
        if (selectedViewRow != -1) {
            int modelIndex = shoppingTable.convertRowIndexToModel(selectedViewRow);
            ShoppingItem selectedItem = allItems.get(modelIndex);
            int response = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove " + selectedItem.getName() + "?", "Confirm Removal", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                allItems.remove(modelIndex);
                refreshTable();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.", "No Item Selected", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void searchItems(String text) {
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1));
        }
    }

    private void saveList() {
        FileManager.saveList(allItems);
        JOptionPane.showMessageDialog(this, "List saved!");
    }

    private void loadList() {
        allItems = FileManager.loadList();
        if (allItems == null) {
            allItems = new ArrayList<>();
        }
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (ShoppingItem item : allItems) {
            tableModel.addRow(new Object[]{
                    item.isPurchased(),
                    item.getName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getCategory(),
                    item.getStore(),
                    item.getPriority(),
                    item.getNotes()
            });
        }
    }

    private ShoppingItem showItemDialog(ShoppingItem item) {
        JTextField nameField = new JTextField(item != null ? item.getName() : "");
        JTextField quantityField = new JTextField(item != null ? String.valueOf(item.getQuantity()) : "1");
        JTextField priceField = new JTextField(item != null ? String.valueOf(item.getPrice()) : "0.0");
        JTextField categoryField = new JTextField(item != null ? item.getCategory() : "");
        JTextField notesField = new JTextField(item != null ? item.getNotes() : "");
        JTextField priorityField = new JTextField(item != null ? String.valueOf(item.getPriority()) : "3");
        JTextField storeField = new JTextField(item != null ? item.getStore() : "");

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Store:"));
        panel.add(storeField);
        panel.add(new JLabel("Priority (1-3):"));
        panel.add(priorityField);
        panel.add(new JLabel("Notes:"));
        panel.add(notesField);

        int result = JOptionPane.showConfirmDialog(this, panel, item != null ? "Update Item" : "Add Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                int quantity = Integer.parseInt(quantityField.getText());
                double price = Double.parseDouble(priceField.getText());
                String category = categoryField.getText();
                String notes = notesField.getText();
                int priority = Integer.parseInt(priorityField.getText());
                String store = storeField.getText();

                if (name.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }

                if (item == null) {
                    return new ShoppingItem(name, price, quantity, category, notes, priority, store);
                } else {
                    item.setName(name);
                    item.setQuantity(quantity);
                    item.setPrice(price);
                    item.setCategory(category);
                    item.setNotes(notes);
                    item.setPriority(priority);
                    item.setStore(store);
                    return item;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format for quantity, price, or priority.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        return null;
    }

    private void startServer() {
        if (server != null) {
            JOptionPane.showMessageDialog(this, "Server is already running.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        server = new ListServer();
        server.startServer(allItems);
        JOptionPane.showMessageDialog(this, "Server started on port " + ListServer.PORT + "\nShare your IP address with others.\nWaiting for connections...", "Server Started", JOptionPane.INFORMATION_MESSAGE);
    }

    private void connectAndReceive() {
        String host = JOptionPane.showInputDialog(this, "Enter server host (IP address or hostname):", "localhost");
        if (host != null && !host.isEmpty()) {
            new Thread(() -> {
                try {
                    ListClient client = new ListClient(host, ListServer.PORT);
                    List<ShoppingItem> receivedList = client.receiveList();
                    allItems.clear();
                    allItems.addAll(receivedList);
                    SwingUtilities.invokeLater(this::refreshTable);
                    JOptionPane.showMessageDialog(this, "List received successfully from " + host, "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException | ClassNotFoundException e) {
                    JOptionPane.showMessageDialog(this, "Error connecting to server: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
                }
            }).start();
        }
    }
}