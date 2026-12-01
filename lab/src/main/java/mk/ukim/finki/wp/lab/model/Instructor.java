package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Instructor {
    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private String surname;
    private String email;
    private String expertise;

    @OneToMany(mappedBy = "instructor")
    private List<Workshop> workshops = new ArrayList<>();

    public Instructor(String name, String surname, String email, String expertise) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.expertise = expertise;
    }
}
