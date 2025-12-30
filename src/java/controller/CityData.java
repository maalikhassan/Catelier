package controller;

import com.google.gson.Gson;
import hibernate.City;
import hibernate.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Criteria;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "CityData", urlPatterns = {"/CityData"})
public class CityData extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c = s.createCriteria(City.class);
        List<City> cities = c.list();

        s.close();

        Gson gson = new Gson();
        String cityJson = gson.toJson(cities);
        response.setContentType("application/json");
        response.getWriter().write(cityJson);
    }
}
