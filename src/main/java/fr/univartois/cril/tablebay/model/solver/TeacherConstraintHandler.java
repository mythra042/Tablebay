package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Task;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TeacherConstraintHandler {
    private final Model model;
    private final List<Teacher> teachers;

    public TeacherConstraintHandler(Model model, List<Teacher> teachers) {
        this.model = model;
        this.teachers = teachers;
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
            if (maxDays >= 7) continue;
            
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher, courses, coursePartsMap);
            if (sessions.isEmpty()) continue;
            
            // 0 = nothing planned on this day, else it's 1
            IntVar[] teachingDayIndicators = new IntVar[7];
            for (int day = 0; day < 7; day++) {
                teachingDayIndicators[day] = model.intVar("teaching_day_" + teacher.getName() + "_" + day, 0, 1);
            }
            
            // For each session, constraint the corresponding day variable to 1 if a session is scheduled on that day
            int slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;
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
}