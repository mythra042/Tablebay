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
            enforceContiguityIfNeeded(cp, sessions);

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

/**
     * Adds contiguity constraints if the course part is marked as contiguous
     */
    private void enforceContiguityIfNeeded(CoursePart cp, List<ScheduledCoursePart> sessions) {
        if (Boolean.TRUE.equals(cp.isContiguous())) {
            if (sessions.size() > 1) {
                // Trier les sessions par leur startTime pour appliquer l'ordre
                sessions.sort((s1, s2) -> s1.getStartTime().getId() - s2.getStartTime().getId());

                for (int i = 0; i < sessions.size() - 1; i++) {
                    IntVar start1 = sessions.get(i).getStartTime();
                    IntVar start2 = sessions.get(i + 1).getStartTime();
                    int duration1 = cp.getSlotDuration();
                    model.arithm(start2, "=", start1, "+", duration1).post();
                }
            }
        }
    }
}