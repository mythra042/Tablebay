package fr.univartois.cril.tablebay.model.course;

import fr.univartois.cril.tablebay.model.teacher.Teacher;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int totalHours;
    
    @ManyToOne(fetch = FetchType.EAGER) // Par défaut, cela devrait être correctement défini
    @JoinColumn(name = "responsible_teacher_id")
    private Teacher responsible;

    @OneToOne(cascade = CascadeType.ALL)
    private CoursePart lecture;

    @OneToOne(cascade = CascadeType.ALL)
    private CoursePart tutorial;

    @OneToOne(cascade = CascadeType.ALL)
    private CoursePart practical;

    // Constructeur par défaut pour JPA
    public Course() {}

    public Course(String name, int totalHours, Teacher responsible) {
        this.name = name;
        this.totalHours = totalHours;
        this.responsible = responsible;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return this.name;
    }
    
    public int getTotalHours() {
        return totalHours;
    }
    
    public Teacher getResponsible() {
        return this.responsible;
    }
    
    public void setResponsible(Teacher responsible) {
        this.responsible = responsible;
    }

    public CoursePart getLecture() {
        return this.lecture;
    }
    
    public void setLecture(CoursePart lecture) {
        this.lecture = lecture;
        if (lecture != null) {
            lecture.setCourse(this);
        }
    }
    
    public CoursePart getTutorial() {
        return this.tutorial;
    }
    
    public void setTutorial(CoursePart tutorial) {
        this.tutorial = tutorial;
        if (tutorial != null) {
            tutorial.setCourse(this);
        }
    }
    
    public CoursePart getPractical() {
        return this.practical;
    }
    
    public void setPractical(CoursePart practical) {
        this.practical = practical;
        if (practical != null) {
            practical.setCourse(this);
        }
    }
    
    public List<CoursePart> getAllCourseParts() {
        List<CoursePart> parts = new ArrayList<>();
        if (lecture != null){
            parts.add(lecture);
        }
        if (tutorial != null){
            parts.add(tutorial);
        }
        if (practical != null) {
            parts.add(practical);
        }
        return parts;
    }
    
    @Override
    public String toString() {
        return this.name;
    }
}
