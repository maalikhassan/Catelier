package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.*;
import org.hibernate.Session;
import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.hibernate.criterion.Projections;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import org.hibernate.criterion.Order;

@WebServlet("/LoadUserDetails")
public class LoadUserDetails extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject result = new JsonObject();
        result.addProperty("status", false);

        String idStr = request.getParameter("id");

        Session session = HibernateUtil.getSessionFactory().openSession();
            int userId = Integer.parseInt(idStr);

            // 1️⃣ Get user by ID
            Criteria userCriteria = session.createCriteria(User.class);
            userCriteria.addOrder(Order.desc("created_at"));
            userCriteria.setMaxResults(1);
            User user = (User) userCriteria.uniqueResult();


            if (user == null) {
                result.addProperty("message", "User not found");
                sendJson(response, result);
                return;
            }

            // Prepare user JSON
            JsonObject userJson = new JsonObject();
            userJson.addProperty("first_name", user.getFirst_name());
            userJson.addProperty("last_name", user.getLast_name());
            userJson.addProperty("email", user.getEmail());

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            userJson.addProperty("created_at", sdf.format(user.getCreated_at()));
            result.add("user", userJson);

            // 2️⃣ Get user addresses
            Criteria addrCriteria = session.createCriteria(Address.class);
            addrCriteria.add(Restrictions.eq("user", user));
            List<Address> addresses = addrCriteria.list();

            JsonArray addressArray = new JsonArray();
            for (Address addr : addresses) {
                JsonObject addrJson = new JsonObject();
                addrJson.addProperty("lineOne", addr.getLineOne());
                addrJson.addProperty("lineTwo", addr.getLineTwo());
                addrJson.addProperty("city", addr.getCity().getName());
                addrJson.addProperty("postalCode", addr.getPostalCode());
                addressArray.add(addrJson);
            }
            result.add("addresses", addressArray);

            // 3️⃣ Get total orders for user (using projections)
            Criteria orderCriteria = session.createCriteria(Orders.class);
            orderCriteria.add(Restrictions.eq("user", user));
            orderCriteria.setProjection(Projections.rowCount());
            Long orderCount = (Long) orderCriteria.uniqueResult();
            result.addProperty("totalOrders", orderCount != null ? orderCount : 0);

            result.addProperty("status", true);



        sendJson(response, result);
    }

    private void sendJson(HttpServletResponse response, JsonObject json) throws IOException {
        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }
}
