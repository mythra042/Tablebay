package fr.univartois.cril.tablebay.model.course;

import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class CoursePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CourseType type;

    private int slotDuration;

    private int nbSlots;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "course_part_room",
        joinColumns = @JoinColumn(name = "course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> compatibleRooms = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "course_part_teacher",
        joinColumns = @JoinColumn(name = "course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    private List<Teacher> teachers = new ArrayList<>();

    @ManyToOne
    private Course course;    

    public CoursePart() {}

    public CoursePart(CourseType courseType, int duration, int nbSlots) {
        this.type = courseType;
        this.slotDuration = duration;
        this.nbSlots = nbSlots;
    }

    public Long getId() {
        return id;
    }

    public CourseType getType() {
        return type;
    }

    public void setType(CourseType type) {
        this.type = type;
    }

    public int getSlotDuration() {
        return slotDuration;
    }

    public void setSlotDuration(int slotDuration) {
        this.slotDuration = slotDuration;
    }

    public int getNbSlots() {
        return nbSlots;
    }

    public void setNbSlots(int nbSlots) {
        this.nbSlots = nbSlots;
    }

    public List<Room> getCompatibleRooms() {
        return compatibleRooms;
    }

    public void setCompatibleRooms(List<Room> compatibleRooms) {
        this.compatibleRooms = compatibleRooms;
    }

    public void addCompatibleRoom(Room room) {
        this.compatibleRooms.add(room);
    }

    public List<Teacher> getTeachers() {
        return teachers;
    }

    public void setTeachers(List<Teacher> teachers) {
        this.teachers = teachers;
    }

    @Override
    public String toString() {
        return String.format("CoursePart{type=%s}", type);
    }

    public Course getCourse() {
        return course;
    }
    
    public void setCourse(Course course) {
        this.course = course;
    }
    
}
