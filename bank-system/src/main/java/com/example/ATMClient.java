package com.example;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ATMClient {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Socket socket = new Socket("localhost", 8080);

        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        String testUserId = "alice";
        String testPassword = "123";
        
        //register
        LoginRequest testRegistrationRequest = new LoginRequest(testUserId, testPassword, LoginType.REGISTER);
        out.writeObject(testRegistrationRequest);
        out.flush();

        // Read server response
        String  testRegistrationResponse = (String) in.readObject();
        System.out.println("Server: " + testRegistrationResponse);

        //login
        LoginRequest testLoginRequest = new LoginRequest(testUserId, testPassword, LoginType.LOGIN);
        out.writeObject(testLoginRequest);
        out.flush();

        // Read server response
        String testLoginResponse = (String) in.readObject();
        System.out.println("Server: " + testLoginResponse);
        
        //balance inquiry request
        Transaction testBlanceInquiry = new Transaction(testUserId, TransactionType.BALANCE_INQUIRY, 0);
        out.writeObject(testBlanceInquiry);
        out.flush();

        // Read server response
        String balanceInquiryResponse = (String) in.readObject();
        System.out.println("Server: " + balanceInquiryResponse);
        
        // deposit request
        Transaction testDeposit = new Transaction(testUserId, TransactionType.DEPOSIT, 100.0);
        out.writeObject(testDeposit);
        out.flush();

        // Read server response
        String depositResponse = (String) in.readObject();
        System.out.println("Server: " + depositResponse);

        // Withdraw request
        Transaction testWithdraw = new Transaction(testUserId, TransactionType.WITHDRAW, 50.0);
        out.writeObject(testWithdraw);
        out.flush();

        // Read server response
        String withdrawResponse = (String) in.readObject();
        System.out.println("Server: " + withdrawResponse);

        socket.close();
    }
}
