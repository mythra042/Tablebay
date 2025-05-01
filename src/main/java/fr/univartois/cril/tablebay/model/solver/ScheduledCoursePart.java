package fr.univartois.cril.tablebay.model.solver;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import jakarta.persistence.*;

import org.chocosolver.solver.variables.IntVar;

@Entity
public class ScheduledCoursePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private CoursePart coursePart;

    private int computedSlot;     // Valeur calculée du créneau horaire (ex : 17)
    private int computedRoom;     // Index de la salle (ex : 2 pour Salle C)

    @Transient
    @JsonIgnore
    private IntVar startTime;

    @Transient
    @JsonIgnore
    private IntVar roomIndex;

    public ScheduledCoursePart() {
    }

    public ScheduledCoursePart(CoursePart coursePart, IntVar startTime, IntVar roomIndex) {
        this.coursePart = coursePart;
        this.startTime = startTime;
        this.roomIndex = roomIndex;
    }

    public void finalizeValues() {
        if (startTime != null && roomIndex != null) {
            this.computedSlot = startTime.getValue();
            this.computedRoom = roomIndex.getValue();
        }
    }

    // Getters et setters nécessaires

    public Long getId() {
        return id;
    }

    public CoursePart getCoursePart() {
        return coursePart;
    }

    public void setCoursePart(CoursePart coursePart) {
        this.coursePart = coursePart;
    }

    public int getComputedSlot() {
        return computedSlot;
    }

    public void setComputedSlot(int computedSlot) {
        this.computedSlot = computedSlot;
    }

    public int getComputedRoom() {
        return computedRoom;
    }

    public void setComputedRoom(int computedRoom) {
        this.computedRoom = computedRoom;
    }

    public IntVar getStartTime() {
        return startTime;
    }

    public IntVar getRoomIndex() {
        return roomIndex;
    }
}
