package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dto.Response_DTO;
import entity.Product;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import model.HibernateUtil;
import model.Validations;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        Session session = HibernateUtil.getSessionFactory().openSession();
        Response_DTO response_DTO = new Response_DTO();
        
        try {
            String productId = request.getParameter("id");

            if (Validations.isInteger(productId)) {
                // Fetch the product by ID
                Product product = (Product) session.get(Product.class, Integer.valueOf(productId));

                if (product != null) {
                    // Clear sensitive data from user
                    product.getUser().setPassword(null);
                    product.getUser().setVerification(null);
                    product.getUser().setEmail(null);

                    String categoryName = product.getCategory().getName();

                    // Fetch related products within the same category
                    Criteria criteria = session.createCriteria(Product.class);
                    criteria.add(Restrictions.eq("category", product.getCategory()));
                    criteria.add(Restrictions.ne("id", product.getId())); // Exclude the current product
                    criteria.setMaxResults(4);

                    List<Product> relatedProducts = criteria.list();

                    // Clear sensitive data for other products' users
                    for (Product relatedProduct : relatedProducts) {
                        relatedProduct.getUser().setPassword(null);
                        relatedProduct.getUser().setVerification(null);
                        relatedProduct.getUser().setEmail(null);
                    }

                    // Prepare JSON response
                    JsonObject jsonResponse = new JsonObject();
                    jsonResponse.add("product", gson.toJsonTree(product));
                    jsonResponse.addProperty("categoryName", categoryName);
                    jsonResponse.add("relatedProducts", gson.toJsonTree(relatedProducts));

                    response.setContentType("application/json");
                    response.getWriter().write(gson.toJson(jsonResponse));

                } else {
                    response_DTO.setContent("Product not found");
                    response.setContentType("application/json");
                    response.getWriter().write(gson.toJson(response_DTO));
                }

            } else {
                response_DTO.setContent("Invalid Product ID");
                response.setContentType("application/json");
                response.getWriter().write(gson.toJson(response_DTO));
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write(gson.toJson("An error occurred: " + e.getMessage()));
        } finally {
            session.close();
        }
    }
}
