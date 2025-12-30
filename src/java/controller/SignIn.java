
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Dell
 */
@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        Gson gson = new Gson();
        JsonObject signIn = gson.fromJson(request.getReader(), JsonObject.class);
        
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);
        
        String email = signIn.get("email").getAsString();
        String password = signIn.get("password").getAsString();
        
        System.out.println(email);
        System.out.println(password);
        if(email.isEmpty()){
            responseObject.addProperty("message", "Email Name can not be empty!");
        }else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email!");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password can not be empty!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            
            Criteria c = s.createCriteria(User.class);
            
            Criterion crt1 = Restrictions.eq("email", email);
            Criterion crt2 = Restrictions.eq("password", password);
            
            c.add(crt1);
            c.add(crt2);
            
            if (c.list().isEmpty()) {
            responseObject.addProperty("message", "Invalid credintials!");    
            } else{

            User u = (User) c.list().get(0);
            responseObject.addProperty("status", Boolean.TRUE);
            
            HttpSession ses = request.getSession();
            
            if(!u.getVerification().equals("Verified")){ //not verified
                
            ses.setAttribute("email", email);
            responseObject.addProperty("message", "1");  //1 = not verified
                
            }else{ //verified
                
            ses.setAttribute("user", u);
            responseObject.addProperty("message", "2");  //2 = verified,can send to home
            }
        }
            s.close();
        }    
        
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }
  
    
    
}
