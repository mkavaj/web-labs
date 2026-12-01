
package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import mk.ukim.finki.wp.lab.service.InstructorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    public WorkshopController(WorkshopService workshopService,
                              InstructorService instructorService) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/workshops";
    }

    @GetMapping("/workshops")
    public String getWorkshopsPage(
            @RequestParam(required = false) String text,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) String errorMessage,
            Model model) {

        if (text != null && text.isBlank()) {
            text = null;
        }

        if (instructorId != null) {
            model.addAttribute("workshops", workshopService.findAllByInstructor(instructorId));
        } else if (text != null || maxPrice != null) {
            model.addAttribute("workshops",
                    workshopService.search(text, maxPrice));
        } else {
            model.addAttribute("workshops",
                    workshopService.listAll());
        }

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }

        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("instructorId", instructorId);
        model.addAttribute("registrationAction", "/registration");

        return "listWorkshops";
    }

    // Display add workshop form
    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(Model model) {

        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("workshop", null);
        model.addAttribute("formAction", "/workshops/add");

        return "workshop-form";
    }

    // Display edit workshop form

    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(
            @PathVariable Long id,
            Model model) {

        Workshop workshop = workshopService.findById(id)
                .orElse(null);

        if (workshop == null) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }

        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("formAction", "/workshops/edit/" + id);

        return "workshop-form";
    }


    // Create workshop
    @PostMapping("/workshops/add")
    public String saveWorkshop(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam Long instructorId) {

        try {
            workshopService.create(
                    title, category, price, capacity, instructorId);

            return "redirect:/workshops";

        } catch (IllegalArgumentException e) {
            return errorRedirect(e);
        }
    }

    // Update workshop
    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(
            @PathVariable Long workshopId,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam Long instructorId) {

        try {
            workshopService.update(
                    workshopId, title, category,
                    price, capacity, instructorId);

            return "redirect:/workshops";

        } catch (IllegalArgumentException e) {
            return errorRedirect(e);
        }
    }

    // Delete workshop
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {

        try {
            workshopService.deleteById(id);

            return "redirect:/workshops";

        } catch (IllegalArgumentException e) {
            return errorRedirect(e);
        }
    }

    private String errorRedirect(IllegalArgumentException e) {

        String encodedMessage = URLEncoder.encode(
                e.getMessage(),
                StandardCharsets.UTF_8
        );

        return "redirect:/workshops?errorMessage=" + encodedMessage;
    }
}
