
package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mk.ukim.finki.wp.lab.service.WorkshopService;

import org.springframework.web.context.support.WebApplicationContextUtils;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;

@WebServlet(name = "WorkshopListServlet", urlPatterns = "/servlet/workshops")
public class WorkshopListServlet extends HttpServlet {

    private WorkshopService workshopService;
    private SpringTemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        var context = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());

        workshopService = context.getBean(WorkshopService.class);
        templateEngine = context.getBean(SpringTemplateEngine.class);
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String text = req.getParameter("text");
        String maxPriceParam = req.getParameter("maxPrice");

        if (text != null && text.isBlank()) {
            text = null;
        }

        Double maxPrice = null;

        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            maxPrice = Double.parseDouble(maxPriceParam);
        }

        var application = JakartaServletWebApplication
                .buildApplication(getServletContext());

        WebContext context = new WebContext(
                application.buildExchange(req, resp),
                req.getLocale()
        );

        if (text != null || maxPrice != null) {
            context.setVariable("workshops",
                    workshopService.search(text, maxPrice));
        } else {
            context.setVariable("workshops",
                    workshopService.listAll());
        }

        context.setVariable("errorMessage",
                req.getParameter("errorMessage"));

        context.setVariable("searchAction", "/servlet/workshops");

        context.setVariable("registrationAction", "/servlet/registration");

        resp.setContentType("text/html;charset=UTF-8");

        templateEngine.process(
                "listWorkshops",
                context,
                resp.getWriter()
        );
    }
}
