package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Product;
import hibernate.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/ProductBrandDistributionChartData")
public class ProductBrandDistributionChartData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        JsonObject result = new JsonObject();
        JsonArray labels = new JsonArray();
        JsonArray data = new JsonArray();
        Session session = HibernateUtil.getSessionFactory().openSession();

    
            Criteria criteria = session.createCriteria(Product.class, "product")
                    .createAlias("product.category", "category");

            criteria.setProjection(Projections.projectionList()
                    .add(Projections.groupProperty("category.name"))
                    .add(Projections.rowCount()));

            @SuppressWarnings("unchecked")
            List<Object[]> rows = criteria.list();

            for (Object[] row : rows) {
                String brandName = (row[0] != null) ? row[0].toString() : "Unknown";
                Long count = (Long) row[1];

                labels.add(brandName);
                data.add(count.intValue());
            }

            result.add("labels", labels);
            result.add("data", data);


        resp.setContentType("application/json");
        resp.getWriter().write(result.toString());
    }
}
