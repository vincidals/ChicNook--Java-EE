package controller;

import com.google.gson.Gson;
import com.mysql.cj.xdevapi.Schema;
import dto.Cart_DTO;
import dto.Response_DTO;
import dto.User_DTO;
import entity.Cart;
import entity.Product;
import entity.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.HibernateUtil;
import model.Validations;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Response_DTO response_DTO = new Response_DTO();
        Gson gson = new Gson();

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();

        try {
            String id = request.getParameter("id");
            String qty = request.getParameter("qty");

            if (!Validations.isInteger(id)) {
                response_DTO.setContent("ID must be an integer.");
            } else if (!Validations.isPositivenoZero(qty)) {
                response_DTO.setContent("Quantity must be a positive integer.");
            } else {
                int productId = Integer.parseInt(id);
                int productQty = Integer.parseInt(qty);

                if (productQty <= 0) {
                    response_DTO.setContent("Quantity must be greater than 0.");
                } else {
                    Product product = (Product) session.get(Product.class, productId);

                    if (product != null) {
                        if (request.getSession().getAttribute("user") != null) {
                            // Logged-in user
                            User_DTO user_DTO = (User_DTO) request.getSession().getAttribute("user");

                            Criteria criteria1 = session.createCriteria(User.class);
                            criteria1.add(Restrictions.eq("email", user_DTO.getEmail()));
                            User user = (User) criteria1.uniqueResult();

                            Criteria criteria2 = session.createCriteria(Cart.class);
                            criteria2.add(Restrictions.eq("user", user));
                            criteria2.add(Restrictions.eq("product", product));
                            Cart cartItem = (Cart) criteria2.uniqueResult();

                            if (cartItem == null) {
                                // Item not in cart
                                if (productQty <= product.getQty()) {
                                    Cart cart = new Cart();
                                    cart.setProduct(product);
                                    cart.setUser(user);
                                    cart.setQty(productQty);

                                    session.save(cart);
                                    transaction.commit();

                                    response_DTO.setSuccess(true);
                                    response_DTO.setContent(product.getTitle() + " added to cart.");
                                } else {
                                    response_DTO.setContent("Requested quantity exceeds available stock.");
                                }
                            } else {
                                // Item already in cart
                                int newQty = cartItem.getQty() + productQty;

                                if (newQty <= product.getQty()) {
                                    cartItem.setQty(newQty);
                                    session.update(cartItem);
                                    transaction.commit();

                                    response_DTO.setSuccess(true);
                                    response_DTO.setContent("Updated quantity for " + product.getTitle() + " in cart.");
                                } else {
                                    response_DTO.setContent("Requested quantity exceeds available stock.");
                                }
                            }
                        } else {
                            // Guest user
                            HttpSession httpSession = request.getSession();

                            ArrayList<Cart_DTO> sessionCart = (ArrayList<Cart_DTO>) httpSession.getAttribute("sessionCart");
                            if (sessionCart == null) {
                                sessionCart = new ArrayList<>();
                                httpSession.setAttribute("sessionCart", sessionCart);
                            }

                            Cart_DTO foundCart_DTO = null;
                            for (Cart_DTO cart_DTO : sessionCart) {
                                if (cart_DTO.getProduct().getId() == product.getId()) {
                                    foundCart_DTO = cart_DTO;
                                    break;
                                }
                            }

                            if (foundCart_DTO == null) {
                                if (productQty <= product.getQty()) {
                                    Cart_DTO cart_DTO = new Cart_DTO();
                                    cart_DTO.setProduct(product);
                                    cart_DTO.setQty(productQty);

                                    sessionCart.add(cart_DTO);
                                    response_DTO.setSuccess(true);
                                    response_DTO.setContent(product.getTitle() + " added to cart.");
                                } else {
                                    response_DTO.setContent("Requested quantity exceeds available stock.");
                                }
                            } else {
                                int newQty = foundCart_DTO.getQty() + productQty;

                                if (newQty <= product.getQty()) {
                                    foundCart_DTO.setQty(newQty);
                                    response_DTO.setSuccess(true);
                                    response_DTO.setContent("Updated quantity for " + product.getTitle() + " in cart.");
                                } else {
                                    response_DTO.setContent("Requested quantity exceeds available stock.");
                                }
                            }
                        }
                    } else {
                        response_DTO.setContent("Product not found.");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response_DTO.setContent("An error occurred. Please try again.");
        } finally {
            transaction.rollback();
            session.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(response_DTO));
    }
}
