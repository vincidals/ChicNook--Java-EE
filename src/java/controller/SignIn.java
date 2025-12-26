package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dto.Cart_DTO;
import dto.Response_DTO;
import dto.User_DTO;
import entity.Cart;
import entity.User;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import model.Validations;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Response_DTO response_DTO = new Response_DTO();
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        User_DTO user_DTO = gson.fromJson(request.getReader(), User_DTO.class);

        if (user_DTO.getEmail().isEmpty()) {
            response_DTO.setContent("Please Enter Your Email");
        } else if (!Validations.isEmailValid(user_DTO.getEmail())) {
            response_DTO.setContent("Please Enter a Valid Email");
        } else if (user_DTO.getPassword().isEmpty()) {
            response_DTO.setContent("Please Enter Your Password");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Criteria criteria1 = session.createCriteria(User.class);
            criteria1.add(Restrictions.eq("email", user_DTO.getEmail()));
            criteria1.add(Restrictions.eq("password", user_DTO.getPassword()));

            if (!criteria1.list().isEmpty()) {
                User user = (User) criteria1.list().get(0);

                if (!"Verified".equals(user.getVerification())) {
                    // User not verified
                    request.getSession().setAttribute("email", user_DTO.getEmail());
                    response_DTO.setContent("Unverified");
                } else {
                    // User verified
                    user_DTO.setFirst_name(user.getFirst_name());
                    user_DTO.setLast_name(user.getLast_name());
                    request.getSession().setAttribute("user", user_DTO);

                    // Transfer session cart to database cart
                    if (request.getSession().getAttribute("sessionCart") != null) {
                        ArrayList<Cart_DTO> sessionCart = (ArrayList<Cart_DTO>) request.getSession().getAttribute("sessionCart");

                        // Find existing carts for this user in the database
                        Criteria criteria2 = session.createCriteria(Cart.class);
                        criteria2.add(Restrictions.eq("user", user));
                        List<Cart> dbCart = criteria2.list();

                        // Process each item in the session cart
                        for (Cart_DTO cart_DTO : sessionCart) {
                            boolean isFoundInDBCart = false;

                            // Check if the item is already in the DB cart
                            for (Cart cart : dbCart) {
                                if (cart_DTO.getProduct().getId() == cart.getProduct().getId()) {
                                    isFoundInDBCart = true;

                                    // Update the quantity of the item if found in the DB cart
                                    if (cart_DTO.getQty() + cart.getQty() <= cart.getProduct().getQty()) {
                                        // Quantity available
                                        cart.setQty(cart_DTO.getQty() + cart.getQty());
                                        session.update(cart);
                                    } else {
                                        // Quantity not available, set to max availability
                                        cart.setQty(cart.getProduct().getQty());
                                        session.update(cart);
                                    }
                                    break; // No need to continue checking further for this item
                                }
                            }

                            // If item was not found in DB cart, add it
                            if (!isFoundInDBCart) {
                                Cart cart = new Cart();
                                cart.setProduct(cart_DTO.getProduct());
                                cart.setQty(cart_DTO.getQty());
                                cart.setUser(user);
                                session.save(cart);
                            }
                        }

                        // Clear session cart and remove attribute
                        sessionCart.clear();
                        request.getSession().removeAttribute("sessionCart");

                        // Commit transaction
                        session.beginTransaction().commit();
                    }

                    response_DTO.setSuccess(true);
                    response_DTO.setContent("Sign in Success");
                }
            } else {
                response_DTO.setContent("Invalid Credentials, Please try again");
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(response_DTO));
        System.out.println("SignIn process completed");
    }
}
