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
     * Adds constraints to prevent a teacher from being scheduled for overlapping sessions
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
     * Constraint about max taught days 
     * @param courses List of course parts to be scheduled
     * @param coursePartsMap Mapping between course parts and their scheduled sessions
     */
    public void limitTeachingDaysPerWeek(List<CoursePart> courses, Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (Teacher teacher : teachers) {
            int maxDays = teacher.getMaxTaughtDays();
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            if (sessions.isEmpty() || (maxDays >= 7)){
                 continue;
            }
            
            // 0 = nothing planned on this day, else it's 1
            IntVar[] teachingDayIndicators = new IntVar[7];
            for (int day = 0; day < 7; day++) {
                teachingDayIndicators[day] = model.intVar("teaching_day_" + teacher.getName() + "_" + day, 0, 1);
            }
            
            // For each session, constraint the corresponding day variable to 1 if a session is scheduled on that day
            for (ScheduledCoursePart session : sessions) {
                IntVar startTime = session.getStartTime();
                for (int day = 0; day < 7; day++) {
                    // Day boundaries
                    int dayStartSlot = day * slotsPerDay;
                    int dayEndSlot = (day + 1) * slotsPerDay - 1;
                    
                    // If startTime is within this day, then teachingDayIndicators[day]=1
                    model.ifThen(
                        model.and(
                            model.arithm(startTime, ">=", dayStartSlot),
                            model.arithm(startTime, "<=", dayEndSlot)
                        ),
                        model.arithm(teachingDayIndicators[day], "=", 1)
                    );
                }
            }
            
            // Here we don't want the sum of teaching day to exceed maxTaughtDays
            IntVar totalTeachingDays = model.intVar("total_teaching_days_" + teacher.getName(), 0, maxDays);
            model.sum(teachingDayIndicators, "=", totalTeachingDays).post();
        }
    }
    
    /**
     * Gets all scheduled course parts assigned to a specific teacher
     * @param teacher The teacher to find sessions for
     * @return A list of scheduled course parts assigned to the teacher
     */
    private List<ScheduledCoursePart> getSessionsForTeacher(Teacher teacher, List<CoursePart> courses, 
                                                         Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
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
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            
            if (sessions.isEmpty() || maxGaps >= slotsPerDay) {
                continue;
            }
            
            for (int day = 0; day < 7; day++) {
                List<ScheduledCoursePart> daySessions = getSessionsForDay(sessions, day);
                
                // If there is 0 or 1 course scheduled for this day, then we can skip because there won't be any gap
                if (daySessions.size() <= 1) {
                    continue;
                }
                
                // Create teaching schedule variables for this day
                BoolVar[] slotHasTeaching = createTeachingSchedule(teacher, daySessions, day);
                
                // Find all valid teaching spans
                List<BoolVar> teachingSpans = findTeachingSpans(teacher, slotHasTeaching, day);
                
                if (teachingSpans.isEmpty()) {
                    continue;
                }
                
                // For each valid span, constrain the number of gaps
                applyGapConstraints(teacher, slotHasTeaching, teachingSpans, day, maxGaps);
            }
        }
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
    
    /**
     * Creates teaching schedule variables for each slot in a day
     */
    private BoolVar[] createTeachingSchedule(Teacher teacher, List<ScheduledCoursePart> daySessions, int day) {
        // sessionAtSlot represents if each session is active at each slot
        BoolVar[][] sessionAtSlot = new BoolVar[daySessions.size()][slotsPerDay];
        
        // Create session slot variables and link them to session times
        for (int i = 0; i < daySessions.size(); i++) {
            createSessionSlotVariables(teacher, daySessions.get(i), sessionAtSlot[i], day, i);
        }
        
        // Create teaching schedule
        BoolVar[] slotHasTeaching = new BoolVar[slotsPerDay];
        for (int slot = 0; slot < slotsPerDay; slot++) {
            slotHasTeaching[slot] = model.boolVar("has_teaching_" + teacher.getName() + "_d" + day + "_s" + slot);
            
            int absoluteSlot = day * slotsPerDay + slot;
            boolean isAvailable = teacher.isAvailableForCourse(absoluteSlot);
            
            if (!isAvailable) {
                model.arithm(slotHasTeaching[slot], "=", 0).post();
                continue;
            }
            
            // A slot has teaching if any session covers it
            BoolVar[] sessionVarsForSlot = new BoolVar[daySessions.size()];
            for (int i = 0; i < daySessions.size(); i++) {
                sessionVarsForSlot[i] = sessionAtSlot[i][slot];
            }
            
            model.max(slotHasTeaching[slot], sessionVarsForSlot).post();
        }
        
        return slotHasTeaching;
    }
    
    /**
     * Creates variables for when a session is active in each slot
     */
    private void createSessionSlotVariables(Teacher teacher, ScheduledCoursePart session, 
                                           BoolVar[] sessionSlots, int day, int sessionIndex) {
        for (int slot = 0; slot < slotsPerDay; slot++) {
            int absoluteSlot = day * slotsPerDay + slot;
            sessionSlots[slot] = model.boolVar("teach_" + teacher.getName() + "_d" + day + 
                                              "_s" + slot + "_c" + sessionIndex);
            
            // Link this boolean to whether the session covers this slot
            IntVar startTime = session.getStartTime();
            int duration = session.getCoursePart().getSlotDuration();
            
            IntVar endTime = model.intVar("end_" + session.getCoursePart().toString() + "_" + sessionIndex, 
                                         0, TimeTableSolver.MAX_SLOT_PER_DAY * 7);
            model.arithm(endTime, "=", startTime, "+", duration).post();
            
            model.ifOnlyIf(
                model.and(
                    model.arithm(startTime, "<=", absoluteSlot),
                    model.arithm(endTime, ">", absoluteSlot)
                ),
                model.arithm(sessionSlots[slot], "=", 1)
            );
        }
    }
    
    /**
     * Identifies all spans where teaching occurs at both start and end
     */
    private List<BoolVar> findTeachingSpans(Teacher teacher, BoolVar[] slotHasTeaching, int day) {
        List<BoolVar> teachingSpans = new ArrayList<>();
        
        for (int start = 0; start < slotsPerDay; start++) {
            for (int end = start + 1; end < slotsPerDay; end++) {
                BoolVar spanHasTeachingAtStart = model.boolVar();
                BoolVar spanHasTeachingAtEnd = model.boolVar();
                
                model.arithm(slotHasTeaching[start], "=", 1).reifyWith(spanHasTeachingAtStart);
                model.arithm(slotHasTeaching[end], "=", 1).reifyWith(spanHasTeachingAtEnd);
                
                BoolVar validSpan = model.boolVar("span_" + teacher.getName() + "_d" + day + 
                                                 "_" + start + "_" + end);
                model.and(spanHasTeachingAtStart, spanHasTeachingAtEnd).reifyWith(validSpan);
                
                if (!validSpan.isInstantiatedTo(0)) {
                    teachingSpans.add(validSpan);
                }
            }
        }
        
        return teachingSpans;
    }
    
    /**
     * Applies constraints on the number of gaps within teaching spans
     */
    private void applyGapConstraints(Teacher teacher, BoolVar[] slotHasTeaching, 
                                    List<BoolVar> teachingSpans, int day, int maxGaps) {
        List<IntVar> gapCounts = new ArrayList<>();
        
        for (BoolVar span : teachingSpans) {
            // Extract span boundaries from variable name
            int[] boundaries = extractSpanBoundaries(span.getName());
            int spanStart = boundaries[0];
            int spanEnd = boundaries[1];
            
            // If span is too short for gaps, skip
            if (span.isInstantiatedTo(0) || spanEnd - spanStart <= 1) {
                continue;
            }
            
            // Count gaps in this span
            IntVar spanGapCount = countGapsInSpan(teacher, slotHasTeaching, span, 
                                                spanStart, spanEnd, day, maxGaps);
            
            // Add this span's gap count to the list
            gapCounts.add(spanGapCount);
        }
        
        // Apply final constraint on maximum gaps if we have any spans
        if (!gapCounts.isEmpty()) {
            IntVar maxGapCount = model.intVar("max_gaps_" + teacher.getName() + "_d" + day, 0, maxGaps);
            model.max(maxGapCount, gapCounts.toArray(new IntVar[0])).post();
            
            // Final constraint: max gap count must not exceed maxGaps
            model.arithm(maxGapCount, "<=", maxGaps).post();
        }
    }
    
    /**
     * Extracts span start and end from variable name
     */
    private int[] extractSpanBoundaries(String spanName) {
        String[] parts = spanName.split("_");
        int spanStart = Integer.parseInt(parts[parts.length - 2]);
        int spanEnd = Integer.parseInt(parts[parts.length - 1]);
        return new int[]{spanStart, spanEnd};
    }
    
    /**
     * Counts gaps in a teaching span
     */
    private IntVar countGapsInSpan(Teacher teacher, BoolVar[] slotHasTeaching, BoolVar span, 
                                  int spanStart, int spanEnd, int day, int maxGaps) {
        // Count gaps in this span
        IntVar[] gapVars = new IntVar[spanEnd - spanStart - 1];
        
        for (int slot = spanStart + 1; slot < spanEnd; slot++) {
            int slotIndex = slot - spanStart - 1;
            int absoluteSlot = day * slotsPerDay + slot;
            boolean isAvailable = teacher.isAvailableForCourse(absoluteSlot);
            
            if (!isAvailable) {
                gapVars[slotIndex] = model.intVar(0); // Not available = not a gap
            } else {
                BoolVar isGap = model.boolVar();
                model.arithm(slotHasTeaching[slot], "=", 0).reifyWith(isGap);
                gapVars[slotIndex] = isGap;
            }
        }
        
        // Calculate total gaps for this span
        IntVar spanGapCount = model.intVar("gaps_" + teacher.getName() + "_d" + day + 
                                          "_s" + spanStart + "_e" + spanEnd, 0, maxGaps);
        
        model.ifThen(
            model.arithm(span, "=", 1),
            model.sum(gapVars, "=", spanGapCount)
        );
        
        return spanGapCount;
    }
}