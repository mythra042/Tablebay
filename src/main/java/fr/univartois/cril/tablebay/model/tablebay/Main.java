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
        WeekAvailability weekAvailability1 = WeekAvailability.newRegularWeek(21);
        WeekAvailability weekAvailability2 = WeekAvailability.newRegularWeek(21);

        DayAvailability monday1 = weekAvailability1.get(DayOfWeek.MONDAY);
        monday1.setAvailability(0, Availability.UNAVAILABLE);  // 8h-8h30
        monday1.setAvailability(1, Availability.UNAVAILABLE);  // 8h30-9h
        monday1.setAvailability(2, Availability.UNAVAILABLE);  // 9h-9h30

        DayAvailability tuesday1 = weekAvailability1.get(DayOfWeek.TUESDAY);
        tuesday1.setAvailability(0, Availability.UNAVAILABLE);  // 8h-8h30
        tuesday1.setAvailability(1, Availability.AVAILABLE);  // 8h30-9h

        Teacher t1 = new Teacher("TEST1", "TEST1", "a", "1234", 3, 5, 2, weekAvailability1);

        DayAvailability monday2 = weekAvailability2.get(DayOfWeek.MONDAY);
        monday2.setAvailability(0, Availability.UNAVAILABLE);  // 8h-8h30
        monday2.setAvailability(1, Availability.AVAILABLE);  // 8h30-9h

        DayAvailability wednesday2 = weekAvailability2.get(DayOfWeek.WEDNESDAY);
        wednesday2.setAvailability(0, Availability.AVAILABLE);  // 8h-8h30
        wednesday2.setAvailability(1, Availability.AVAILABLE);  // 8h30-9h

        Teacher t2 = new Teacher("TEST2", "TEST2", "aa", "1234", 4, 6, 2, weekAvailability2);

        CoursePart cp1 = new CoursePart(CourseType.LECTURE, 2); 
        CoursePart cp2 = new CoursePart(CourseType.LECTURE, 2); 

        List<Teacher> teachers = new ArrayList<>();
        teachers.add(t1);
        teachers.add(t2);  
        
        cp1.setTeachers(teachers.subList(0, 1));
        cp2.setTeachers(teachers.subList(1, 2)); 

        List<CoursePart> courses = new ArrayList<>();
        courses.add(cp1);
        courses.add(cp2);

        TimeTableSolver solver = new TimeTableSolver(courses, teachers, 21);
        solver.solve();
    }
}
