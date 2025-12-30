package controller;

import com.google.gson.*;
import hibernate.Cart;
import hibernate.User;
import hibernate.HibernateUtil;
import hibernate.Product;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadCartItems", urlPatterns = {"/LoadCartItems"})
public class LoadCartItems extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        try {
            List<Cart> cartList = new ArrayList<>();

            if (user != null) {
                // DB cart for logged-in users
                Session s = HibernateUtil.getSessionFactory().openSession();
                Criteria c = s.createCriteria(Cart.class);
                c.add(Restrictions.eq("user", user));  // match entity field name
                cartList = c.list();
                s.close();
            } else if (session != null) {
                // Session-based cart for guest users
                cartList = (List<Cart>) session.getAttribute("sessionCart");
            }

            if (cartList == null || cartList.isEmpty()) {
                res.addProperty("message", "Your cart is empty.");
            } else {
                JsonArray cartItemsArray = new JsonArray();

                for (Cart cart : cartList) {
                    JsonObject cartJson = new JsonObject();
                    cartJson.addProperty("qty", cart.getQty());

                    Product product = cart.getProduct();

                    if (product != null) {
                        JsonObject productJson = new JsonObject();
                        productJson.addProperty("id", product.getId());
                        productJson.addProperty("title", product.getTitle());
                        productJson.addProperty("price", product.getPrice());
                        productJson.addProperty("qty", product.getQty());

                        cartJson.add("product", productJson);
                    }

                    cartItemsArray.add(cartJson);
                }

                res.addProperty("status", true);
                res.addProperty("message", "Cart items successfully loaded.");
                res.add("cartItems", cartItemsArray);
            }

        } catch (Exception e) {
            res.addProperty("message", "Error loading cart.");
            e.printStackTrace();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(res));
    }
}
