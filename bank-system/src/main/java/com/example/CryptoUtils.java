package com.example;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class CryptoUtils {
    private static final SecretKey LongTermKey;
    private static SecretKey MasterSecret;
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int KEY_SIZE = 128;
    private static final int NONCE_SIZE = 12;
    private static final int TAG_SIZE = 128;
    
    static {
        try {
            byte[] keyBytes = new byte[] {
                        0x00, 0x01, 0x02, 0x03,
                        0x04, 0x05, 0x06, 0x07,
                        0x08, 0x09, 0x0A, 0x0B,
                        0x0C, 0x0D, 0x0E, 0x0F
                    };

            LongTermKey = new SecretKeySpec(keyBytes, "AES");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Shared keys", e);
        }
    }
   
    public static SecretKey getLongTermKey() {
        return LongTermKey;
    }
    
    public static SecretKey getMasterSecret() {
        return MasterSecret;
    }
    
    public static byte[] randomByte(){
        byte[] random = new byte[16];
        new SecureRandom().nextBytes(random);
        return random;
    }
    
    public static SessionKeys deriveSessionKeys(SecretKey masterSecret) throws Exception {
        byte[] masterBytes = masterSecret.getEncoded();

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        // Derive encryption key
        digest.update(masterBytes);
        digest.update("ENC".getBytes(StandardCharsets.UTF_8));
        byte[] encHash = digest.digest();

        // Derive MAC key
        digest.reset();
        digest.update(masterBytes);
        digest.update("MAC".getBytes(StandardCharsets.UTF_8));
        byte[] macHash = digest.digest();

        SecretKey encryptionKey = new SecretKeySpec(Arrays.copyOf(encHash, 16), "AES");
        SecretKey macKey = new SecretKeySpec(Arrays.copyOf(macHash, 32), "HmacSHA256");

        return new SessionKeys(encryptionKey, macKey);
    }
     
    public static void generateMasterSecret(byte[] clientRandom, byte[] serverRandom){
        byte[] combined = new byte[clientRandom.length + serverRandom.length];

        System.arraycopy(clientRandom, 0, combined, 0, clientRandom.length);
        System.arraycopy(serverRandom, 0, combined, clientRandom.length, serverRandom.length);

        byte[] hash;
        try {
            hash = MessageDigest.getInstance("SHA-256").digest(combined);
            MasterSecret = new SecretKeySpec(Arrays.copyOf(hash, 16), "AES");
            
        } catch (NoSuchAlgorithmException ex) {
            Logger.getLogger(CryptoUtils.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public static byte[] encryptAES(byte[] plaintext, SecretKey key) throws Exception {
        byte[] nonce = new byte[NONCE_SIZE];
        SecureRandom random = new SecureRandom();
        random.nextBytes(nonce);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_SIZE, nonce);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] ciphertext = cipher.doFinal(plaintext);

        byte[] encryptedMessage = new byte[nonce.length + ciphertext.length];
        System.arraycopy(nonce, 0, encryptedMessage, 0, nonce.length);
        System.arraycopy(ciphertext, 0, encryptedMessage, nonce.length, ciphertext.length);

        return encryptedMessage;
    }

    public static byte[] decryptAES(byte[] encryptedMessage, SecretKey key) throws Exception {
        byte[] nonce = Arrays.copyOfRange(encryptedMessage, 0, NONCE_SIZE);
        byte[] ciphertext = Arrays.copyOfRange(encryptedMessage, NONCE_SIZE, encryptedMessage.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_SIZE, nonce);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        return cipher.doFinal(ciphertext);
    }
    
    public static byte[] generateMAC(byte[] data, SecretKey macKey) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(macKey);
        return mac.doFinal(data);
    }

    public static boolean verifyMAC(byte[] data, byte[] receivedMac, SecretKey macKey) throws Exception {
        byte[] computedMac = generateMAC(data, macKey);
        return Arrays.equals(computedMac, receivedMac);
    }
}
