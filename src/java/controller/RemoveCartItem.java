package controller;

import com.google.gson.Gson;
import dto.Cart_DTO;
import dto.User_DTO;
import entity.Cart;
import entity.Product;
import entity.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@WebServlet(name = "RemoveCartItem", urlPatterns = {"/RemoveCartItem"})
public class RemoveCartItem extends HttpServlet {

@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    Gson gson = new Gson();
    HttpSession session = request.getSession();
    String productId = request.getParameter("productId");
    System.out.println("Received productId: " + productId);
    Session hibernateSession = null;
    Transaction tx = null;

    try {
        hibernateSession = HibernateUtil.getSessionFactory().openSession();
        tx = hibernateSession.beginTransaction();

        // Check if user is logged in
        User_DTO user_DTO = (User_DTO) session.getAttribute("user");
        User user = null;

        if (user_DTO != null) {
            // Fetch the User entity based on the DTO
             user = (User) hibernateSession.createCriteria(User.class)
            .add(Restrictions.eq("email", user_DTO.getEmail()))
            .uniqueResult();

            // Remove item from database for logged-in user
            Cart cartItem = (Cart) hibernateSession.createCriteria(Cart.class)
                    .add(Restrictions.eq("product.id", Integer.valueOf(productId)))
                    .add(Restrictions.eq("user", user))
                    .uniqueResult();

            if (cartItem != null) {
                hibernateSession.delete(cartItem);  // Remove item from DB
                tx.commit();  // Commit transaction
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson("Item not found in database."));
                return;
            }
        } else {
            // Handle session cart for users not logged in
            List<Cart_DTO> sessionCart = (List<Cart_DTO>) session.getAttribute("sessionCart");
            if (sessionCart != null) {
                Iterator<Cart_DTO> iterator = sessionCart.iterator();
                while (iterator.hasNext()) {
                    Cart_DTO cart_DTO = iterator.next();
                    if (Integer.valueOf(cart_DTO.getProduct().getId()).equals(Integer.valueOf(productId))) {
                        iterator.remove();  // Remove item using iterator
                        session.setAttribute("sessionCart", sessionCart); // Update session
                        break;
                    }
                }
            }
        }
    } catch (NumberFormatException e) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write(gson.toJson("Invalid product ID format."));
        return;
    } catch (Exception e) {
        if (tx != null) tx.rollback();  // Rollback on error
        e.printStackTrace();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().write(gson.toJson("Error removing item from cart"));
        return;
    } finally {
        // Ensure the Hibernate session is always closed
        if (hibernateSession != null && hibernateSession.isOpen()) {
            hibernateSession.close();
        }
    }

    // Send a success response
    response.setContentType("application/json");
    response.getWriter().write(gson.toJson("Item removed successfully."));
}

}

