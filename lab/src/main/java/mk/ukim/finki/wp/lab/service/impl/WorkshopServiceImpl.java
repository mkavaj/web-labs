
package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    public WorkshopServiceImpl(
            WorkshopRepository workshopRepository,
            InstructorRepository instructorRepository) {

        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
    }

    @Override
    public List<Workshop> listAll() {
        return workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return listAll().stream()
                .filter(workshop -> text == null || text.isBlank()
                        || workshop.getTitle().toLowerCase().contains(text.toLowerCase())
                        || workshop.getCategory().toLowerCase().contains(text.toLowerCase()))
                .filter(workshop -> maxPrice == null || workshop.getPrice() <= maxPrice)
                .toList();
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category,
                           Double price, Integer capacity,
                           Long instructorId) {

        validate(title, category, price, capacity, instructorId);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor not found"));

        Workshop workshop = new Workshop(
                title, category, price, capacity, instructor
        );

        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop update(Long id, String title, String category,
                           Double price, Integer capacity,
                           Long instructorId) {

        validate(title, category, price, capacity, instructorId);

        Workshop existingWorkshop = workshopRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workshop not found"));

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor not found"));

        existingWorkshop.setTitle(title);
        existingWorkshop.setCategory(category);
        existingWorkshop.setPrice(price);
        existingWorkshop.setCapacity(capacity);
        existingWorkshop.setInstructor(instructor);
        return workshopRepository.save(existingWorkshop);
    }

    @Override
    public void deleteById(Long id) {

        workshopRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workshop not found"));

        workshopRepository.deleteById(id);
    }

    private void validate(String title, String category,
                          Double price, Integer capacity,
                          Long instructorId) {

        if (title == null || title.isBlank()
                || category == null || category.isBlank()
                || price == null || !Double.isFinite(price) || price < 0
                || capacity == null || capacity < 0
                || instructorId == null) {

            throw new IllegalArgumentException("Invalid workshop data");
        }
    }
}
