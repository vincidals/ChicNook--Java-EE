package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dto.Response_DTO;
import dto.User_DTO;
import entity.Address;
import entity.City;
import entity.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import model.HibernateUtil;

@WebServlet(name = "LoadProfile", urlPatterns = {"/LoadProfile"})
public class LoadProfile extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("LoadProfile servlet invoked via POST");
        Object usersesh = request.getSession().getAttribute("user");
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        Response_DTO response_DTO = new Response_DTO();
        Session session = null;

        JsonObject userJson = new JsonObject(); // Declare here for broader scope
        JsonObject jsonResponse = new JsonObject(); // Prepare response container

        try {
            session = HibernateUtil.getSessionFactory().openSession();

            if (usersesh != null) {
                System.out.println("Session user found");
                User_DTO user_DTO = (User_DTO) usersesh;

                if (user_DTO != null) {
                    System.out.println("User DTO: " + gson.toJson(user_DTO));
                    Criteria criteriaUser = session.createCriteria(User.class);
                    criteriaUser.add(Restrictions.eq("email", user_DTO.getEmail()));
                    User user = (User) criteriaUser.uniqueResult();

                    if (user != null) {
                        System.out.println("User found: " + user.getEmail());

                        userJson.addProperty("first_name", user.getFirst_name());
                        userJson.addProperty("last_name", user.getLast_name());
                        userJson.addProperty("mobile", user.getMobile());
                        userJson.addProperty("email", user.getEmail());

                        Criteria criteriaAddress = session.createCriteria(Address.class);
                        criteriaAddress.add(Restrictions.eq("user.id", user.getId()));
                        Address address = (Address) criteriaAddress.uniqueResult();

                        if (address != null) {
                            System.out.println("Address found for user ID: " + user.getId());
                            Criteria criteriaCity = session.createCriteria(City.class);
                            criteriaCity.add(Restrictions.eq("id", address.getCity().getId()));
                            City city = (City) criteriaCity.uniqueResult();

                            JsonObject addressJson = new JsonObject();
                            addressJson.addProperty("line1", address.getLine1());
                            addressJson.addProperty("line2", address.getLine2());
                            addressJson.addProperty("postal_code", address.getPostal_code());

                            if (city != null) {
                                addressJson.addProperty("city_id", city.getId());
                                System.out.println("City found: " + city.getId());
                            }

                            userJson.add("address", addressJson);
                        } else {
                            System.out.println("No address found for user ID: " + user.getId());
                            userJson.addProperty("address", "No address found");
                        }

                        response_DTO.setSuccess(true);
                        response_DTO.setMessage("Profile loaded successfully");
                    } else {
                        System.out.println("User not found in database");
                        response_DTO.setSuccess(false);
                        response_DTO.setMessage("User not found");
                    }
                } else {
                    System.out.println("No User DTO in session");
                    response_DTO.setSuccess(false);
                    response_DTO.setMessage("No session user found");
                }
            } else {
                System.out.println("User session not found");
                response_DTO.setSuccess(false);
                response_DTO.setMessage("User not signed in");
            }

            // Send response
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            jsonResponse.add("userdata", gson.toJsonTree(userJson));
            jsonResponse.addProperty("success", response_DTO.isSuccess());
            jsonResponse.addProperty("message", response_DTO.getMessage());
            response.getWriter().write(gson.toJson(jsonResponse));

        } catch (Exception e) {
            System.err.println("Error occurred: " + e.getMessage());
            e.printStackTrace();

            response_DTO.setSuccess(false);
            response_DTO.setMessage("Error occurred: " + e.getMessage());

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(gson.toJson(response_DTO));

        } finally {
            if (session != null && session.isOpen()) {
                session.close();
                System.out.println("Hibernate session closed");
            }
        }
    }
}



