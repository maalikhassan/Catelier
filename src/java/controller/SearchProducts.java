package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SearchProducts", urlPatterns = {"/SearchProducts"})
public class SearchProducts extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String query = request.getParameter("query");
        Gson gson = new Gson();
        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        if (query == null || query.trim().isEmpty()) {
            result.addProperty("message", "Search query required");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session session = sf.openSession();

            try {
                Criteria c = session.createCriteria(Product.class);
                c.add(Restrictions.ilike("title", query, MatchMode.ANYWHERE));
                List<Product> products = c.list();

                JsonArray array = new JsonArray();
                for (Product p : products) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("id", p.getId());
                    obj.addProperty("title", p.getTitle());
                    obj.addProperty("price", p.getPrice());
                    array.add(obj);
                }

                result.addProperty("status", true);
                result.add("products", array);

            } catch (Exception e) {
                result.addProperty("message", "Error: " + e.getMessage());
            } finally {
                session.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(result));
    }
}
