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
import org.hibernate.criterion.Order;

@WebServlet(name = "LoadAllProducts", urlPatterns = {"/LoadAllProducts"})
public class LoadAllProducts extends HttpServlet {

    private static final int PRODUCTS_PER_PAGE = 12;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int page = 1;
        if (request.getParameter("page") != null) {
            try {
                page = Integer.parseInt(request.getParameter("page"));
                if (page < 1) page = 1;
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        Gson gson = new Gson();
        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        try {
            Criteria countCriteria = session.createCriteria(Product.class);
            int totalProducts = countCriteria.list().size();

            Criteria paginatedCriteria = session.createCriteria(Product.class);
            paginatedCriteria.setFirstResult((page - 1) * PRODUCTS_PER_PAGE);
            paginatedCriteria.setMaxResults(PRODUCTS_PER_PAGE);
            paginatedCriteria.addOrder(Order.desc("created_at"));

            @SuppressWarnings("unchecked")
            List<Product> products = paginatedCriteria.list();

            JsonArray productArray = new JsonArray();
            for (Product p : products) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", p.getId());
                obj.addProperty("title", p.getTitle());
                obj.addProperty("price", p.getPrice());
                productArray.add(obj);
            }

            result.addProperty("status", true);
            result.add("products", productArray);
            result.addProperty("total", totalProducts);
            result.addProperty("perPage", PRODUCTS_PER_PAGE);
            result.addProperty("currentPage", page);

        } catch (Exception e) {
            result.addProperty("message", "Error: " + e.getMessage());
        } finally {
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(result));
    }
}


