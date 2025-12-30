    package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import hibernate.User;
import hibernate.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Criteria;
import org.hibernate.criterion.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet("/LoadAllUsers")
public class LoadAllUsers extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject resultJson = new JsonObject();
        resultJson.addProperty("status", false); // Default

       
        Session session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = session.createCriteria(User.class);
            criteria.addOrder(Order.desc("created_at"));

            @SuppressWarnings("unchecked")
            List<User> users = criteria.list();

            JsonArray userArray = new JsonArray();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (User user : users) {
                JsonObject u = new JsonObject();
                u.addProperty("id", user.getId());
                u.addProperty("first_name", user.getFirst_name());
                u.addProperty("last_name", user.getLast_name());
                u.addProperty("email", user.getEmail());
                u.addProperty("created_at", sdf.format(user.getCreated_at()));
                userArray.add(u);
            }

            resultJson.add("users", userArray);
            resultJson.addProperty("status", true);


        sendJson(response, resultJson);
    }

    private void sendJson(HttpServletResponse response, JsonObject json) throws IOException {
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }
}
