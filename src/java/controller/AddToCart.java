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
import model.Util;
import org.hibernate.*;

import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String prId = request.getParameter("prId");
        String qtyStr = request.getParameter("qty");

        Gson gson = new Gson();
        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            res.addProperty("message", "Invalid product ID!");
        } else if (!Util.isInteger(qtyStr)) {
            res.addProperty("message", "Invalid product quantity!");
        } else {

            int productId = Integer.parseInt(prId);
            int quantity = Integer.parseInt(qtyStr);

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            try {
                Product product = (Product) s.get(Product.class, productId);

                if (product == null) {
                    res.addProperty("message", "Product not found.");
                } else {

                    HttpSession session = request.getSession();
                    User user = (User) session.getAttribute("user");

                    if (user != null) {
                        // Logged-in user: handle cart via database
                        Criteria c = s.createCriteria(Cart.class);
                        c.add(Restrictions.eq("user", user));
                        c.add(Restrictions.eq("product", product));

                        Cart cart = (Cart) c.uniqueResult();

                        if (cart == null) {
                            if (quantity <= product.getQty()) {
                                Cart newCart = new Cart();
                                newCart.setUser(user);
                                newCart.setProduct(product);
                                newCart.setQty(quantity);
                                s.save(newCart);

                                res.addProperty("status", true);
                                res.addProperty("message", "Product added to cart.");
                            } else {
                                res.addProperty("message", "Insufficient stock.");
                            }
                        } else {
                            int updatedQty = cart.getQty() + quantity;
                            if (updatedQty <= product.getQty()) {
                                cart.setQty(updatedQty);
                                s.update(cart);

                                res.addProperty("status", true);
                                res.addProperty("message", "Cart updated successfully.");
                            } else {
                                res.addProperty("message", "Insufficient stock.");
                            }
                        }

                        tr.commit();

                    } else {
                        // Guest user: handle cart in session
                        ArrayList<Cart> sessionCart = (ArrayList<Cart>) session.getAttribute("sessionCart");
                        if (sessionCart == null) sessionCart = new ArrayList<>();

                        Cart matched = null;
                        for (Cart c : sessionCart) {
                            if (c.getProduct() != null && c.getProduct().getId() == product.getId()) {
                                matched = c;
                                break;
                            }
                        }

                        if (matched != null) {
                            int updatedQty = matched.getQty() + quantity;
                            if (updatedQty <= product.getQty()) {
                                matched.setQty(updatedQty);
                                res.addProperty("status", true);
                                res.addProperty("message", "Cart updated (session).");
                            } else {
                                res.addProperty("message", "Insufficient stock.");
                            }
                        } else {
                            if (quantity <= product.getQty()) {
                                Cart tempCart = new Cart();
                                tempCart.setProduct(product);
                                tempCart.setQty(quantity);
                                tempCart.setUser(null); // Not logged in
                                sessionCart.add(tempCart);

                                res.addProperty("status", true);
                                res.addProperty("message", "Product added to cart.");
                            } else {
                                res.addProperty("message", "Insufficient stock.");
                            }
                        }

                        session.setAttribute("sessionCart", sessionCart);
                        if (tr.isActive()) tr.rollback(); // No DB changes, rollback
                    }
                }

            } catch (Exception e) {
                if (tr.isActive()) tr.rollback();
                e.printStackTrace();
                res.addProperty("message", "Server error: " + e.getMessage());
            } finally {
                s.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(res));
    }
}

