package fr.univartois.cril.tablebay.model.tablebay;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.course.CourseType;
import fr.univartois.cril.tablebay.model.slots.DayAvailability;
import fr.univartois.cril.tablebay.model.slots.Availability;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        int slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;

        WeekAvailability weekAvailability1 = WeekAvailability.newRegularWeek(slotsPerDay);
        WeekAvailability weekAvailability2 = WeekAvailability.newRegularWeek(slotsPerDay);

        DayAvailability monday1 = weekAvailability1.get(DayOfWeek.MONDAY);
        monday1.setAllAvailability(Availability.UNAVAILABLE);
        DayAvailability tuesday = weekAvailability1.get(DayOfWeek.TUESDAY);
        tuesday.setAllAvailability(Availability.UNAVAILABLE);
        tuesday.setAllAvailability(Availability.UNAVAILABLE);
        DayAvailability wednesday = weekAvailability1.get(DayOfWeek.WEDNESDAY);
        wednesday.setAvailability(0, Availability.UNAVAILABLE);
        wednesday.setAvailability(1, Availability.UNAVAILABLE);

        // Teachers
        Teacher t1 = new Teacher("Prof1", "Dupont", "prof1@univ.fr", "password", 2, 5, 2, weekAvailability1);
        Teacher t2 = new Teacher("Prof2", "Martin", "prof2@univ.fr", "password", 2, 5, 2, weekAvailability2);

        // CoursePart
        CoursePart cp1 = new CoursePart(CourseType.LECTURE, 2); 
        List<Teacher> teachers1 = new ArrayList<>();
        teachers1.add(t1);
        cp1.setTeachers(teachers1);

        CoursePart cp2 = new CoursePart(CourseType.LECTURE, 2); 
        List<Teacher> teachers2 = new ArrayList<>();
        teachers2.add(t2);
        cp2.setTeachers(teachers2);

        List<CoursePart> courses = new ArrayList<>();
        courses.add(cp1);
        courses.add(cp2);

        List<Teacher> allTeachers = new ArrayList<>();
        allTeachers.add(t1);
        allTeachers.add(t2);

        TimeTableSolver solver = new TimeTableSolver(courses, allTeachers, 7 * slotsPerDay);
        solver.solve();
    }
}