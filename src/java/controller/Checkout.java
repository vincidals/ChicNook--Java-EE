package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.User_DTO;
import entity.Address;
import entity.Cart;
import entity.Order_Item;
import entity.Order_Status;
import entity.Product;
import entity.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.HibernateUtil;
import model.PayHere;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "Checkout", urlPatterns = {"/Checkout"})
public class Checkout extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        JsonObject responseJsonObject = new JsonObject();
        responseJsonObject.addProperty("success", false);

        HttpSession httpSession = request.getSession();
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();

        try {
            // Check if user is signed in
            if (httpSession.getAttribute("user") != null) {
                User_DTO user_DTO = (User_DTO) httpSession.getAttribute("user");

                // Retrieve the user from the database
                Criteria criteria1 = session.createCriteria(User.class);
                criteria1.add(Restrictions.eq("email", user_DTO.getEmail()));
                User user = (User) criteria1.uniqueResult();

                // Check if the user has any addresses
                Criteria criteria2 = session.createCriteria(Address.class);
                criteria2.add(Restrictions.eq("user", user));
                criteria2.setMaxResults(1);

                if (criteria2.list().isEmpty()) {
                    // No address found; instruct user to add a new address
                    responseJsonObject.addProperty("content", "No address found. Please add a new address in your profile page to continue.");
                } else {
                    // Get the current address (if exists)
                    Address address = (Address) criteria2.list().get(0);
                    // Proceed with the checkout using the existing address
                    saveOrders(session, transaction, user, address, responseJsonObject);
                }
            } else {
                // User not signed in
                responseJsonObject.addProperty("content", "User not signed in.");
            }
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            responseJsonObject.addProperty("content", "An error occurred during checkout!. Please try again.");
            e.printStackTrace();
        } finally {
            // Commit the transaction only if it's not rolled back
            if (transaction != null && transaction.isActive()) {
                transaction.commit();
            }
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseJsonObject));
            if (session != null) {
                session.close();
            }
        }
    }

    private void saveOrders(Session session, Transaction transaction, User user, Address address, JsonObject responseJsonObject) {
        try {
            // Create order in the database (but do not commit yet)
            entity.Orders order = new entity.Orders();
            order.setAddress(address);
            order.setDate_time(new Date());
            order.setUser(user);

            int order_id = (int) session.save(order);

            // Get cart items
            Criteria criteria4 = session.createCriteria(Cart.class);
            criteria4.add(Restrictions.eq("user", user));
            List<Cart> cartList = criteria4.list();

            // Get order status
            Order_Status order_Status = (Order_Status) session.get(Order_Status.class, 5);

            double amount = 0;
            StringBuilder items = new StringBuilder();

            // Create order items in the database
            for (Cart cartItem : cartList) {
                amount += cartItem.getQty() * cartItem.getProduct().getPrice();

                // Additional fee based on the city
                if (address.getCity().getId() == 3) {
                    amount += 1000; // Additional fee for specific city
                } else {
                    amount += 1500; // Additional fee for other cities
                }

                items.append(cartItem.getProduct().getTitle()).append(" x ").append(cartItem.getQty()).append(", ");

                Product product = cartItem.getProduct();

                Order_Item order_Item = new Order_Item();
                order_Item.setOrder(order);
                order_Item.setOrder_Status(order_Status);
                order_Item.setProduct(cartItem.getProduct());
                order_Item.setQty(cartItem.getQty());
                session.save(order_Item);

                // Update product stock
                product.setQty(product.getQty() - cartItem.getQty());
                session.update(product);

                // Delete cart item
                session.delete(cartItem);
            }

            // Don't commit yet, wait for payment confirmation
            transaction.commit();

            // Proceed with payment processing
            processPayment(order_id, amount, user, address, items, responseJsonObject);
            System.out.println(order_id);
            System.out.println(amount);
            System.out.println(user.getFirst_name());
            System.out.println(items);

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            responseJsonObject.addProperty("content", "An error occurred during checkout. Please try again.");
            e.printStackTrace();
        }
    }

    private void processPayment(int order_id, double amount, User user, Address address, StringBuilder items, JsonObject responseJsonObject) {
        try {
            System.out.println("PayHere Loading");
            String merchantID = "1229021";
            String formatedAmount = new DecimalFormat("0.00").format(amount);
            String currency = "LKR";
            String merchantSecret = "Mjk5MTg0MTQwMDI5NjIwMDIwNDgzNDI0NTczMzUxNTgyMzkyMjA0";
            String merchantSecretMd5Hash = PayHere.generateMD5(merchantSecret);

            JsonObject payHere = new JsonObject();
            payHere.addProperty("sandbox", true);
            payHere.addProperty("merchant_id", merchantID);
            payHere.addProperty("return_url", "");
            payHere.addProperty("cancel_url", "");
            payHere.addProperty("notify_url", "");

            payHere.addProperty("first_name", user.getFirst_name());
            payHere.addProperty("last_name", user.getLast_name());
            payHere.addProperty("email", user.getEmail());
            payHere.addProperty("phone", user.getMobile());
            payHere.addProperty("address", address.getLine1());
            payHere.addProperty("city", address.getCity().getName());
            payHere.addProperty("country", "Sri Lanka");
            payHere.addProperty("order_id", String.valueOf(order_id));
            payHere.addProperty("items", items.toString());
            payHere.addProperty("currency", currency);
            payHere.addProperty("amount", formatedAmount);

            String md5Hash = PayHere.generateMD5(merchantID + order_id + formatedAmount + currency + merchantSecretMd5Hash);
            payHere.addProperty("hash", md5Hash);

            // Adding payment URL and other success response data
            responseJsonObject.addProperty("success", true);
            responseJsonObject.addProperty("content", "Checkout successful");
            Gson gson = new Gson();
            responseJsonObject.add("payHereJson",  gson.toJsonTree(payHere));

        } catch (Exception e) {
            responseJsonObject.addProperty("content", "An error occurred while processing payment. Please try again.");
            e.printStackTrace();
        }
    }
}

