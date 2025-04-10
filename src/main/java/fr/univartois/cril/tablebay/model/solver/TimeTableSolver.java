package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.util.*;

public class TimeTableSolver {

    private final List<CoursePart> courses;
    private final List<Teacher> teachers;
    private final int maxSlotsPerWeek;
    public final static int MAX_SLOT_PER_DAY =21;

    public TimeTableSolver(List<CoursePart> courses, List<Teacher> teachers, int maxSlotsPerWeek) {
        this.courses = courses;
        this.teachers = teachers;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
    }

    public void solve() {
        Model model = new Model("test Timetable");

        Map<CoursePart, ScheduledCoursePart> scheduledMap = new HashMap<>();
        for (CoursePart cp : courses) {
            IntVar startTime = model.intVar("start_" + cp.toString(), 0, maxSlotsPerWeek - 1);
            scheduledMap.put(cp, new ScheduledCoursePart(cp, startTime));
        }

        // Constraint: A Teacher cannot have 2 courses at the same time
        for (Teacher teacher : teachers) {
            List<CoursePart> taughtCourses = new ArrayList<>();

            for (CoursePart cp : courses) {
                if (cp.getTeachers().contains(teacher)) {
                    taughtCourses.add(cp);
                }
            }

            // Contrainte de chevauchement des cours
            for (int i = 0; i < taughtCourses.size(); i++) {
                for (int j = i + 1; j < taughtCourses.size(); j++) {
                    ScheduledCoursePart cp1 = scheduledMap.get(taughtCourses.get(i));
                    ScheduledCoursePart cp2 = scheduledMap.get(taughtCourses.get(j));

                    int dur1 = taughtCourses.get(i).getSlotDuration();
                    int dur2 = taughtCourses.get(j).getSlotDuration();

                    model.or(
                            model.arithm(cp1.getStartTime(), ">=", cp2.getStartTime(), "+", dur2),
                            model.arithm(cp2.getStartTime(), ">=", cp1.getStartTime(), "+", dur1)
                    ).post();
                }
            }

            // Constraint: A Teacher must be available
            for (CoursePart cp : taughtCourses) {
                for (ScheduledCoursePart scheduledCp : scheduledMap.values()) {
                    if (scheduledCp.getCoursePart().equals(cp)) {
                        int startSlot = scheduledCp.getStartTime().getLB();
                        int endSlot = startSlot + cp.getSlotDuration();
                        for (int slot = startSlot; slot < endSlot; slot++) {
                            if (!teacher.isAvailableForCourse(cp, slot)) {
                                model.arithm(scheduledCp.getStartTime(), "=", slot).post();
                            }
                        }
                    }
                }
            }
        }

        Solver solver = model.getSolver();
        if (solver.solve()) {
            System.out.println("SAT");

            // temp print the timetable for each Teacher
            System.out.println("\nEmploi du temps des enseignants :");
            for (Teacher teacher : teachers) {
                System.out.println("\nEmploi du temps pour " + teacher.getName() +":");
                for (CoursePart course : courses) {
                    if (course.getTeachers().contains(teacher)) {
                        ScheduledCoursePart scheduledCoursePart = scheduledMap.get(course);
                        int startTime = scheduledCoursePart.getStartTime().getValue();
                        System.out.println(course.toString() + " : " + startTime);
                    }
                }
            }
        } else {
            System.out.println("UNSAT!");
        }
    }
}
