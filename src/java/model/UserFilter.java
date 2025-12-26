package model;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("/*")
public class UserFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String isActive = filterConfig.getInitParameter("active");
        if ("true".equals(isActive)) {
            System.out.println("UserFilter is active and fabulous!");
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String requestURI = httpRequest.getRequestURI();
        boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

        boolean isRestrictedPage = requestURI.endsWith("productadd.html")
                || requestURI.endsWith("checkout.html")
                || requestURI.startsWith("confirmation.html")
                || requestURI.endsWith("profile.html");

        if (!isLoggedIn && isRestrictedPage && !requestURI.endsWith("error.html")) {
            System.out.println("Unauthorized access attempt to: " + requestURI);
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/error.html");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        System.out.println("UserFilter is shutting down. Bye, darling!");
    }
}
