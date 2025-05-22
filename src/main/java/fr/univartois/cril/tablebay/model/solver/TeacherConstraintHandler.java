package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.BoolVar;
import org.chocosolver.solver.variables.Task;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TeacherConstraintHandler {
    private final Model model;
    private final List<Teacher> teachers;
    private final int slotsPerDay;

    public TeacherConstraintHandler(Model model, List<Teacher> teachers) {
        this.model = model;
        this.teachers = teachers;
        this.slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;
    }

    public void sessionNoOverlap(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            if (sessions.isEmpty()) continue;
            
            teacherNoOverlap(sessions);
        }
    }
    
    /**
     * For each teacher, creates cumulative constraints to ensure they only teach one course at a time
     */
    private void teacherNoOverlap(List<ScheduledCoursePart> sessions) {
        Task[] tasks = new Task[sessions.size()];
        IntVar[] heights = new IntVar[sessions.size()];
        
        for (int i = 0; i < sessions.size(); i++) {
            ScheduledCoursePart session = sessions.get(i);
            int duration = session.getCoursePart().getSlotDuration();
            tasks[i] = model.taskVar(session.getStartTime(), duration);
            heights[i] = model.intVar(1);
        }
        
        IntVar capacity = model.intVar(1);
        model.cumulative(tasks, heights, capacity, true).post();
    }

    /**
     * Constraint about maximum taught days per week
     * @param courses List of course parts to be scheduled
     * @param coursePartsMap Mapping between course parts and their scheduled sessions
     */
    public void limitTeachingDaysPerWeek(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (Teacher teacher : teachers) {
            int maxDays = teacher.getMaxTaughtDays();
            if (maxDays >= 7) continue; // No effective constraint
            
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            if (sessions.isEmpty()) continue;
            
            // Create boolean variables for each day more efficiently
            BoolVar[] teachingDays = new BoolVar[7];
            for (int day = 0; day < 7; day++) {
                teachingDays[day] = model.boolVar(teacher.getName() + "_teaches_day_" + day);
                
                // Link directly with sessions of this day
                linkDayToSessions(teacher, day, sessions, teachingDays[day]);
            }
            
            // Use count constraint to limit the number of teaching days
            IntVar teachingDayCount = model.intVar(teacher.getName() + "_teaching_day_count", 0, maxDays);
            model.count(1, teachingDays, teachingDayCount).post();
            model.arithm(teachingDayCount, "<=", maxDays).post();
        }
    }

    /**
     * Optimized day-sessions linking
     */
    private void linkDayToSessions(Teacher teacher, int day, List<ScheduledCoursePart> sessions, BoolVar teachingDay) {
        int dayStart = day * slotsPerDay;
        int dayEnd = (day + 1) * slotsPerDay - 1;
        
        List<BoolVar> sessionOnDayVars = new ArrayList<>();
        
        for (ScheduledCoursePart session : sessions) {
            IntVar startTime = session.getStartTime();
            
            // Filtering: if the session cannot be on this day, ignore it
            if (startTime.getUB() < dayStart || startTime.getLB() > dayEnd) {
                continue;
            }
            
            BoolVar sessionOnDay = model.boolVar();
            model.and(
                model.arithm(startTime, ">=", dayStart),
                model.arithm(startTime, "<=", dayEnd)
            ).reifyWith(sessionOnDay);
            
            sessionOnDayVars.add(sessionOnDay);
        }
        
        if (!sessionOnDayVars.isEmpty()) {
            // If at least one session is on this day, then teachingDay = 1
            model.max(teachingDay, sessionOnDayVars.toArray(new BoolVar[0])).post();
        } else {
            // No session possible on this day
            model.arithm(teachingDay, "=", 0).post();
        }
    }

    
    /**
     * Gets all scheduled course parts assigned to a specific teacher
     * @param teacher The teacher to find sessions for
     * @return A list of scheduled course parts assigned to the teacher
     */
    private List<ScheduledCoursePart> getSessionsForTeacher(Teacher teacher, List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        List<ScheduledCoursePart> result = new ArrayList<>();
        for (CoursePart cp : courses) {
            if (cp.getTeacher() != null && cp.getTeacher().equals(teacher)) {
                result.addAll(coursePartsMap.get(cp));
            }
        }
        return result;
    }
    
    /**
     * Constraint about maximum number of gaps in a teacher's schedule per day
     * A gap is defined as a period where the teacher is available but not teaching,
     * situated between two teaching sessions on the same day
     * @param courses List of course parts to be scheduled
     * @param coursePartsMap Mapping between course parts and their scheduled sessions
     */
    public void limitGapsPerDay(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (Teacher teacher : teachers) {
            int maxGaps = teacher.getMaxGaps();
            if (maxGaps >= slotsPerDay) continue; // No effective constraint
            
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            if (sessions.size() <= 1) continue; // No possible gaps
            
            for (int day = 0; day < 7; day++) {
                constrainGapsForDay(teacher, sessions, day, maxGaps);
            }
        }
    }
    
    private void constrainGapsForDay(Teacher teacher, List<ScheduledCoursePart> sessions, int day, int maxGaps) {
        List<ScheduledCoursePart> daySessions = getSessionsForDay(sessions, day);
        if (daySessions.size() <= 1) return;
        
        // Use a more direct approach to count gaps
        BoolVar[] slotOccupied = createSlotOccupiedVariables(teacher, daySessions, day);
        
        // Create variables for gaps between consecutive sessions
        List<BoolVar> gapVars = new ArrayList<>();
        
        for (int slot = 0; slot < slotsPerDay - 1; slot++) {
            int absoluteSlot = day * slotsPerDay + slot;
            
            // If the teacher is not available, this is not a gap
            if (!teacher.isAvailableForCourse(absoluteSlot)) continue;
            
            // A gap exists if this slot is free AND there are courses before and after
            BoolVar isGap = model.boolVar(teacher.getName() + "_gap_day" + day + "_slot" + slot);
            
            // Gap = free slot AND (courses before OR courses after)
            BoolVar slotFree = slotOccupied[slot].not();
            BoolVar hasCoursesAround = createHasCoursesAroundVariable(slotOccupied, slot);
            
            model.and(slotFree, hasCoursesAround).reifyWith(isGap);
            gapVars.add(isGap);
        }
        
        // Constrain the total number of gaps using count constraint
        if (!gapVars.isEmpty()) {
            IntVar totalGaps = model.intVar(teacher.getName() + "_total_gaps_day" + day, 0, maxGaps);
            model.count(1, gapVars.toArray(new BoolVar[0]), totalGaps).post();
            model.arithm(totalGaps, "<=", maxGaps).post();
        }
    }

    /**
     * Optimized slot occupation variables
     */
    private BoolVar[] createSlotOccupiedVariables(Teacher teacher, List<ScheduledCoursePart> daySessions, int day) {
        BoolVar[] slotOccupied = new BoolVar[slotsPerDay];
        
        for (int slot = 0; slot < slotsPerDay; slot++) {
            slotOccupied[slot] = model.boolVar(teacher.getName() + "_occupied_day" + day + "_slot" + slot);
            
            int absoluteSlot = day * slotsPerDay + slot;
            if (!teacher.isAvailableForCourse(absoluteSlot)) {
                model.arithm(slotOccupied[slot], "=", 0).post();
                continue;
            }
            
            // A slot is occupied if at least one session covers it
            List<BoolVar> sessionCoversSlot = new ArrayList<>();
            
            for (ScheduledCoursePart session : daySessions) {
                BoolVar covers = createSessionCoversSlotVariable(session, absoluteSlot);
                sessionCoversSlot.add(covers);
            }
            
            if (!sessionCoversSlot.isEmpty()) {
                model.max(slotOccupied[slot], sessionCoversSlot.toArray(new BoolVar[0])).post();
            }
        }
        
        return slotOccupied;
    }

    /**
     * Variable to detect if a slot is between 2 courses
     */
    private BoolVar createHasCoursesAroundVariable(BoolVar[] slotOccupied, int slot) {
        BoolVar hasCoursesAround = model.boolVar();
        
        // Look for courses before this slot
        BoolVar hasCoursesBefore = model.boolVar();
        List<BoolVar> coursesBefore = new ArrayList<>();
        for (int i = 0; i < slot; i++) {
            coursesBefore.add(slotOccupied[i]);
        }
        if (!coursesBefore.isEmpty()) {
            model.max(hasCoursesBefore, coursesBefore.toArray(new BoolVar[0])).post();
        }
        
        // Look for courses after this slot
        BoolVar hasCoursesAfter = model.boolVar();
        List<BoolVar> coursesAfter = new ArrayList<>();
        for (int i = slot + 1; i < slotOccupied.length; i++) {
            coursesAfter.add(slotOccupied[i]);
        }
        if (!coursesAfter.isEmpty()) {
            model.max(hasCoursesAfter, coursesAfter.toArray(new BoolVar[0])).post();
        }
        
        model.and(hasCoursesBefore, hasCoursesAfter).reifyWith(hasCoursesAround);
        return hasCoursesAround;
    }

    /**
     * Creates a boolean variable indicating if a session covers a given slot
     */
    private BoolVar createSessionCoversSlotVariable(ScheduledCoursePart session, int absoluteSlot) {
        BoolVar covers = model.boolVar();
        IntVar startTime = session.getStartTime();
        int duration = session.getCoursePart().getSlotDuration();
        
        // Create a variable for the end time
        IntVar endTime = model.intVar(0, TimeTableSolver.MAX_SLOT_PER_DAY * 7);
        model.arithm(endTime, "=", startTime, "+", duration).post();
        
        model.and(
            model.arithm(startTime, "<=", absoluteSlot),
            model.arithm(endTime, ">", absoluteSlot)
        ).reifyWith(covers);
        
        return covers;
    }
    
    /**
     * Gets all sessions for a given day
     */
    private List<ScheduledCoursePart> getSessionsForDay(List<ScheduledCoursePart> sessions, int day) {
        List<ScheduledCoursePart> daySessions = new ArrayList<>();
        int dayStartSlot = day * slotsPerDay;
        int dayEndSlot = (day + 1) * slotsPerDay - 1;
        
        for (ScheduledCoursePart session : sessions) {
            if (session.getStartTime().getLB() <= dayEndSlot && 
                session.getStartTime().getUB() >= dayStartSlot) {
                daySessions.add(session);
            }
        }
        
        return daySessions;
    }
}