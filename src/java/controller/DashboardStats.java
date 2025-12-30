package controller;

import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Orders;
import hibernate.User;
import hibernate.OrderStatus;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@WebServlet("/DashboardStats")
public class DashboardStats extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();

        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();

            // ----- DAILY SALES (orders created today) -----
            LocalDate today = LocalDate.now();
            Date startOfToday = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());

            Criteria dailySalesCriteria = session.createCriteria(Orders.class);
            dailySalesCriteria.add(Restrictions.ge("created_at", startOfToday));
            int dailySales = dailySalesCriteria.list().size();

            // ----- WEEKLY NEW USERS (users created in last 7 days) -----
            LocalDate lastWeek = today.minusDays(6);
            Date startOfWeek = Date.from(lastWeek.atStartOfDay(ZoneId.systemDefault()).toInstant());

            Criteria weeklyUsersCriteria = session.createCriteria(User.class);
            weeklyUsersCriteria.add(Restrictions.ge("created_at", startOfWeek));
            int weeklyUsers = weeklyUsersCriteria.list().size();

            // ----- PENDING ORDERS (order_status.id = 1) -----
            Criteria pendingOrdersCriteria = session.createCriteria(Orders.class);
            pendingOrdersCriteria.createAlias("order_status", "os");
            pendingOrdersCriteria.add(Restrictions.eq("os.id", 1));
            int pendingOrders = pendingOrdersCriteria.list().size();

            // ----- JSON Response -----
            JsonObject json = new JsonObject();
            json.addProperty("dailySales", dailySales);
            json.addProperty("weeklyUsers", weeklyUsers);
            json.addProperty("pendingOrders", pendingOrders);

            out.print(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Server Error\"}");
        } finally {
            if (session != null) session.close();
            out.flush();
            out.close();
        }
    }
}
