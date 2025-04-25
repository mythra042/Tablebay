package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Task;
import fr.univartois.cril.tablebay.model.course.CoursePart;

import java.util.List;
import java.util.Map;

public class CourseConstraintHandler {
    private final Model model;

    public CourseConstraintHandler(Model model) {
        this.model = model;
    }

    public void addNonOverlapConstraints(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
            if (sessions == null || sessions.isEmpty()) continue;
            
            courseNoOverlap(cp, sessions);
        }
    }
    /**
     * Adds constraints to prevent overlapping sessions for the same course part
     * Uses cumulative constraints to ensure that sessions of the same course don't overlap
     */
    private void courseNoOverlap(CoursePart cp, List<ScheduledCoursePart> sessions) {
        Task[] tasks = new Task[sessions.size()];
        IntVar[] heights = new IntVar[sessions.size()];

        for (int i = 0; i < sessions.size(); i++) {
            IntVar start = sessions.get(i).getStartTime();
            int duration = cp.getSlotDuration();
            tasks[i] = model.taskVar(start, duration);
            heights[i] = model.intVar(1);
        }
        
        IntVar capacity = model.intVar(1);
        model.cumulative(tasks, heights, capacity, true).post();
    }
}