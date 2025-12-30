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
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "ProductListServlet", urlPatterns = {"/ProductListServlet"})
public class ProductListServlet extends HttpServlet {

    private static final int PRODUCTS_PER_PAGE = 12;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int page = 1;
        String pageParam = request.getParameter("page");
        String sort = request.getParameter("sort");
        String categoryIdParam = request.getParameter("categoryId");

        if (pageParam != null && pageParam.matches("\\d+")) {
            page = Integer.parseInt(pageParam);
            if (page < 1) page = 1;
        }

        Gson gson = new Gson();
        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();

        try {
            Criteria countCriteria = session.createCriteria(Product.class);
            Criteria criteria = session.createCriteria(Product.class);

            // Apply category filter if provided
            if (categoryIdParam != null && categoryIdParam.matches("\\d+")) {
                int categoryId = Integer.parseInt(categoryIdParam);
                countCriteria.add(Restrictions.eq("category.id", categoryId));
                criteria.add(Restrictions.eq("category.id", categoryId));
            }

            // Total count after filter
            int totalProducts = countCriteria.list().size();

            // Pagination
            criteria.setFirstResult((page - 1) * PRODUCTS_PER_PAGE);
            criteria.setMaxResults(PRODUCTS_PER_PAGE);

            // Sorting
            if ("price_asc".equals(sort)) {
                criteria.addOrder(Order.asc("price"));
            } else if ("price_desc".equals(sort)) {
                criteria.addOrder(Order.desc("price"));
            } else if ("title_asc".equals(sort)) {
                criteria.addOrder(Order.asc("title"));
            } else if ("title_desc".equals(sort)) {
                criteria.addOrder(Order.desc("title"));
            } else {
                criteria.addOrder(Order.desc("created_at")); // Default: newest first
            }

            @SuppressWarnings("unchecked")
            List<Product> products = criteria.list();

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
