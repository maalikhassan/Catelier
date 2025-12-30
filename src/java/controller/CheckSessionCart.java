/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "CheckSessionCart", urlPatterns = {"/CheckSessionCart"})
public class CheckSessionCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            ArrayList<Cart> sessionCarts = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");

            if (sessionCarts != null && !sessionCarts.isEmpty()) {
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();
                Transaction tr = s.beginTransaction();

                try {
                    for (Cart sessionCart : sessionCarts) {
                        Product product = (Product) s.get(Product.class, sessionCart.getProduct().getId());

                        // Create fresh criteria for each loop iteration
                        Criteria c = s.createCriteria(Cart.class);
                        c.add(Restrictions.eq("user", user));
                        c.add(Restrictions.eq("product", product));

                        Cart dbCart = (Cart) c.uniqueResult();

                        if (dbCart == null) {
                            // Not in DB: save new cart item
                            sessionCart.setUser(user);
                            s.save(sessionCart);
                        } else {
                            // Already in DB: update quantity
                            int newQty = dbCart.getQty() + sessionCart.getQty();
                            if (newQty <= product.getQty()) {
                                dbCart.setQty(newQty);
                                s.update(dbCart);
                            }
                        }
                    }

                    tr.commit(); // commit once, after processing all items
                    request.getSession().setAttribute("sessionCart", null);

                } catch (Exception e) {
                    if (tr != null) tr.rollback();
                    e.printStackTrace();
                } finally {
                    s.close();
                }
            }
        }
    }
}
