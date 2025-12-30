package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        String id = request.getParameter("id");
        if (id != null && id.matches("\\d+")) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();

            try {
                Product product = (Product) session.get(Product.class, Integer.valueOf(id));
                if (product != null) {
                    res.addProperty("status", true);
                    res.add("product", gson.toJsonTree(product));
                } else {
                    res.addProperty("message", "Product not found");
                }
            } catch (Exception e) {
                res.addProperty("message", "Something went wrong");
            } finally {
                session.close();
            }
        } else {
            res.addProperty("message", "Invalid product ID");
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(res));
    }
}
