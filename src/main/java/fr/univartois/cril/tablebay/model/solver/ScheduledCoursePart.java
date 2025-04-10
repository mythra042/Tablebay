package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;

public class ScheduledCoursePart {
    public CoursePart coursePart;
    public IntVar startTime;
    public IntVar roomIndex;

    public ScheduledCoursePart(CoursePart coursePart, IntVar startTime, IntVar roomIndex) {
        this.coursePart = coursePart;
        this.startTime = startTime;
        this.roomIndex = roomIndex;
    }

    public CoursePart getCoursePart() {
        return this.coursePart;
    }
    
    public IntVar getStartTime(){
        return this.startTime;
    }
    
    public IntVar getRoomIndex() {
        return this.roomIndex;
    }
}
