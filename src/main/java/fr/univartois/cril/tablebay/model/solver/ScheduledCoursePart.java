package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.variables.IntVar;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Transient;
import fr.univartois.cril.tablebay.model.course.CoursePart;

public class ScheduledCoursePart {

    private CoursePart coursePart;

    @JsonIgnore
    private IntVar startTime;

    @JsonIgnore
    private IntVar roomIndex;

    public ScheduledCoursePart(CoursePart coursePart, IntVar startTime, IntVar roomIndex) {
        this.coursePart = coursePart;
        this.startTime = startTime;
        this.roomIndex = roomIndex;
    }

    // ---------- Accès pour TimeTableSolver ----------

    public CoursePart getCoursePart() {
        return coursePart;
    }

    public IntVar getStartTime() {
        return startTime;
    }

    public IntVar getRoomIndex() {
        return roomIndex;
    }

    // ---------- Pour Swagger : rendu propre ----------

    @Transient
    public int getComputedSlot() {
        return startTime.getValue();
    }

    @Transient
    public int getComputedRoom() {
        return roomIndex.getValue();
    }
}
