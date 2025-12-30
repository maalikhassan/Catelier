package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.*;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet("/OrderHistory")
public class OrderHistory extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        try {
            HttpSession session = request.getSession(false);
            User user = (User) session.getAttribute("user");

            if (user == null) {
                res.addProperty("message", "Please sign in to view order history.");
                response.getWriter().write(res.toString());
                return;
            }

            Session hibSession = HibernateUtil.getSessionFactory().openSession();
            Criteria orderCriteria = hibSession.createCriteria(Orders.class)
                    .add(Restrictions.eq("user", user))
                    .addOrder(Order.desc("created_at"));

            List<Orders> ordersList = orderCriteria.list();
            JsonArray ordersArray = new JsonArray();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (Orders order : ordersList) {
                List<OrderItems> orderItems = hibSession.createCriteria(OrderItems.class)
                        .add(Restrictions.eq("orders", order))
                        .list();

                int itemCount = orderItems.size();
                int totalQty = 0;
                double totalBeforeShipping = 0.0;

                JsonArray itemsArray = new JsonArray();

                for (OrderItems oi : orderItems) {
                    JsonObject itemObj = new JsonObject();
                    itemObj.addProperty("title", oi.getProduct().getTitle());
                    itemObj.addProperty("qty", oi.getQty());
                    itemsArray.add(itemObj);

                    totalQty += oi.getQty();
                    totalBeforeShipping += oi.getProduct().getPrice() * oi.getQty();
                }

                ShippingDetails sd = (ShippingDetails) hibSession.createCriteria(ShippingDetails.class)
                        .add(Restrictions.eq("orders", order))
                        .uniqueResult();

                JsonObject orderObj = new JsonObject();
                orderObj.addProperty("orderId", order.getId());
                orderObj.addProperty("orderDate", sdf.format(order.getCreated_at()));
                orderObj.add("items", itemsArray);
                orderObj.addProperty("itemCount", itemCount);
                orderObj.addProperty("totalQty", totalQty);
                orderObj.addProperty("totalBeforeShipping", totalBeforeShipping);
                orderObj.addProperty("shippingCost", sd.getShipping_cost());
                orderObj.addProperty("grossAmount", sd.getGross_amount());

                // Order status - get from Orders
            OrderStatus status = order.getOrder_status(); // ✅ Correct: directly from the order
            orderObj.addProperty("status", status.getValue());


                ordersArray.add(orderObj);
            }

            hibSession.close();

            res.add("orders", ordersArray);
            res.addProperty("status", true);

        } catch (Exception e) {
            res.addProperty("message", "Error: " + e.getMessage());
        }

        response.setContentType("application/json");
        response.getWriter().write(res.toString());
    }


}
