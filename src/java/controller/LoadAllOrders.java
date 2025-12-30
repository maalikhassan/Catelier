package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet("/LoadAllOrders")
public class LoadAllOrders extends HttpServlet {

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        Session session = HibernateUtil.getSessionFactory().openSession();
        response.setContentType("application/json");
        try {
            // Fetch all ShippingDetails linked to Orders
            Criteria shippingCriteria = session.createCriteria(ShippingDetails.class);
            List<ShippingDetails> shippingList = shippingCriteria.list();

            // Fetch all order statuses for dropdown
            Criteria statusCriteria = session.createCriteria(OrderStatus.class);
            List<OrderStatus> statuses = statusCriteria.list();

            JsonArray ordersArray = new JsonArray();
            JsonArray statusArray = new JsonArray();

            // Build status list
            for (OrderStatus status : statuses) {
                JsonObject s = new JsonObject();
                s.addProperty("id", status.getId());
                s.addProperty("value", status.getValue());
                statusArray.add(s);
            }

            for (ShippingDetails sd : shippingList) {
                Orders order = sd.getOrders();
                if (order == null) continue;

                JsonObject orderJson = new JsonObject();
                orderJson.addProperty("id", order.getId());
                orderJson.addProperty("customerName", sd.getFirst_name() + " " + sd.getLast_name());

                String formattedDate = order.getCreated_at() != null 
                    ? dateFormat.format(order.getCreated_at())
                    : "";
                orderJson.addProperty("createdAt", formattedDate);

                orderJson.addProperty("total", sd.getGross_amount());

                // Use status value from order_status relation
                OrderStatus orderStatus = order.getOrder_status();
                orderJson.addProperty("status", orderStatus != null ? orderStatus.getValue() : "Unknown");

                // Fetch order items for this order
                Criteria itemCriteria = session.createCriteria(OrderItems.class);
                itemCriteria.add(Restrictions.eq("orders", order));
                List<OrderItems> orderItems = itemCriteria.list();

                JsonArray itemArray = new JsonArray();
                for (OrderItems item : orderItems) {
                    JsonObject itemJson = new JsonObject();

                    String productTitle = item.getProduct() != null ? item.getProduct().getTitle() : "Unknown product";
                    itemJson.addProperty("productTitle", productTitle);
                    itemJson.addProperty("qty", item.getQty());

                    itemArray.add(itemJson);
                }
                orderJson.add("items", itemArray);

                ordersArray.add(orderJson);
            }

            JsonObject result = new JsonObject();
            result.add("orders", ordersArray);
            result.add("statusList", statusArray);

            response.getWriter().write(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Failed to load orders.\"}");
        } finally {
            session.close();
        }
    }
}
