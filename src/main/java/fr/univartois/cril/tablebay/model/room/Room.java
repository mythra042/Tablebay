package fr.univartois.cril.tablebay.model.room;

import fr.univartois.cril.tablebay.model.course.CourseType;
import jakarta.persistence.*;

@Entity
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	private String name;

    public Room() {
        // Constructeur vide requis par JPA
    }

    public Room(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

	public String getName() {
        return name;
    }

	public void setName(String name) {
        this.name = name;
    }

	@Override
    public String toString() {
        return name;
    }
}
