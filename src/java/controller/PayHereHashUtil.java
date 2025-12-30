package controller;

import java.security.MessageDigest;



public class PayHereHashUtil {

    public static String generatePayHereHash(String merchantId, String orderId, double amount, String currency, String merchantSecret) throws Exception {
        // 1. Format amount: 2 decimal places, remove commas
        String formattedAmount = String.format("%.2f", amount).replace(",", "");

        // 2. Hash the merchant secret (MD5, uppercase)
        String hashedSecret = md5(merchantSecret).toUpperCase();

        // 3. Combine all components
        String rawString = merchantId + orderId + formattedAmount + currency + hashedSecret;

        // 4. Final MD5 hash (uppercase)
        return md5(rawString).toUpperCase();
    }

    private static String md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(input.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
