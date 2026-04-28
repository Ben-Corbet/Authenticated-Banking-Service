package com.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BankServer {
    private static Map<String, Account> accounts = new ConcurrentHashMap<>();

    //Initialize one Account called "bob"
    static {
        Account bobAccount = new Account("bob", "123", 100.0);
        accounts.put("bob", bobAccount);
    }
    private int port = 8080;

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Bank server listening on port " + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(new SessionHandler(clientSocket, accounts)).start();
        }
    }

    public static void main(String[] args) throws IOException {
        BankServer server = new BankServer();
        server.start();
    }
}