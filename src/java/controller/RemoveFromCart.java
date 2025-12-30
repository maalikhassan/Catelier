package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "RemoveFromCart", urlPatterns = {"/RemoveFromCart"})
public class RemoveFromCart extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // Set JSON response headers right away
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String prId = request.getParameter("prId");
        Gson gson = new Gson();
        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        if (prId == null || prId.trim().isEmpty()) {
            res.addProperty("message", "Product Id is required.");
        } else if (!prId.matches("\\d+")) {
            res.addProperty("message", "Invalid product Id.");
        } else {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("user");
            int productId = Integer.parseInt(prId);

            if (user != null) {
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session hibSession = sf.openSession();
                Transaction tr = hibSession.beginTransaction();

                try {
                    Criteria c = hibSession.createCriteria(Cart.class);
                    c.add(Restrictions.eq("user", user));
                    Product product = (Product) hibSession.get(Product.class, productId);
                    if (product == null) {
                        res.addProperty("message", "Product not found.");
                    } else {
                        c.add(Restrictions.eq("product", product));
                        Cart cart = (Cart) c.uniqueResult();
                        if (cart != null) {
                            hibSession.delete(cart);
                            tr.commit();
                            res.addProperty("status", true);
                            res.addProperty("message", "Item removed from cart.");
                        } else {
                            res.addProperty("message", "Cart item not found.");
                        }
                    }
                } catch (Exception e) {
                    if (tr != null) tr.rollback();
                    res.addProperty("message", "Error removing item: " + e.getMessage());
                } finally {
                    hibSession.close();
                }
            } else {
                ArrayList<Cart> sessionCart = (ArrayList<Cart>) session.getAttribute("sessionCart");
                if (sessionCart == null) {
                    res.addProperty("message", "Cart is empty.");
                } else {
                    boolean removed = sessionCart.removeIf(cartItem -> cartItem.getProduct().getId() == productId);
                    if (removed) {
                        session.setAttribute("sessionCart", sessionCart);
                        res.addProperty("status", true);
                        res.addProperty("message", "Item removed from cart (session).");
                    } else {
                        res.addProperty("message", "Item not found in cart.");
                    }
                }
            }
        }

        response.getWriter().write(gson.toJson(res));
    }
}
