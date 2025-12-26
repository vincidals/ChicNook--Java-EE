package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import entity.City;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.HibernateUtil;
import org.hibernate.Criteria;
import org.hibernate.Session;

/**
 *
 * @author User
 */
@WebServlet(name = "LoadCities", urlPatterns = {"/LoadCities"})
public class LoadCities extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Criteria criteria = session.createCriteria(City.class);
        List<City> cityList = criteria.list();

        Gson gson = new Gson();
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.add("cities", gson.toJsonTree(cityList));

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(jsonResponse));
    }
}
