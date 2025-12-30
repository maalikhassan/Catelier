package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.*;
import model.Util;
import org.hibernate.*;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet(name = "MyAccount", urlPatterns = {"/MyAccount"})
public class MyAccount extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");

            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("firstName", user.getFirst_name());
            jsonResponse.addProperty("lastName", user.getLast_name());
            jsonResponse.addProperty("password", user.getPassword());

            String since = new SimpleDateFormat("MMM yyyy").format(user.getCreated_at());
            jsonResponse.addProperty("since", since);

            Session hibSession = HibernateUtil.getSessionFactory().openSession();
            Criteria addressCriteria = hibSession.createCriteria(Address.class);
            addressCriteria.add(Restrictions.eq("user", user));
            List<Address> addresses = addressCriteria.list();
            hibSession.close();

            if (!addresses.isEmpty()) {
                jsonResponse.add("addressList", new Gson().toJsonTree(addresses));
            }

            response.setContentType("application/json");
            response.getWriter().write(new Gson().toJson(jsonResponse));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject body = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = body.get("firstName").getAsString();
        String lastName = body.get("lastName").getAsString();
        String lineOne = body.get("lineOne").getAsString();
        String lineTwo = body.get("lineTwo").getAsString();
        String postalCode = body.get("postalCode").getAsString();
        int cityId = body.get("cityId").getAsInt();
        String currentPassword = body.get("currentPassword").getAsString();
        String newPassword = body.get("newPassword").getAsString();
        String confirmPassword = body.get("confirmPassword").getAsString();

        JsonObject res = new JsonObject();
        res.addProperty("status", false);

        if (firstName.isEmpty()) {
            res.addProperty("message", "First Name cannot be empty!");
        } else if (lastName.isEmpty()) {
            res.addProperty("message", "Last Name cannot be empty!");
        } else if (lineOne.isEmpty()) {
            res.addProperty("message", "Address Line One is required!");
        } else if (lineTwo.isEmpty()) {
            res.addProperty("message", "Address Line Two is required!");
        } else if (postalCode.isEmpty()) {
            res.addProperty("message", "Postal code is required!");
        } else if (!Util.isCodeValid(postalCode)) {
            res.addProperty("message", "Invalid postal code format!");
        } else if (cityId == 0) {
            res.addProperty("message", "Please select a city!");
        } else if (currentPassword.isEmpty()) {
            res.addProperty("message", "Current password is required!");
        } else if (!newPassword.isEmpty() && !Util.isPasswordValid(newPassword)) {
            res.addProperty("message", "New password is invalid!");
        } else if (!newPassword.isEmpty() && newPassword.equals(currentPassword)) {
            res.addProperty("message", "New password cannot be the same as the current password!");
        } else if (!confirmPassword.isEmpty() && !Util.isPasswordValid(confirmPassword)) {
            res.addProperty("message", "Confirm password is invalid!");
        } else if (!confirmPassword.equals(newPassword)) {
            res.addProperty("message", "Confirmed password does not match new password!");
        } else {
            HttpSession session = request.getSession();
            User sessionUser = (User) session.getAttribute("user");

            Session hibSession = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = hibSession.beginTransaction();

            Criteria userCriteria = hibSession.createCriteria(User.class);
            userCriteria.add(Restrictions.eq("email", sessionUser.getEmail()));
            User dbUser = (User) userCriteria.uniqueResult();

            dbUser.setFirst_name(firstName);
            dbUser.setLast_name(lastName);

            if (!confirmPassword.isEmpty()) {
                dbUser.setPassword(confirmPassword);
            }

            City city = (City) hibSession.get(City.class, cityId);

            Address address = new Address();
            address.setLineOne(lineOne);
            address.setLineTwo(lineTwo);
            address.setPostalCode(postalCode);
            address.setCity(city);
            address.setUser(dbUser);

            hibSession.merge(dbUser);
            hibSession.save(address);

            tx.commit();
            hibSession.close();

            session.setAttribute("user", dbUser);
            res.addProperty("status", true);
            res.addProperty("message", "Profile updated successfully!");
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(res));
    }
}
