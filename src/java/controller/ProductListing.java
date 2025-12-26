package controller;

import com.google.gson.Gson;
import dto.Response_DTO;
import dto.User_DTO;
import entity.Category;
import entity.Color;
import entity.Product;
import entity.Product_Status;
import entity.User;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.HibernateUtil;
import model.Validations;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@MultipartConfig
@WebServlet(name = "ProductListing", urlPatterns = {"/ProductListing"})
public class ProductListing extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Response_DTO response_DTO = new Response_DTO();
        Gson gson = new Gson();
        Object usersesh = request.getSession().getAttribute("user");

        // Get and Validate Parameters
        String categoryId = request.getParameter("categoryId");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String colorId = request.getParameter("colorId");
        String price = request.getParameter("price");
        String quantity = request.getParameter("quantity");

        // Validate Images
        Part image1 = request.getPart("image0");
        Part image2 = request.getPart("image1");
        Part image3 = request.getPart("image2");

        // Check if user is signed in
        if (usersesh == null) {
            response_DTO.setContent("You must be signed in to add products.");
            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(response_DTO));
            return;
        }

        // Validation Checks
        if (!Validations.isInteger(categoryId)) {
            response_DTO.setContent("Invalid category");
        } else if (!Validations.isInteger(colorId)) {
            response_DTO.setContent("Invalid color");
        } else if (title == null || title.isEmpty()) {
            response_DTO.setContent("Please enter product title");
        } else if (description == null || description.isEmpty()) {
            response_DTO.setContent("Please enter product description");
        } else if (price == null || price.isEmpty()) {
            response_DTO.setContent("Please enter product price");
        } else if (!Validations.isDouble(price)) {
            response_DTO.setContent("Please enter a valid product price");
        } else if (!Validations.isPositivenoZero(price)) {
            response_DTO.setContent("Invalid product Price");
        } else if (quantity == null || quantity.isEmpty()) {
            response_DTO.setContent("Please enter product quantity");
        } else if (!Validations.isInteger(quantity)) {
            response_DTO.setContent("Invalid product Quantity");
        } else if (image1 == null || image1.getSubmittedFileName().isEmpty()) {
            response_DTO.setContent("Please upload Image 01");
        } else if (image2 == null || image2.getSubmittedFileName().isEmpty()) {
            response_DTO.setContent("Please upload Image 02");
        } else if (image3 == null || image3.getSubmittedFileName().isEmpty()) {
            response_DTO.setContent("Please upload Image 03");
        } else {
            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction transaction = null;
            
            try {
                // Begin transaction
                transaction = session.beginTransaction();

                // Validate Category
                Category category = (Category) session.get(Category.class, Integer.valueOf(categoryId));
                if (category==null) {
                    response_DTO.setContent("Please Select a valid Category");
                    transaction.rollback();
                    return;
                }

                Color color = (Color) session.get(Color.class, Integer.valueOf(colorId));
                if (color == null) {
                    response_DTO.setContent("Please Select a valid Color");
                    transaction.rollback();
                    return;
                }

                // Create and Set Product Details
                Product product = new Product();
                product.setColor(color);
                product.setCategory(category);
                product.setDate_time(new Date());
                product.setDescription(description);
                product.setPrice(Double.parseDouble(price));
                product.setQty(Integer.parseInt(quantity));
                product.setTitle(title);

                // Set Product Status
                Product_Status product_status = (Product_Status) session.load(Product_Status.class, 1); // assuming id=1 is active
                product.setProduct_status(product_status);

                // Get User from Session
                User_DTO user_DTO = (User_DTO) usersesh;
                Criteria criteria1 = session.createCriteria(User.class);
                criteria1.add(Restrictions.eq("email", user_DTO.getEmail()));
                User user = (User) criteria1.uniqueResult();
                if (user == null) {
                    response_DTO.setContent("User not found");
                    transaction.rollback();
                    return;
                }
                product.setUser(user);

                // Save Product
                int pid = (int) session.save(product);
                transaction.commit();

                // Prepare File Upload Path
                String applicationPath = request.getServletContext().getRealPath("");
                String newApplicationPath = applicationPath.replace("build" + File.separator + "web", "web");
                File folder = new File(newApplicationPath + "//product-images//" + pid);
                if (!folder.exists()) {
                    folder.mkdirs(); // Create directory if it doesn't exist
                }

                // Upload Images
                uploadImage(image1, folder, "image1.png");
                uploadImage(image2, folder, "image2.png");
                uploadImage(image3, folder, "image3.png");

                response_DTO.setSuccess(true);
                response_DTO.setContent("New Product Saved Successfully");

            } catch (Exception e) {
                if (transaction != null) {
                    transaction.rollback();
                }
                response_DTO.setSuccess(false);
                response_DTO.setContent("An error occurred while saving the product: " + e.getMessage());
                e.printStackTrace();
            } finally {
                session.close();
            }
        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(response_DTO));
    }

    // Helper method for uploading images
    private void uploadImage(Part image, File folder, String fileName) throws IOException {
        if (image != null && image.getSize() > 0) {
            File file = new File(folder, fileName);
            try (InputStream inputStream = image.getInputStream()) {
                Files.copy(inputStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
