package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/RemoveCartItem")
public class RemoveCartItem extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        JsonObject result = new JsonObject();

        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JsonObject jsonRequest = new Gson().fromJson(sb.toString(), JsonObject.class);
            Integer cartId = jsonRequest.has("cartId") ? jsonRequest.get("cartId").getAsInt() : null;
            Integer productId = jsonRequest.has("productId") ? jsonRequest.get("productId").getAsInt() : null;

            HttpSession httpSession = request.getSession(false);
            User user = (httpSession != null) ? (User) httpSession.getAttribute("user") : null;

            if (user != null) {
                // Logged in user - remove from DB cart by cartId
                if (cartId == null) {
                    result.addProperty("status", false);
                    result.addProperty("message", "Missing cartId");
                    response.getWriter().print(result.toString());
                    return;
                }

                Session session = HibernateUtil.getSessionFactory().openSession();
                Transaction tx = null;

                try {
                    tx = session.beginTransaction();
                    Cart cart = (Cart) session.get(Cart.class, cartId);

                    if (cart != null && cart.getUser() != null && cart.getUser().getId() == user.getId()) {
                        session.delete(cart);
                        tx.commit();
                        result.addProperty("status", true);
                        result.addProperty("message", "Item removed successfully.");
                    } else {
                        result.addProperty("status", false);
                        result.addProperty("message", "Invalid cart item or permission denied.");
                    }
                } catch (Exception e) {
                    if (tx != null) tx.rollback();
                    result.addProperty("status", false);
                    result.addProperty("message", "Error: " + e.getMessage());
                } finally {
                    session.close();
                }
            } else {
                // Anonymous user - remove from session cart by productId
                if (productId == null) {
                    result.addProperty("status", false);
                    result.addProperty("message", "Missing productId");
                    response.getWriter().print(result.toString());
                    return;
                }

                HttpSession session = request.getSession(false);
                if (session == null) {
                    result.addProperty("status", false);
                    result.addProperty("message", "Session not found");
                    response.getWriter().print(result.toString());
                    return;
                }

                List<Cart> sessionCart = (List<Cart>) session.getAttribute("sessionCart");
                if (sessionCart == null || sessionCart.isEmpty()) {
                    result.addProperty("status", false);
                    result.addProperty("message", "Session cart is empty");
                } else {
                    boolean removed = sessionCart.removeIf(c -> c.getProduct().getId() == productId);
                    if (removed) {
                        session.setAttribute("sessionCart", sessionCart);
                        result.addProperty("status", true);
                        result.addProperty("message", "Item removed from session cart.");
                    } else {
                        result.addProperty("status", false);
                        result.addProperty("message", "Item not found in session cart.");
                    }
                }
            }
        } catch (Exception ex) {
            result.addProperty("status", false);
            result.addProperty("message", "Exception: " + ex.getMessage());
        }

        response.getWriter().print(result.toString());
    }
}
