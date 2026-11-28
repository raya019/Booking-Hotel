package com.hotelbooking.helper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class MidtransUtil {

    public static boolean verifySignature(String orderId, String statusCode,
            String grossAmount, String serverKey, String incomingSignature) {
        try {
            String rawString = orderId + statusCode + grossAmount + serverKey;
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] hash =
                    digest.digest(rawString.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().equalsIgnoreCase(incomingSignature);
        }
        catch (Exception e) {
            return false;
        }
    }
}
