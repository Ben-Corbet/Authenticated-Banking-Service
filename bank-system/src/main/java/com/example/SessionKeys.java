package com.example;

import javax.crypto.SecretKey;

public class SessionKeys {
    private final SecretKey encryptionKey;
    private final SecretKey macKey;

    public SessionKeys(SecretKey encryptionKey, SecretKey macKey) {
        this.encryptionKey = encryptionKey;
        this.macKey = macKey;
    }

    public SecretKey getEncryptionKey() {
        return encryptionKey;
    }

    public SecretKey getMacKey() {
        return macKey;
    }
}