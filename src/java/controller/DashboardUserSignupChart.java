package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.IntegerType;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/DashboardUserSignupChart")
public class DashboardUserSignupChart extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();

        List<Object[]> results = session.createCriteria(User.class)
            .setProjection(Projections.projectionList()
                .add(Projections.sqlGroupProjection(
                        "month(registered_at) as month",
                        "month(registered_at)",
                        new String[]{"month"},
                        new org.hibernate.type.Type[]{IntegerType.INSTANCE}))
                .add(Projections.rowCount()))
            .list();

        session.close();

        Map<Integer, Long> monthMap = new HashMap<>();
        for (Object[] row : results) {
            monthMap.put((Integer) row[0], (Long) row[1]);
        }

        String[] labels = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        List<Long> values = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            values.add(monthMap.getOrDefault(i, 0L));
        }

        JsonObject json = new JsonObject();
        json.add("labels", new Gson().toJsonTree(Arrays.asList(labels)));
        json.add("values", new Gson().toJsonTree(values));

        response.setContentType("application/json");
        response.getWriter().write(json.toString());
    }
}
