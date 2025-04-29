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
            
            // Get parts with specified orders
            List<CoursePart> orderedParts = new ArrayList<>();
            
            // First collect all parts with defined order values
            for (CoursePart part : courseParts) {
                if (part.getOrder() != CoursePartOrder.NONE) {
                    orderedParts.add(part);
                }
            }
            
            // Sort them by their order values
            orderedParts.sort(Comparator.comparingInt(part -> part.getOrder().getValue()));
            
            // Now enforce that each part comes before all parts with higher order values
            // and all parts without order values
            for (int i = 0; i < orderedParts.size(); i++) {
                CoursePart currentPart = orderedParts.get(i);
                
                for (CoursePart otherPart : courseParts) {
                    // Skip self
                    if (currentPart == otherPart) continue;
                    
                    // If the other part has a higher order value or no order value, 
                    // then the current part should come before it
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
   
    private void enforceOrder(CoursePart part1, CoursePart part2, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        List<ScheduledCoursePart> sessions1 = coursePartsMap.get(part1);
        List<ScheduledCoursePart> sessions2 = coursePartsMap.get(part2);
        
        if (sessions1 == null || sessions2 == null || sessions1.isEmpty() || sessions2.isEmpty()) {
            return;
        }
    
        // Calculate a maximum reasonable value for the bounds
        // This should be the maximum possible slot index in the timetable
        int maxPossibleSlot = TimeTableSolver.MAX_SLOT_PER_DAY * 7; // 7 days * slots per day
        
        IntVar latestEnd = null;
        for (ScheduledCoursePart session1 : sessions1) {
            // Create variable with proper bounds
            IntVar end = model.intVar("end_" + session1.getCoursePart().toString(), 0, maxPossibleSlot);
            model.arithm(end, "=", session1.getStartTime(), "+", part1.getSlotDuration()).post();
            
            if (latestEnd == null) {
                latestEnd = end;
            } else {
                // Create max variable with proper bounds
                IntVar max = model.intVar("max_end", 0, maxPossibleSlot);
                model.max(max, new IntVar[] {latestEnd, end}).post();
                latestEnd = max;
            }
        }
        
        for (ScheduledCoursePart session2 : sessions2) {
            model.arithm(session2.getStartTime(), ">=", latestEnd).post();
        }
        
        System.out.println("Enforcing order: " + part1 + " (order: " + part1.getOrder() + 
                          ") must finish before " + part2 + " (order: " + part2.getOrder() + ")");
    }
}