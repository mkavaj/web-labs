package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    default Optional<Workshop> findByTitle(String title) {
        return findFirstByTitleOrderByIdAsc(title);
    }

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Workshop> findFirstByTitleOrderByIdAsc(String title);

    List<Workshop> findAllByInstructor_Id(Long instructorId);
}
