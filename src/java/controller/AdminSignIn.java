package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name = "AdminSignIn", urlPatterns = {"/AdminSignIn"})
public class AdminSignIn extends HttpServlet {

    private static final String ADMIN_EMAIL = "maalik@gmail.com";
    private static final String ADMIN_PASSWORD = "12345";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject userInput = gson.fromJson(request.getReader(), JsonObject.class);
        String email = userInput.get("email").getAsString();
        String password = userInput.get("password").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (email == null || email.isEmpty()) {
            responseObject.addProperty("message", "Email cannot be empty!");
        } else if (password == null || password.isEmpty()) {
            responseObject.addProperty("message", "Password cannot be empty!");
        } else if (ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(password)) {
            HttpSession session = request.getSession();
            session.setAttribute("admin", email);  
            responseObject.addProperty("status", true);
        } else {
            responseObject.addProperty("message", "Invalid admin email or password!");
        }

        String jsonResponse = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(jsonResponse);
    }
}
