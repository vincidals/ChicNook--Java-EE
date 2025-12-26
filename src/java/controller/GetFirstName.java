package controller;

import com.google.gson.Gson;
import dto.Response_DTO;
import dto.User_DTO;
import entity.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "GetFirstName", urlPatterns = {"/GetFirstName"})
public class GetFirstName extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();
        Response_DTO response_DTO = new Response_DTO();

        try {
            User_DTO user_DTO = (User_DTO) request.getSession().getAttribute("user");

            if (user_DTO != null) {
                Criteria criteria = session.createCriteria(User.class);
                criteria.add(Restrictions.eq("email", user_DTO.getEmail()));
                User user = (User) criteria.uniqueResult();

                if (user != null) {
                    String firstName = user.getFirst_name();
                    
                    // Return the first name as plain text
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write(gson.toJson(firstName));
                } else {
                    response_DTO.setContent("User not found");
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write(gson.toJson(response_DTO));
                }
            } else {
                response_DTO.setContent("No session user found");
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(gson.toJson(response_DTO));
            }

        } catch (Exception e) {
            response_DTO.setContent("Error occurred: " + e.getMessage());
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(gson.toJson(response_DTO));
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}
