
package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;

import org.springframework.web.context.support.WebApplicationContextUtils;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "RegistrationServlet", urlPatterns = "/servlet/registration")
public class RegistrationServlet extends HttpServlet {

    private RegistrationService registrationService;
    private SpringTemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        var context = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());

        registrationService = context.getBean(RegistrationService.class);
        templateEngine = context.getBean(SpringTemplateEngine.class);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String workshopTitle = req.getParameter("workshopTitle");
            String participantName = req.getParameter("participantName");
            String participantEmail = req.getParameter("participantEmail");
            int numSeats = Integer.parseInt(req.getParameter("numSeats"));

            Registration registration = registrationService.register(
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numSeats
            );

            var application = JakartaServletWebApplication
                    .buildApplication(getServletContext());

            WebContext context = new WebContext(
                    application.buildExchange(req, resp),
                    req.getLocale()
            );

            context.setVariable("registration", registration);
            context.setVariable("clientIp", req.getRemoteAddr());
            context.setVariable("browser", req.getHeader("User-Agent"));

            resp.setContentType("text/html;charset=UTF-8");

            templateEngine.process(
                    "registrationConfirmation",
                    context,
                    resp.getWriter()
            );

        } catch (IllegalArgumentException e) {

            String encodedMessage = URLEncoder.encode(
                    e.getMessage(),
                    StandardCharsets.UTF_8
            );

            resp.sendRedirect(
                    req.getContextPath() + "/servlet/workshops?errorMessage=" + encodedMessage
            );

        }
    }
}
