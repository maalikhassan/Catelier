package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Product;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import org.hibernate.Session;
import org.hibernate.Transaction;

@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
@MultipartConfig
public class SaveProduct extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject json = new JsonObject();
        json.addProperty("status", false);

        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String qtyStr = request.getParameter("qty");
        String category = request.getParameter("categoryId");
        
        System.out.println("Name: " + name);
        System.out.println("Price: " + description);
System.out.println("Price: " + priceStr);
System.out.println("Qty: " + qtyStr);
System.out.println("Category: " + category);


        if (name == null || name.trim().isEmpty()) {
            json.addProperty("message", "Product name is required");
            sendResponse(response, json);
            return;
        }

        double price;
        int qty;
        try {
            price = Double.parseDouble(priceStr);
            qty = Integer.parseInt(qtyStr);
        } catch (Exception e) {
            json.addProperty("message", "Invalid number format for price, discount or qty");
            sendResponse(response, json);
            return;
        }

        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            Category categoryStr = (Category) session.get(Category.class, Integer.parseInt(category));

            Product p = new Product();
            p.setTitle(name.trim());
            p.setDescription(description.trim());
            p.setPrice(price);
            p.setQty(qty);
            p.setCategory(categoryStr);
            p.setCreated_at(new Date());

            session.save(p); // Save product first to get ID
            tx.commit();

            int productId = p.getId(); // Get auto-generated ID

            // ✅ Absolute image path on your system
            String baseImagePath = getServletContext().getRealPath("/product-images");
            String uploadPath = baseImagePath + File.separator + productId;

            File dir = new File(uploadPath);
            if (!dir.exists()) dir.mkdirs();

            saveImage(request.getPart("img1"), uploadPath, "image1.jpg");
            saveImage(request.getPart("img2"), uploadPath, "image2.jpg");
            saveImage(request.getPart("img3"), uploadPath, "image3.jpg");

            json.addProperty("status", true);
            json.addProperty("message", "Product saved successfully");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            json.addProperty("message", "Error saving product: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) session.close();
        }

        sendResponse(response, json);
    }

    private void saveImage(Part part, String uploadPath, String fileName) throws IOException {
        if (part != null && part.getSize() > 0) {
            File file = new File(uploadPath, fileName);
            try (InputStream input = part.getInputStream();
                 FileOutputStream output = new FileOutputStream(file)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
            }
        }
    }

    private void sendResponse(HttpServletResponse response, JsonObject json) throws IOException {
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }
}
