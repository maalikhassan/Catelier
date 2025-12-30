package controller;

import com.google.gson.*;
import hibernate.*;
import model.Mail;
import org.hibernate.*;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet(name = "Checkout", urlPatterns = {"/Checkout"})
public class Checkout extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        JsonObject res = new JsonObject();
        res.addProperty("status", false);
        response.setContentType("application/json");

        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                res.addProperty("message", "User not logged in.");
                response.getWriter().write(res.toString());
                return;
            }

            // Get selected products from request
            String productsJson = request.getParameter("products");
            if (productsJson == null || productsJson.isEmpty()) {
                res.addProperty("message", "No products provided.");
                response.getWriter().write(res.toString());
                return;
            }

            JsonArray productsArray = JsonParser.parseString(productsJson).getAsJsonArray();
            List<Integer> selectedProductIds = new ArrayList<>();
            Map<Integer, Integer> productQtyMap = new HashMap<>();

            for (JsonElement el : productsArray) {
                JsonObject obj = el.getAsJsonObject();
                int productId = obj.get("productId").getAsInt();
                int qty = obj.get("qty").getAsInt();
                selectedProductIds.add(productId);
                productQtyMap.put(productId, qty);
            }

            Session hibSession = HibernateUtil.getSessionFactory().openSession();

            Criteria cartCriteria = hibSession.createCriteria(Cart.class);
            cartCriteria.add(Restrictions.eq("user", user));
            cartCriteria.add(Restrictions.in("product.id", selectedProductIds));
            List<Cart> cartList = cartCriteria.list();

            if (cartList == null || cartList.isEmpty()) {
                res.addProperty("message", "Selected products not found in cart.");
                hibSession.close();
                response.getWriter().write(res.toString());
                return;
            }

            // Collect other form data
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String lineOne = request.getParameter("lineOne");
            String lineTwo = request.getParameter("lineTwo");
            String postalCode = request.getParameter("postalCode");
            int cityId = Integer.parseInt(request.getParameter("cityId"));
            String shippingType = request.getParameter("shippingType");

            double shippingCost = "express".equalsIgnoreCase(shippingType) ? 400 : 300;

            int attempts = 0;
            boolean success = false;
            double total = 0;
            List<Map<String, Object>> productDetails = new ArrayList<>();

            while (attempts < 3 && !success) {
                Transaction tx = null;
                try {
                    hibSession.clear();
                    tx = hibSession.beginTransaction();

                    City city = (City) hibSession.get(City.class, cityId);

                    List<Address> addresses = hibSession.createCriteria(Address.class)
                            .add(Restrictions.eq("user", user))
                            .add(Restrictions.eq("lineOne", lineOne))
                            .add(Restrictions.eq("lineTwo", lineTwo))
                            .add(Restrictions.eq("postalCode", postalCode))
                            .add(Restrictions.eq("city", city))
                            .setMaxResults(1)
                            .list();

                    Address address;
                    if (addresses.isEmpty()) {
                        address = new Address();
                        address.setUser(user);
                        address.setLineOne(lineOne);
                        address.setLineTwo(lineTwo);
                        address.setPostalCode(postalCode);
                        address.setCity(city);
                        hibSession.save(address);
                    } else {
                        address = addresses.get(0);
                    }

                    Orders order = new Orders();
                    order.setUser(user);
                    order.setCreated_at(new Date());
                    order.setAddress(address);
                    OrderStatus status = (OrderStatus) hibSession.get(OrderStatus.class, 1); // Pending
                    order.setOrder_status(status);
                    hibSession.save(order);

                    ShippingDetails sd = new ShippingDetails();
                    sd.setOrders(order);
                    sd.setFirst_name(firstName);
                    sd.setLast_name(lastName);
                    sd.setLine_1(lineOne);
                    sd.setLine_2(lineTwo);
                    sd.setPostalcode(postalCode);
                    sd.setCity(city);

                    for (Cart cart : cartList) {
                        int orderedQty = productQtyMap.get(cart.getProduct().getId());

                        OrderItems oi = new OrderItems();
                        oi.setOrders(order);
                        oi.setProduct(cart.getProduct());
                        oi.setQty(orderedQty);

                        DeliveryType dt = (DeliveryType) hibSession.get(DeliveryType.class,
                                "express".equalsIgnoreCase(shippingType) ? 2 : 1);
                        oi.setDelivery_type(dt);
                        hibSession.save(oi);

                        Product p = cart.getProduct();
                        int newQty = p.getQty() - orderedQty;
                        if (newQty < 0) {
                            throw new RuntimeException("Insufficient stock for product: " + p.getTitle());
                        }
                        p.setQty(newQty);
                        hibSession.update(p);

                        double itemTotal = p.getPrice() * orderedQty;
                        total += itemTotal;

                        Map<String, Object> itemData = new HashMap<>();
                        itemData.put("name", p.getTitle());
                        itemData.put("qty", orderedQty);
                        productDetails.add(itemData);

                        hibSession.delete(cart); // Remove only ordered item from cart
                    }

                    sd.setTotal(total);
                    sd.setShipping_cost(shippingCost);
                    sd.setGross_amount(total + shippingCost);
                    hibSession.save(sd);

                    tx.commit();
                    success = true;

                } catch (Exception e) {
                    if (tx != null) tx.rollback();
                    attempts++;
                    if (attempts >= 3) {
                        res.addProperty("message", "Checkout failed: " + e.getMessage());
                        hibSession.close();
                        response.getWriter().write(res.toString());
                        return;
                    }
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException ignored) {}
                }
            }

            hibSession.close();

            res.addProperty("status", true);
            res.addProperty("message", "Order placed successfully.");
            response.getWriter().write(res.toString());

            // Send order confirmation email
            String userEmail = user.getEmail();
            String fullName = firstName + " " + lastName;
            double finalTotal = total;
            double finalShippingCost = shippingCost;
            double finalGross = total + shippingCost;

            new Thread(() -> {
                StringBuilder itemsTable = new StringBuilder();
                itemsTable.append("<table style='width: 100%; border-collapse: collapse; margin-bottom: 30px;'>");
                itemsTable.append("<tr style='background-color: #eee;'><th style='padding: 10px;'>Product</th><th style='padding: 10px;'>Qty</th></tr>");

                for (Map<String, Object> item : productDetails) {
                    itemsTable.append("<tr><td style='padding: 8px; border-bottom: 1px solid #ccc;'>")
                            .append(item.get("name"))
                            .append("</td><td style='padding: 8px; border-bottom: 1px solid #ccc;'>")
                            .append(item.get("qty"))
                            .append("</td></tr>");
                }
                itemsTable.append("</table>");

                String htmlContent = "<!DOCTYPE html>" +
                        "<html><head><meta charset='UTF-8'><title>Order Confirmation</title></head>" +
                        "<body style='background-color:#F9F6F3; font-family: Inter, sans-serif; color: #2c2c2c; padding: 30px;'>" +
                        "<div style='max-width: 600px; margin: auto; background-color: white; border: 1px solid #e5e5e5; border-radius: 12px; " +
                        "box-shadow: 0 0 10px rgba(0,0,0,0.05); padding: 40px;'>" +

                        "<h2 style='font-family: Cormorant Garamond, serif; font-size: 28px;'>Thanks for Your Order, " + fullName + "!</h2>" +
                        "<p style='font-size: 16px;'>Here are the details of your Catelier order:</p>" +

                        itemsTable.toString() +

                        "<table style='width: 100%; font-size: 16px;'>" +
                        "<tr><td><strong>Order Total:</strong></td><td>Rs. " + String.format("%.2f", finalTotal) + "</td></tr>" +
                        "<tr><td><strong>Shipping Cost:</strong></td><td>Rs. " + String.format("%.2f", finalShippingCost) + "</td></tr>" +
                        "<tr><td><strong>Gross Amount:</strong></td><td><strong>Rs. " + String.format("%.2f", finalGross) + "</strong></td></tr>" +
                        "</table>" +
                        "<p style='font-size: 14px; color: #666;'>You'll receive another email once your package is on its way.</p>" +
                        "<p style='margin-top: 30px; font-size: 12px; color: #999;'>&copy; 2025 Catelier. All rights reserved.</p>" +
                        "</div></body></html>";

                Mail.sendMail(userEmail, "Your Catelier Order Confirmation", htmlContent);
            }).start();

        } catch (Exception e) {
            res.addProperty("message", "Checkout failed: " + e.getMessage());
            response.getWriter().write(res.toString());
        }
    }
}
