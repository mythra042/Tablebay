package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;

public class ScheduledCoursePart {
    public CoursePart coursePart;
    public IntVar startTime;

    public ScheduledCoursePart(CoursePart coursePart, IntVar startTime) {
        this.coursePart = coursePart;
        this.startTime = startTime;
    }

    public CoursePart getCoursePart() {
        return this.coursePart;
    }
    
    public IntVar getStartTime(){
        return this.startTime;
    }
}
