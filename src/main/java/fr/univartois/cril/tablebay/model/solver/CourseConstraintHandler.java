package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Task;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CoursePartOrder;

import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

public class CourseConstraintHandler {
    private final Model model;
    private final int maxPossibleSlot;

    public CourseConstraintHandler(Model model) {
        this.model = model;
        this.maxPossibleSlot = TimeTableSolver.MAX_SLOT_PER_DAY * 7;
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
 * Adds constraints to enforce that parallel courses are scheduled at the same time
 * @param courses List of course parts to be scheduled
 * @param coursePartsMap Mapping between course parts and their scheduled sessions
 */
public void addParallelCourseConstraints(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
    for (CoursePart cp : courses) {
        List<CoursePart> parallelCourses = cp.getParallelCourseParts();
        if (parallelCourses == null || parallelCourses.isEmpty()) {
            continue;
        }
        
        List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
        if (sessions == null || sessions.isEmpty()) {
            continue;
        }
        
        for (CoursePart parallelCp : parallelCourses) {
            List<ScheduledCoursePart> parallelSessions = coursePartsMap.get(parallelCp);
            if (parallelSessions == null || parallelSessions.isEmpty() || (sessions.size() != parallelSessions.size())) {
                continue;
            }
            
            for (int i = 0; i < sessions.size(); i++) {
                IntVar startTime1 = sessions.get(i).getStartTime();
                IntVar startTime2 = parallelSessions.get(i).getStartTime();
                
                model.arithm(startTime1, "=", startTime2).post();
                
                IntVar room1 = sessions.get(i).getRoomIndex();
                IntVar room2 = parallelSessions.get(i).getRoomIndex();
                model.arithm(room1, "!=", room2).post();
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
        // Group course parts by their main course
        Map<Course, List<CoursePart>> coursePartsPerCourse = groupCoursePartsByCourse(courses);
        
        // For each course, enforce ordering of its parts
        for (Map.Entry<Course, List<CoursePart>> entry : coursePartsPerCourse.entrySet()) {
            List<CoursePart> courseParts = entry.getValue();
            
            // Get parts with defined ordering
            List<CoursePart> orderedParts = getPartsWithOrder(courseParts);
            
            // Sort parts by their order value
            sortCoursePartsByOrder(orderedParts);
            
            // Apply ordering constraints
            applyOrderConstraints(orderedParts, courseParts, coursePartsMap);
        }
    }

    /**
     * Groups course parts by their parent course
     */
    private Map<Course, List<CoursePart>> groupCoursePartsByCourse(List<CoursePart> courses) {
        Map<Course, List<CoursePart>> coursePartsPerCourse = new HashMap<>();
        
        for (CoursePart part : courses) {
            Course mainCourse = part.getCourse();
            if (mainCourse != null) {
                coursePartsPerCourse.computeIfAbsent(mainCourse, k -> new ArrayList<>()).add(part);
            }
        }
        
        return coursePartsPerCourse;
    }

    /**
     * Filters course parts to only those with a defined order
     */
    private List<CoursePart> getPartsWithOrder(List<CoursePart> courseParts) {
        List<CoursePart> orderedParts = new ArrayList<>();
        
        for (CoursePart part : courseParts) {
            if (part.getOrder() != CoursePartOrder.NONE) {
                orderedParts.add(part);
            }
        }
        
        return orderedParts;
    }

    /**
     * Sorts course parts by their order value
     */
    private void sortCoursePartsByOrder(List<CoursePart> orderedParts) {
        Collections.sort(orderedParts, 
            Comparator.comparingInt(part -> part.getOrder().getValue()));
    }

    /**
     * Apply ordering constraints between course parts
     */
    private void applyOrderConstraints(List<CoursePart> orderedParts, List<CoursePart> allParts, 
                                     Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (int i = 0; i < orderedParts.size(); i++) {
            CoursePart currentPart = orderedParts.get(i);
            
            for (CoursePart otherPart : allParts) {
                // Skip self-comparison
                if (currentPart == otherPart) {
                    continue;
                }
                
                // If the other part should come after the current part
                if (shouldComeAfter(currentPart, otherPart)) {
                    enforceOrder(currentPart, otherPart, coursePartsMap);
                }
            }
        }
    }

    /**
     * Determines if otherPart should be scheduled after currentPart
     */
    private boolean shouldComeAfter(CoursePart currentPart, CoursePart otherPart) {
        return otherPart.getOrder() == CoursePartOrder.NONE || 
               otherPart.getOrder().getValue() > currentPart.getOrder().getValue();
    }

    /**
     * Enforces that part2 must be scheduled after part1 has completed
     */
    private void enforceOrder(CoursePart part1, CoursePart part2, 
                            Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        List<ScheduledCoursePart> sessions1 = coursePartsMap.get(part1);
        List<ScheduledCoursePart> sessions2 = coursePartsMap.get(part2);
        
        if (sessions1 == null || sessions2 == null || sessions1.isEmpty() || sessions2.isEmpty()) {
            return;
        }
    
        // Find the latest end time of part1 sessions
        IntVar latestEnd = calculateLatestEndTime(part1, sessions1);
        
        // Make sure all sessions of part2 start after the latest end time of part1
        for (ScheduledCoursePart session2 : sessions2) {
            model.arithm(session2.getStartTime(), ">=", latestEnd).post();
        }
    }

    /**
     * Calculates the latest end time for a set of sessions
     */
    private IntVar calculateLatestEndTime(CoursePart part, List<ScheduledCoursePart> sessions) {
        if (sessions.size() == 1) {
            IntVar end = model.intVar("end_" + part.toString(), 0, maxPossibleSlot);
            model.arithm(end, "=", sessions.get(0).getStartTime(), "+", part.getSlotDuration()).post();
            return end;
        }
        
        // Create variables for the end time of each session
        List<IntVar> endTimes = new ArrayList<>();
        for (ScheduledCoursePart session : sessions) {
            IntVar end = model.intVar("end_" + session.getCoursePart().toString(), 0, maxPossibleSlot);
            model.arithm(end, "=", session.getStartTime(), "+", part.getSlotDuration()).post();
            endTimes.add(end);
        }
        
        // Find the maximum end time
        IntVar maxEnd = model.intVar("max_end_" + part.toString(), 0, maxPossibleSlot);
        model.max(maxEnd, endTimes.toArray(new IntVar[0])).post();
        return maxEnd;
    }
}