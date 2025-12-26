package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.Category;
import entity.Color;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;

@WebServlet(name = "LoadFeatures", urlPatterns = {"/LoadFeatures"})
public class LoadFeatures extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();
        
        try {
            // Fetch categories
            Criteria criteria1 = session.createCriteria(Category.class);
            criteria1.addOrder(Order.asc("name"));
            List<Category> categoryList = criteria1.list();
       
            // Fetch colors
            Criteria criteria2 = session.createCriteria(Color.class);
            criteria2.addOrder(Order.asc("name"));
            List<Color> colorList = criteria2.list();
            
            // Prepare JSON response
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("categoryList", gson.toJsonTree(categoryList));
            jsonObject.add("colorList", gson.toJsonTree(colorList));
            
            // Set response status and content type
            response.setStatus(HttpServletResponse.SC_OK);  // SC_OK is the default, but it's fine to be explicit
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(jsonObject));
        } finally {
            session.close(); // Ensure session is closed after use
        }
    }
}
