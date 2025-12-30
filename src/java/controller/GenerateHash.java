package controller;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/GenerateHash")
public class GenerateHash extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String merchantId = "1225074"; // Replace with your actual PayHere Merchant ID
        String merchantSecret = "MzM2NjA4NTQ4MDE3MjcyMDI5MzAxMjQ3MzY0MDkwMjg1MTMwNzYwMw=="; // Replace with your actual Merchant Secret

        String orderId = request.getParameter("orderId");
        String amount = request.getParameter("amount");
        String currency = request.getParameter("currency");

        JsonObject res = new JsonObject();

        try {
            // Format amount to 2 decimal places and remove commas
            String formattedAmount = String.format("%.2f", Double.parseDouble(amount)).replace(",", "");

            // Hash the merchant secret using MD5 and convert to uppercase
            String hashedSecret = md5(merchantSecret).toUpperCase();

            // Combine all for final hash input
            String rawHash = merchantId + orderId + formattedAmount + currency + hashedSecret;

            // Final hash
            String finalHash = md5(rawHash).toUpperCase();

            // Respond with hash
            res.addProperty("hash", finalHash);
            res.addProperty("status", true);
        } catch (Exception e) {
            res.addProperty("status", false);
            res.addProperty("message", "Error generating hash: " + e.getMessage());
        }

        response.setContentType("application/json");
        response.getWriter().write(res.toString());
    }

    // Helper method for MD5 hashing
    private String md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
