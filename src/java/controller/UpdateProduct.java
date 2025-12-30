package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.util.Date;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet("/UpdateProduct")
@MultipartConfig
public class UpdateProduct extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject json = new JsonObject();
        json.addProperty("status", false);

        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String qtyStr = request.getParameter("qty");
        String categoryIdStr = request.getParameter("categoryId");
        
        if (idStr == null || idStr.trim().isEmpty() ||
        name == null || name.trim().isEmpty() ||
        description == null || description.trim().isEmpty() ||
        priceStr == null || priceStr.trim().isEmpty() ||
        qtyStr == null || qtyStr.trim().isEmpty() ||
        categoryIdStr == null || categoryIdStr.trim().isEmpty()) {

        json.addProperty("message", "All fields are required.");
        sendJson(response, json);
        return;
       }


        try {
            int id = Integer.parseInt(idStr);
            double price = Double.parseDouble(priceStr);
            int qty = Integer.parseInt(qtyStr);

            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();

            Product product = (Product) session.get(Product.class, id);
            if (product == null) {
                json.addProperty("message", "Product not found.");
                sendJson(response, json);
                return;
            }

            Category category = (Category) session.get(Category.class, Integer.parseInt(categoryIdStr));

            product.setTitle(name.trim());
            product.setDescription(description.trim());
            product.setPrice(price);
            product.setQty(qty);
            product.setCategory(category);

            session.update(product);
            tx.commit();


           
            json.addProperty("status", true);
            json.addProperty("message", "Product updated");

            session.close();

        } catch (Exception e) {
            e.printStackTrace();
            json.addProperty("message", "Update failed: " + e.getMessage());
        }

        sendJson(response, json);
    }

   
    private void sendJson(HttpServletResponse response, JsonObject json) throws IOException {
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }
}

