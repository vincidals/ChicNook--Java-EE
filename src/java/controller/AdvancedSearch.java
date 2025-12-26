package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.Response_DTO;
import entity.Product;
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
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AdvancedSearch", urlPatterns = {"/AdvancedSearch"})
public class AdvancedSearch extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        Response_DTO responseDTO = new Response_DTO();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Criteria criteria = session.createCriteria(Product.class);
            boolean isFilterApplied = false;

            if (requestJsonObject != null) {

                // Category filter
                if (requestJsonObject.has("category_id") && !requestJsonObject.get("category_id").isJsonNull()) {
                    String categoryIdString = requestJsonObject.get("category_id").getAsString();
                    if (!categoryIdString.isEmpty() && categoryIdString.matches("\\d+")) {
                        int categoryId = Integer.parseInt(categoryIdString);
                        criteria.add(Restrictions.eq("category.id", categoryId));
                        isFilterApplied = true;
                    }
                }

                // Color filter
                if (requestJsonObject.has("color_id") && !requestJsonObject.get("color_id").isJsonNull()) {
                    String colorIdString = requestJsonObject.get("color_id").getAsString();
                    if (!colorIdString.isEmpty() && colorIdString.matches("\\d+")) {
                        int colorId = Integer.parseInt(colorIdString);
                        criteria.add(Restrictions.eq("color.id", colorId));
                        isFilterApplied = true;
                    }
                }

                // Search text filter
                if (requestJsonObject.has("search_text") && !requestJsonObject.get("search_text").isJsonNull()
                        && !requestJsonObject.get("search_text").getAsString().isEmpty()) {
                    String searchText = "%" + requestJsonObject.get("search_text").getAsString() + "%";
                    criteria.add(Restrictions.or(
                        Restrictions.like("title", searchText),
                        Restrictions.like("description", searchText)
                    ));
                    isFilterApplied = true;
                }

                // Price range filter
                double priceStart = requestJsonObject.has("price_start") && !requestJsonObject.get("price_start").isJsonNull()
                        ? requestJsonObject.get("price_start").getAsDouble()
                        : Double.NEGATIVE_INFINITY;

                double priceEnd = requestJsonObject.has("price_end") && !requestJsonObject.get("price_end").isJsonNull()
                        ? requestJsonObject.get("price_end").getAsDouble()
                        : Double.MAX_VALUE;

                if (priceStart != Double.NEGATIVE_INFINITY || priceEnd != Double.MAX_VALUE) {
                    criteria.add(Restrictions.ge("price", priceStart));
                    criteria.add(Restrictions.le("price", priceEnd));
                    isFilterApplied = true;
                }
            }

            // Pagination
            int firstResult = requestJsonObject != null && requestJsonObject.has("first_result") && !requestJsonObject.get("first_result").isJsonNull()
                    ? requestJsonObject.get("first_result").getAsInt()
                    : 0;

            criteria.setFirstResult(firstResult);
            criteria.setMaxResults(12);

            // Sorting by price ascending
            criteria.addOrder(Order.asc("price"));

            // Fetch results
            List<Product> productList = criteria.list();

            // Nullify user association to avoid serialization issues
            for (Product product : productList) {
                product.setUser(null);
            }

            // Set the data in Response_DTO
            responseDTO.setSuccess(true);
            responseDTO.setContent(productList);

        } catch (Exception e) {
            e.printStackTrace();
            responseDTO.setSuccess(false);
        } finally {
            if (session != null) {
                session.close();
            }
        }

        // Convert DTO to JSON string
        String jsonResponse = gson.toJson(responseDTO);

        // Print JSON to the console
        System.out.println("Response JSON: " + jsonResponse);

        // Write the JSON response to the client
        response.getWriter().write(jsonResponse);
    }
}
