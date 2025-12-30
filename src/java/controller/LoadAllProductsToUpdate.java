package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import org.hibernate.Session;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.hibernate.Criteria;

@WebServlet("/LoadAllProductsToUpdate")
public class LoadAllProductsToUpdate extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject json = new JsonObject();
        JsonArray productArray = new JsonArray();

        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(Product.class);
            List<Product> productList = criteria.list();

            for (Product p : productList) {
            JsonObject productJson = new JsonObject();

            productJson.addProperty("id", p.getId());
            productJson.addProperty("name", p.getTitle());
            productJson.addProperty("description", p.getDescription());
            productJson.addProperty("price", p.getPrice());
            productJson.addProperty("qty", p.getQty());

            if (p.getCategory() != null) {
                productJson.addProperty("category", p.getCategory().getName());
                productJson.addProperty("categoryId", p.getCategory().getId());
            } else {
                productJson.addProperty("category", "Uncategorized");
                productJson.addProperty("categoryId", 0);
            }

            String imagePath = "product-images/" + p.getId() + "/image1.jpg";
            productJson.addProperty("image", imagePath);

    productArray.add(productJson);
}

            json.addProperty("status", true);
            json.add("products", productArray);

        } catch (Exception e) {
            e.printStackTrace();
            json.addProperty("status", false);
            json.addProperty("message", "Failed to load products: " + e.getMessage());
        } finally {
            if (session != null) session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(json.toString());
    }
}