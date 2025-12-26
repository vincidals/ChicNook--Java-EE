package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.User_DTO;
import entity.Address;
import entity.Order_Item;
import entity.Orders;
import entity.User;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import model.HibernateUtil;

@WebServlet(name = "LoadConfirmation", urlPatterns = {"/LoadConfirmation"})
public class LoadConfirmation extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseJsonObject = new JsonObject();
        responseJsonObject.addProperty("success", false);

        // Read request data
        String orderId = request.getReader().readLine();
        if (orderId == null || orderId.isEmpty()) {
            responseJsonObject.addProperty("message", "Order ID is required.");
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseJsonObject));
            return;
        }

        HttpSession session = request.getSession();
        Session hibernateSession = null;
        Transaction transaction = null;

        try {
            hibernateSession = HibernateUtil.getSessionFactory().openSession();
            transaction = hibernateSession.beginTransaction();

            // Fetch the order based on the orderId
            Criteria criteria = hibernateSession.createCriteria(Orders.class);
            criteria.add(Restrictions.eq("id", Integer.parseInt(orderId)));
            Orders order = (Orders) criteria.uniqueResult();

            if (order == null) {
                responseJsonObject.addProperty("message", "Order not found.");
                response.setContentType("application/json");
                response.getWriter().write(gson.toJson(responseJsonObject));
                return;
            }

            // Fetch related data: User, Billing Address, Shipping Address, and Items
            User user = order.getUser();
            Address billingAddress = order.getAddress(); // Assuming this is the billing address
            Address shippingAddress = order.getAddress(); // Assuming this is a different address for shipping
            List<Order_Item> orderItems = hibernateSession.createCriteria(Order_Item.class)
                    .add(Restrictions.eq("order", order))
                    .list();

            double subtotal = 0.0;
            double shippingCost = (shippingAddress.getCity().getId() == 3) ? 1000 : 1500; // City-specific shipping cost
            StringBuilder itemsList = new StringBuilder();

            for (Order_Item item : orderItems) {
                subtotal += item.getProduct().getPrice() * item.getQty();
                itemsList.append(item.getProduct().getTitle()).append(" x").append(item.getQty()).append(", ");
            }

            // Calculating total cost
            double total = subtotal + shippingCost;

            // Building the response JSON object
            JsonObject orderInfo = new JsonObject();
            orderInfo.addProperty("id", order.getId());
            orderInfo.addProperty("date_time", order.getDate_time().toString());

            JsonObject orderDetails = new JsonObject();
            orderDetails.addProperty("subtotal", subtotal);
            orderDetails.addProperty("shippingCost", shippingCost);
            orderDetails.addProperty("total", total);

            JsonObject billing = new JsonObject();
            billing.addProperty("line1", billingAddress.getLine1());
            billing.addProperty("city", billingAddress.getCity().getName());
            billing.addProperty("postal_code", billingAddress.getPostal_code());

            JsonObject shipping = new JsonObject();
            shipping.addProperty("line1", shippingAddress.getLine1());
            shipping.addProperty("city", shippingAddress.getCity().getName());
            shipping.addProperty("postal_code", shippingAddress.getPostal_code());

            // Order items information
            JsonObject items = new JsonObject();
            items.addProperty("itemsList", itemsList.toString());

            // Put everything together
            responseJsonObject.addProperty("success", true);
            responseJsonObject.add("orderInfo", orderInfo);
            responseJsonObject.add("orderDetails", orderDetails);
            responseJsonObject.add("billingAddress", billing);
            responseJsonObject.add("shippingAddress", shipping);
            responseJsonObject.add("orderItems", items);

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            responseJsonObject.addProperty("message", "An error occurred while fetching order details.");
            e.printStackTrace();
        } finally {
            if (hibernateSession != null) {
                hibernateSession.close();
            }
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseJsonObject));
        }
    }
}


