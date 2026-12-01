package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {
    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository, WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        if (instructorRepository.count() == 0) {
            instructorRepository.saveAll(List.of(
                    new Instructor("Marko", "Petrov", "marko@example.com", "Java and Spring"),
                    new Instructor("Ana", "Stojanovska", "ana@example.com", "Web Development and Design"),
                    new Instructor("Stefan", "Nikolov", "stefan@example.com", "Data Science and AI")
            ));
        }

        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll();
            Instructor marko = findInstructor(instructors, "marko@example.com");
            Instructor ana = findInstructor(instructors, "ana@example.com");
            Instructor stefan = findInstructor(instructors, "stefan@example.com");

            workshopRepository.saveAll(List.of(
                    new Workshop("Java Basics", "Programming", 1500, 20, marko),
                    new Workshop("Spring Boot", "Programming", 2500, 15, marko),
                    new Workshop("Python for Beginners", "Programming", 1800, 25, stefan),
                    new Workshop("Web Development", "Web", 2000, 10, ana),
                    new Workshop("React Workshop", "Web", 2200, 0, ana),
                    new Workshop("UI/UX Design", "Design", 1700, 12, ana),
                    new Workshop("Photoshop Basics", "Design", 1200, 18, ana),
                    new Workshop("Data Science", "Data", 3000, 8, stefan),
                    new Workshop("Machine Learning", "AI", 3500, 5, stefan),
                    new Workshop("Cybersecurity", "Security", 2800, 10, marko)
            ));
        }
    }

    private Instructor findInstructor(List<Instructor> instructors, String email) {
        return instructors.stream()
                .filter(instructor -> email.equals(instructor.getEmail()))
                .findFirst()
                .orElse(instructors.get(0));
    }
}
