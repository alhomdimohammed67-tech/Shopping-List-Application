
package com.shoppinglist.net;

import com.shoppinglist.data.ShoppingItem;

import java.io.*;
import java.util.List;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class ListServer {
    public static final int PORT = 12345;
    private ServerSocket serverSocket;
    private boolean running = false;

    public void startServer(List<ShoppingItem> list) {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                running = true;
                System.out.println("Server listening on port " + PORT);
                while (running) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        new Thread(() -> handleClient(clientSocket, list)).start();
                    } catch (IOException e) {
                        if (running) {
                            System.err.println("Error accepting client: " + e.getMessage());
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Could not start server: " + e.getMessage());
            }
        }).start();
    }

    private void handleClient(Socket clientSocket, List<ShoppingItem> list) {
        try (ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {
            System.out.println("Client connected: " + clientSocket.getInetAddress());

            oos.writeObject(list);
            oos.flush();

            try {
                Object receivedObject = ois.readObject();
                if (receivedObject instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<ShoppingItem> updatedList = (List<ShoppingItem>) receivedObject;
                    list.clear();
                    list.addAll(updatedList);
                    System.out.println("List updated from client: " + clientSocket.getInetAddress());
                }
            } catch (EOFException e) {
                System.out.println("Client disconnected: " + clientSocket.getInetAddress());
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error with client connection: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client socket: " + e.getMessage());
            }
        }
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
}
