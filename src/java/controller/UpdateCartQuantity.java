package controller;

import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.*;
import org.hibernate.criterion.Restrictions;

@WebServlet("/UpdateCartQuantity")
public class UpdateCartQuantity extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        response.setContentType("application/json");
        JsonObject json = new JsonObject();

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            json.addProperty("status", false);
            json.addProperty("message", "User not logged in.");
            response.getWriter().write(json.toString());
            return;
        }

        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int delta = Integer.parseInt(request.getParameter("delta"));

            SessionFactory factory = HibernateUtil.getSessionFactory();
            Session hibernateSession = factory.openSession();
            Transaction tx = hibernateSession.beginTransaction();

            Criteria criteria = hibernateSession.createCriteria(Cart.class);
            criteria.add(Restrictions.eq("user", user));
            criteria.add(Restrictions.eq("product.id", productId));
            Cart cartItem = (Cart) criteria.uniqueResult();

            if (cartItem != null) {
                int newQty = cartItem.getQty() + delta;

                if (newQty < 1) {
                    newQty = 1;
                }

                cartItem.setQty(newQty);
                hibernateSession.update(cartItem);
                tx.commit();

                json.addProperty("status", true);
                json.addProperty("newQty", newQty);
            } else {
                json.addProperty("status", false);
                json.addProperty("message", "Cart item not found.");
            }

            hibernateSession.close();
        } catch (Exception e) {
            json.addProperty("status", false);
            json.addProperty("message", "Error: " + e.getMessage());
        }

        response.getWriter().write(json.toString());
    }
}
