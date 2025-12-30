package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.User;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.hibernate.*;

import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadUserAddresses", urlPatterns = {"/LoadUserAddresses"})
public class LoadUserAddresses extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        User u = (User) session.getAttribute("user");

        if (u == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.write("{\"error\": \"User not logged in\"}");
            return;
        }

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session hibSession = sf.openSession();

        try {
            Criteria criteria = hibSession.createCriteria(Address.class);
            criteria.add(Restrictions.eq("user", u));
            List<Address> addressList = criteria.list();

            JsonArray array = new JsonArray();

            for (Address address : addressList) {
                JsonObject obj = new JsonObject();
                obj.addProperty("line1", address.getLineOne());
                obj.addProperty("line2", address.getLineTwo());
                obj.addProperty("postalCode", address.getPostalCode());
                obj.addProperty("city", address.getCity().getName());
                array.add(obj);
            }

            out.write(array.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"error\": \"Failed to load addresses\"}");
        } finally {
            hibSession.close();
        }
    }
}
