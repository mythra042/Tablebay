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

        // Contrainte : un enseignant ne peut pas avoir deux cours en même temps
        for (Teacher teacher : teachers) {
            List<CoursePart> taughtCourses = new ArrayList<>();

            for (CoursePart cp : courses) {
                if (cp.getTeachers().contains(teacher)) {
                    taughtCourses.add(cp);
                }
            }
            for (int i = 0; i < taughtCourses.size(); i++) {
                for (int j = i + 1; j < taughtCourses.size(); j++) {
                    ScheduledCoursePart cp1 = scheduledMap.get(taughtCourses.get(i));
                    ScheduledCoursePart cp2 = scheduledMap.get(taughtCourses.get(j));
            
                    int dur1 = taughtCourses.get(i).getSlotDuration();
                    int dur2 = taughtCourses.get(j).getSlotDuration();
            
                    // Contrainte : les créneaux ne doivent pas se chevaucher
                    model.or(
                        model.arithm(cp1.getStartTime(), ">=", cp2.getStartTime(), "+", dur2),
                        model.arithm(cp2.getStartTime(), ">=", cp1.getStartTime(), "+", dur1)
                    ).post();
                }
            }
            
        }

        Solver solver = model.getSolver();
        if (solver.solve()) {
            System.out.println("SAT");
        } else {
            System.out.println("UNSAT!");
        }
    }
}
