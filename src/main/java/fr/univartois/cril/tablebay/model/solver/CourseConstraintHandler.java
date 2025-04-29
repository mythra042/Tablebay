package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Task;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CoursePartOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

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

    /**
     * Adds constraints to enforce the order between different parts of the same course.
     * This method ensures that course parts with lower order values  
     * are scheduled before parts with higher order values
     * @param courses List of course parts to be scheduled
     * @param coursePartsMap Mapping between course parts and their scheduled sessions
    */
    public void addCoursePartOrderConstraints(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        Map<Course, List<CoursePart>> coursePartsPerCourse = new HashMap<>();
        
        for (CoursePart part : courses) {
            Course mainCourse = part.getCourse();
            if (mainCourse != null) {
                coursePartsPerCourse.computeIfAbsent(mainCourse, k -> new ArrayList<>()).add(part);
            }
        }
        
        for (Map.Entry<Course, List<CoursePart>> entry : coursePartsPerCourse.entrySet()) {
            Course course = entry.getKey();
            List<CoursePart> courseParts = entry.getValue();
            System.out.println("Processing course " + course.getName() + " with " + courseParts.size() + " parts");
            
            List<CoursePart> orderedParts = new ArrayList<>();
            
            for (CoursePart part : courseParts) {
                if (part.getOrder() != CoursePartOrder.NONE) {
                    orderedParts.add(part);
                }
            }
            
            orderedParts.sort(Comparator.comparingInt(part -> part.getOrder().getValue()));
            
            for (int i = 0; i < orderedParts.size(); i++) {
                CoursePart currentPart = orderedParts.get(i);
                
                for (CoursePart otherPart : courseParts) {
                    if (currentPart == otherPart) continue;
                    
                    if (otherPart.getOrder() == CoursePartOrder.NONE || 
                        otherPart.getOrder().getValue() > currentPart.getOrder().getValue()) {
                        
                        System.out.println("Enforcing order: " + currentPart + " (order: " + 
                                         currentPart.getOrder() + ") must come before " + 
                                         otherPart + " (order: " + otherPart.getOrder() + ")");
                        
                        enforceOrder(currentPart, otherPart, coursePartsMap);
                    }
                }
            }
        }
    }

    /**
     * Enforces a precedence constraint between two course parts.
     * This method ensures that all sessions of part2 start after all sessions of part1 have finished.
     * @param part1 The course part that must precede
     * @param part2 The course part that must follow
     * @param coursePartsMap Mapping between course parts and their scheduled sessions
     */
    private void enforceOrder(CoursePart part1, CoursePart part2, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        List<ScheduledCoursePart> sessions1 = coursePartsMap.get(part1);
        List<ScheduledCoursePart> sessions2 = coursePartsMap.get(part2);
        
        if (sessions1 == null || sessions2 == null || sessions1.isEmpty() || sessions2.isEmpty()) {
            return;
        }
    
        int maxPossibleSlot = TimeTableSolver.MAX_SLOT_PER_DAY * 7;
        
        IntVar latestEnd = null;
        for (ScheduledCoursePart session1 : sessions1) {
            IntVar end = model.intVar("end_" + session1.getCoursePart().toString(), 0, maxPossibleSlot);
            model.arithm(end, "=", session1.getStartTime(), "+", part1.getSlotDuration()).post();
            
            if (latestEnd == null) {
                latestEnd = end;
            } else {
                IntVar max = model.intVar("max_end", 0, maxPossibleSlot);
                model.max(max, new IntVar[] {latestEnd, end}).post();
                latestEnd = max;
            }
        }
        
        for (ScheduledCoursePart session2 : sessions2) {
            model.arithm(session2.getStartTime(), ">=", latestEnd).post();
        }
    }
}