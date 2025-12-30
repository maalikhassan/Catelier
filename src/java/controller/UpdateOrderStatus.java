package controller;

import com.google.gson.JsonObject;
import hibernate.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/UpdateOrderStatus")
public class UpdateOrderStatus extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        response.setContentType("application/json");
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // Read JSON request body
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String jsonString = sb.toString();

            com.google.gson.JsonObject jsonObject = com.google.gson.JsonParser.parseString(jsonString).getAsJsonObject();
            int orderId = jsonObject.get("orderId").getAsInt();
            int statusId = jsonObject.get("statusId").getAsInt();

            tx = session.beginTransaction();

            // Load order
            Orders order = (Orders) session.get(Orders.class, orderId);
            if (order == null) {
                response.getWriter().write("{\"success\":false, \"message\":\"Order not found.\"}");
                return;
            }

            // Load new status
            OrderStatus newStatus = (OrderStatus) session.get(OrderStatus.class, statusId);
            if (newStatus == null) {
                response.getWriter().write("{\"success\":false, \"message\":\"Status not found.\"}");
                return;
            }

            // Update status and commit
            order.setOrder_status(newStatus);
            session.update(order);
            tx.commit();

            JsonObject result = new JsonObject();
            result.addProperty("success", true);
            result.addProperty("message", "Order status updated.");
            response.getWriter().write(result.toString());

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false, \"message\":\"Server error.\"}");
        } finally {
            session.close();
        }
    }
}
