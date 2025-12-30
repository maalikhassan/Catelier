package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Category;

import hibernate.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "LoadProductData", urlPatterns = {"/LoadProductData"})
public class LoadProductData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        try {
            Criteria c1 = s.createCriteria(Category.class);
            List<Category> categoryList = c1.list();


         
            Gson gson = new Gson();
            responseObject.add("categoryList", gson.toJsonTree(categoryList));
            responseObject.addProperty("status", true);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            s.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(responseObject));
    
    }
}
