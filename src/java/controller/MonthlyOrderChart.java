package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Orders;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@WebServlet("/MonthlyOrderChart")
public class MonthlyOrderChart extends HttpServlet {

  @Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    resp.setContentType("application/json");
    PrintWriter out = resp.getWriter();

    // Current date info
    LocalDate today = LocalDate.now(ZoneId.systemDefault());
    LocalDate startMonth = today.minusMonths(5).withDayOfMonth(1); // 6 months ago, start of month

    System.out.println("Today: " + today);
    System.out.println("Start month (6 months ago): " + startMonth);

    // Prepare last 6 months labels in format "YYYY-MM"
    List<String> last6Months = new ArrayList<>();
    Map<String, Integer> countsByMonth = new LinkedHashMap<>();
    for (int i = 0; i < 6; i++) {
        LocalDate month = startMonth.plusMonths(i);
        String label = month.toString().substring(0, 7); // e.g. "2025-08"
        System.out.println("Label month " + i + ": " + label);
        last6Months.add(label);
        countsByMonth.put(label, 0);
    }

    Session session = null;
    try {
        session = HibernateUtil.getSessionFactory().openSession();

        Criteria criteria = session.createCriteria(Orders.class, "o");

        // Group by year-month using SQL projection
        criteria.setProjection(
            Projections.projectionList()
                .add(Projections.sqlGroupProjection(
                    "DATE_FORMAT({alias}.created_at, '%Y-%m') as orderMonth",
                    "DATE_FORMAT({alias}.created_at, '%Y-%m')",
                    new String[]{"orderMonth"},
                    new org.hibernate.type.StringType[]{org.hibernate.type.StringType.INSTANCE}
                ))
                .add(Projections.rowCount())
        );

        // Filter orders created from the startMonth (start of month) to today
        Date start = Date.from(startMonth.atStartOfDay(ZoneId.systemDefault()).toInstant());
        System.out.println("Filtering orders from: " + start);
        criteria.add(Restrictions.ge("created_at", start));

        @SuppressWarnings("unchecked")
        List<Object[]> results = criteria.list();

        System.out.println("DB results size: " + results.size());

        // Fill countsByMonth map with DB data
        for (Object[] row : results) {
            String month = (String) row[0]; // e.g. "2025-08"
            Long count = (Long) row[1];

            System.out.println("DB Row - Month: " + month + ", Count: " + count);

            if (countsByMonth.containsKey(month)) {
                countsByMonth.put(month, count.intValue());
            }
        }

        // Build JSON response
        JsonObject json = new JsonObject();
        JsonArray labels = new JsonArray();
        JsonArray values = new JsonArray();

        for (String label : last6Months) {
            labels.add(label);
            values.add(countsByMonth.get(label));
        }

        System.out.println("Response labels: " + labels);
        System.out.println("Response values: " + values);

        json.add("labels", labels);
        json.add("values", values);

        out.print(json.toString());

    } catch (Exception e) {
        e.printStackTrace();
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"Internal server error\"}");
    } finally {
        if (session != null) session.close();
        out.flush();
        out.close();
    }
}
}