package com.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;


public class SessionHandler implements Runnable {
    private final Socket socket;
    private final Map<String, Account> accounts;
    
    public SessionHandler(Socket socket, Map<String, Account> accounts) {
        this.socket = socket;
        this.accounts = accounts;
    }

    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            String currentUserId = null;

            while (true) {
                Object obj = in.readObject();

                if (obj instanceof LoginRequest){
                    LoginRequest loginRequest = (LoginRequest) obj;

                    if (loginRequest.getType() == LoginType.LOGIN) {
                        currentUserId = handleLogin(loginRequest.getUserId(), loginRequest.getPassword(), out);
                        if (currentUserId == null) {
                            out.writeObject("ERROR: login failed");
                            out.flush();
                        }
                    } else if (loginRequest.getType() == LoginType.REGISTER) {
                        currentUserId = handleRegistration(loginRequest.getUserId(), loginRequest.getPassword(), out);
                        if (currentUserId == null) {
                            out.writeObject("ERROR: registration failed");
                            out.flush();
                        }
                    } else if (loginRequest.getType() == LoginType.LOGOUT) {
                        currentUserId = null;
                        out.writeObject("OK: logged out");
                        out.flush();
                    }
                    continue;

                } else if (obj instanceof Transaction){

                    if (currentUserId == null) {
                        out.writeObject("ERROR: must login first");
                        out.flush();
                        continue;
                    }

                    Transaction transaction = (Transaction) obj;
                    String response;

                    synchronized (accounts) { // ensure balance updates are atomic
                        Account account = accounts.get(currentUserId);
                        if (account == null) {
                            response = "ERROR: account not found";
                        } else {
                            switch (transaction.getType()) {
                                case DEPOSIT:
                                    account.deposit(transaction.getAmount());
                                    response = "OK: deposit " + transaction.getAmount() + ", new balance: " + account.getBalance();
                                    break;
                                case WITHDRAW:
                                    if (account.withdraw(transaction.getAmount())) {
                                        response = "OK: withdraw " + transaction.getAmount() + ", new balance: " + account.getBalance();
                                    } else {
                                        response = "ERROR: insufficient funds";
                                    }
                                    break;
                                case BALANCE_INQUIRY:
                                    response = "BALANCE: " + account.getBalance();
                                    break;
                                default:
                                    response = "ERROR: unknown operation";
                            }
                        }
                    }

                    out.writeObject(response);
                    out.flush();
                } 

            }
        } catch (java.io.EOFException e) {
            System.out.println("Client disconnected.");
        } catch (Exception e) {
            System.out.println("Client session ended: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private String handleLogin(String userId, String password, ObjectOutputStream out) throws IOException {
        synchronized (accounts) {
            Account account = accounts.get(userId);

            if (account != null && account.getPassword().equals(password)) {
                out.writeObject("OK: logged in as " + userId);
                out.flush();
                return userId;
            } else {
                out.writeObject("ERROR: invalid credentials");
                out.flush();
                return null;
            }
        }
    }

    private String handleRegistration(String userId, String password, ObjectOutputStream out) throws IOException {
        if (userId == null || userId.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            out.writeObject("ERROR: invalid username/password");
            out.flush();
            return null;
        }

        synchronized (accounts) {
            //Check if user exists
            if (accounts.containsKey(userId)) {
                out.writeObject("ERROR: user already exists");
                out.flush();
                return null;
            }

            // initial 0 balance
            Account newAcc = new Account(userId, password, 0.0); 
            accounts.put(userId, newAcc);

            out.writeObject("OK: account created for " + userId);
            out.flush();
            return userId;
        }
    }
}
