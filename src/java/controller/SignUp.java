package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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
import model.Mail;
import model.Validations;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Response_DTO response_DTO = new Response_DTO();

        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        User_DTO user_DTO = gson.fromJson(request.getReader(), User_DTO.class);

        if (user_DTO.getFirst_name().isEmpty()) {

            response_DTO.setContent("Please Enter Your First Name");

        } else if (user_DTO.getLast_name().isEmpty()) {

            response_DTO.setContent("Please Enter Your Last Name");

        } else if (user_DTO.getEmail().isEmpty()) {

            response_DTO.setContent("Please Enter Your Email");

        } else if (!Validations.isEmailValid(user_DTO.getEmail())) {

            response_DTO.setContent("Please Enter a Valid Email");

        } else if (user_DTO.getPassword().isEmpty()) {

            response_DTO.setContent("Please Enter Your Password");

        } else if (!Validations.isPasswordValid(user_DTO.getPassword())) {

            response_DTO.setContent("Please Enter a Valid Password");

        }else if (user_DTO.getMobile().isEmpty()) {

            response_DTO.setContent("Please Enter Your Mobile Number");

        } else if (!Validations.isMobileNumberValid(user_DTO.getMobile())) {

            response_DTO.setContent("Please Enter a Valid Mobile Number");

        } else {

            Session session = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria1 = session.createCriteria(User.class);
            criteria1.add(Restrictions.eq("email", user_DTO.getEmail()));

            if (!criteria1.list().isEmpty()) {
                response_DTO.setContent("User with the same Email already exists");
            } else {

                //generate verification code
                int code = (int) (Math.random() * 1000000);

                User user = new User();
                user.setEmail(user_DTO.getEmail());
                user.setFirst_name(user_DTO.getFirst_name());
                user.setLast_name(user_DTO.getLast_name());
                user.setPassword(user_DTO.getPassword());
                user.setVerification(String.valueOf(code));
                user.setMobile(user_DTO.getMobile());

                //send verification mail
                
                Thread sendMailThread = new Thread(){
                    @Override
                        public void run() {
                            Mail.sendMail(user.getEmail(),"ChicNook Verification",
                                "<html lang='en'><head><meta charset='UTF-8'><title>ChicNook Verification</title></head><body>\n" +
                                "<table style='width: 100%;'>\n" +
                                "<thead style='text-align: center;'><tr><td style='border:none;' colspan='2'>\n" +
                                "<a href='{$link}'><img src='img/logo.png' alt=''></a><br><br>\n" +
                                "</td></tr></thead><tbody><tr>\"\n" +
                                "<td style='border:none;'><strong>"+user.getFirst_name()+" "+user.getLast_name()+"</td>\n" +
                                "td style='border:none;'><strong>"+user.getEmail()+"</td>\"\n" +
                                "</tr>\n" +
                                "<tr><td style='border:none;'><strong>Verification Code:</td></tr>\n" +
                                "<tr><td></td></tr>\n" +
                                "<tr><td colspan='2' style='border:none;'>"+user.getVerification()+"</td></tr>\n" +
                                "</tbody></table>\n" +
                                "</body></html>");
                        }
                };
                
                sendMailThread.start();

                session.save(user);
                session.beginTransaction().commit();
                
                request.getSession().setAttribute("email", user_DTO.getEmail());
                response_DTO.setSuccess(true);
                response_DTO.setContent("Register Complete");

            }

            session.close();

        }

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(response_DTO));
        System.out.println("success");
    }

}
