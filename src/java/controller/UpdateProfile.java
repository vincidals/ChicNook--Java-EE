package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dto.Response_DTO;
import dto.User_DTO;
import entity.Address;
import entity.City;
import entity.User;
import model.HibernateUtil;
import model.Validations;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet(name = "UpdateProfile", urlPatterns = {"/UpdateProfile"})
public class UpdateProfile extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Initialize Gson for JSON processing
        Gson gson = new GsonBuilder().create();
        Response_DTO response_DTO = new Response_DTO();

        // Open Hibernate session and transaction
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            // Parse JSON data from the request body
            BufferedReader reader = request.getReader();
            JsonObject jsonRequest = gson.fromJson(reader, JsonObject.class);

            // Extract fields from JSON request
            String firstName = jsonRequest.get("firstName").getAsString();
            String lastName = jsonRequest.get("lastName").getAsString();
            String mobile = jsonRequest.get("mobile").getAsString();
            String address1 = jsonRequest.has("address1") ? jsonRequest.get("address1").getAsString() : null;
            String address2 = jsonRequest.has("address2") ? jsonRequest.get("address2").getAsString() : null;
            String postalCode = jsonRequest.has("postalCode") ? jsonRequest.get("postalCode").getAsString() : null;
            int cityId = jsonRequest.has("cityId") && !jsonRequest.get("cityId").getAsString().isEmpty()
                    ? jsonRequest.get("cityId").getAsInt() : 0;

            // Log incoming data (You can use a proper logging framework)
            System.out.println("Received Data: " +
                    "\nFirst Name: " + firstName +
                    "\nLast Name: " + lastName +
                    "\nMobile: " + mobile +
                    "\nAddress1: " + address1 +
                    "\nAddress2: " + address2 +
                    "\nPostal Code: " + postalCode +
                    "\nCity ID: " + cityId);

            // Validate inputs (You might want to implement more robust validation)
            if (!Validations.isMobileNumberValid(mobile)) {
                throw new Exception("Invalid mobile number format.");
            }
            if (firstName.isEmpty() || lastName.isEmpty()) {
                throw new Exception("First name and last name are required.");
            }

            // Start the transaction
            transaction = session.beginTransaction();

            // Get the user from the session
            User_DTO userDTO = (User_DTO) request.getSession().getAttribute("user"); // Get the DTO
            if (userDTO == null) {
                throw new Exception("No session user found.");
            }

            // Find the user in the database by their email
            Criteria criteriaUser = session.createCriteria(User.class);
            criteriaUser.add(Restrictions.eq("email", userDTO.getEmail())); // Assuming you're using email for lookup
            User user = (User) criteriaUser.uniqueResult();

            if (user != null) {
                // Update user's basic information
                user.setFirst_name(firstName);
                user.setLast_name(lastName);
                user.setMobile(mobile);

                // Update address if provided
                if (address1 != null || address2 != null || postalCode != null || cityId != 0) {
                    // Check if the user already has an address
                    Criteria criteriaAddress = session.createCriteria(Address.class);
                    criteriaAddress.add(Restrictions.eq("user.id", user.getId()));
                    Address address = (Address) criteriaAddress.uniqueResult();
                    
                    if (address == null) {
                        // Create new address if not found
                        address = new Address();
                        address.setUser(user);
                    }

                    // Update address fields only if provided
                    if (address1 != null && !address1.isEmpty()) {
                        address.setLine1(address1);
                    }
                    if (address2 != null && !address2.isEmpty()) {
                        address.setLine2(address2);
                    }
                    if (postalCode != null && !postalCode.isEmpty()) {
                        address.setPostal_code(postalCode);
                    }

                    // Find and set the city by ID
                    if (cityId != 0) {
                        Criteria criteriaCity = session.createCriteria(City.class);
                        criteriaCity.add(Restrictions.eq("id", cityId));
                        City city = (City) criteriaCity.uniqueResult();

                        if (city != null) {
                            address.setCity(city);
                        } else {
                            throw new Exception("City not found.");
                        }
                    }

                    // Save or update address
                    session.saveOrUpdate(address);
                }

                // Save the updated user data
                session.saveOrUpdate(user);
                // [success message logging...]
                System.out.println("User data updated: " + user.getId());

                // Commit the transaction
                transaction.commit();

                // Set success response
                response_DTO.setSuccess(true);
                response_DTO.setContent("Profile updated successfully");
            } else {
                throw new Exception("User not found.");
            }

        } catch (Exception e) {
            // Rollback the transaction in case of an error
            if (transaction != null) {
                transaction.rollback();
            }

            // Set error response
            response_DTO.setSuccess(false);
            response_DTO.setContent("Error: " + e.getMessage());
            System.err.println("Error occurred: " + e.getMessage());

        } finally {
            // Close session
            if (session != null && session.isOpen()) {
                session.close();
            }

            // Send response back as JSON
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(gson.toJson(response_DTO));
        }
    }
}
