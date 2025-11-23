package com.shoppinglist.net;

import com.shoppinglist.data.ShoppingItem;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ListClient {
    private String serverHost;
    private int serverPort;

    public ListClient(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    public List<ShoppingItem> receiveList() throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket(serverHost, serverPort);
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
            @SuppressWarnings("unchecked")
            List<ShoppingItem> receivedList = (List<ShoppingItem>) ois.readObject();
            System.out.println("Received list from server: " + serverHost + ":" + serverPort);
            return receivedList;
        }
    }

    public void sendList(List<ShoppingItem> list) throws IOException {
        try (Socket socket = new Socket(serverHost, serverPort);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            oos.writeObject(list);
            oos.flush();
            System.out.println("List sent to server: " + serverHost + ":" + serverPort);
        }
    }

    public void syncList(List<ShoppingItem> list) throws IOException, ClassNotFoundException {
        try (Socket socket = new Socket(serverHost, serverPort);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
            @SuppressWarnings("unchecked")
            List<ShoppingItem> serverList = (List<ShoppingItem>) ois.readObject();
            System.out.println("Received list from server: " + serverHost + ":" + serverPort);
            
            oos.writeObject(list);
            oos.flush();
            System.out.println("List sent to server: " + serverHost + ":" + serverPort);
            
            list.clear();
            list.addAll(serverList);
        }
    }
}
