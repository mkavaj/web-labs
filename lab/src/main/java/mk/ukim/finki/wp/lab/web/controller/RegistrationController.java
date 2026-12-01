
package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/registration")
    public String register(
            @RequestParam String workshopTitle,
            @RequestParam String participantName,
            @RequestParam String participantEmail,
            @RequestParam("numSeats") int numberOfSeats,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest request,
            Model model) {

        try {
            Registration registration = registrationService.register(
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numberOfSeats
            );

            model.addAttribute("registration", registration);
            model.addAttribute("clientIp", request.getRemoteAddr());
            model.addAttribute("browser", userAgent);

            return "registrationConfirmation";

        } catch (IllegalArgumentException e) {

            String encodedMessage = URLEncoder.encode(
                    e.getMessage(),
                    StandardCharsets.UTF_8
            );

            return "redirect:/workshops?errorMessage=" + encodedMessage;
        }
    }
}
