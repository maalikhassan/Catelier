
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Dell
 */
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = user.get("firstName").getAsString();
        String lastName = user.get("lastName").getAsString();
        final String email = user.get("email").getAsString();
        String password = user.get("password").getAsString();
       
        
        System.out.println(firstName);
        System.out.println(lastName);
        System.out.println(email);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First Name can not be empty!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last Name can not be empty!");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Email Name can not be empty!");
        }else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email!");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password can not be empty!");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "password has to be min 8 char long and "
                    + "contain Upper,lowercase,special characters!");
        } 
            else {
            //hibernate save
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));
            
            if (!criteria.list().isEmpty()) {
            responseObject.addProperty("message", "User with this email already exists!");    
            } else{

            User u = new User();
            u.setFirst_name(firstName);
            u.setLast_name(lastName);
            u.setEmail(email);
            u.setPassword(password);

            //verification
            final String verificationCode = Util.generateCode();
            u.setVerification(verificationCode);

            u.setCreated_at(new Date());
            s.save(u);
            s.beginTransaction().commit();
            //hibernate save

                //send mail
//            new Thread(new Runnable() {
//                @Override
//                public void run() {
//                    Mail.sendMail(email, "Catelier - Verification Code:", "<h1>" + verificationCode + "</h1>");
//                    
//                }
//            }).start();
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String htmlContent = "<!DOCTYPE html>" +
"<html>" +
"<head><meta charset='UTF-8'><title>Catelier Verification</title></head>" +
"<body style='background-color:#F9F6F3; font-family: Inter, sans-serif; color: #2c2c2c; padding: 30px;'>" +
    "<div style='max-width: 600px; margin: auto; background-color: white; border: 1px solid #e5e5e5; border-radius: 12px; " +
    "box-shadow: 0 0 10px rgba(0,0,0,0.05); padding: 40px; text-align: center;'>" +

        "<h2 style='font-family: Cormorant Garamond, serif; font-size: 28px; margin-bottom: 10px;'>Welcome to Catelier!</h2>" +

        "<p style='font-size: 16px; margin-bottom: 30px;'>You're one step away from joining our cozy cat-themed store. " +
        "Use the verification code below to complete your registration:</p>" +

        "<div style='font-size: 24px; font-weight: bold; background-color: #B89A7A; color: white; padding: 15px 30px; " +
        "display: inline-block; border-radius: 10px; margin-bottom: 30px;'>" +
        verificationCode +
        "</div>" +

        "<p style='font-size: 14px; color: #666;'>If you did not request this code, you can safely ignore this email.</p>" +
        "<p style='margin-top: 30px; font-size: 12px; color: #999;'>&copy; 2025 Catelier. All rights reserved.</p>" +
    "</div>" +
"</body>" +
"</html>";


                        Mail.sendMail(email, "Catelier - Verification Code", htmlContent);
                    }
                }).start();

            
            //session management
            HttpSession ses = request.getSession();
            ses.setAttribute("email", email);
            
            //session management
            
            responseObject.addProperty("status", Boolean.TRUE);
            responseObject.addProperty("message", "Registration success.Please check your "
                    + "email for the verification code");   
            }
            s.close();
        } 

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
