package fr.univartois.cril.tablebay.model.tablebay;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.course.CourseType;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.slots.DayAvailability;
import fr.univartois.cril.tablebay.model.slots.Availability;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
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
        DayAvailability wednesday = weekAvailability1.get(DayOfWeek.WEDNESDAY);
        wednesday.setAvailability(0, Availability.UNAVAILABLE);
        wednesday.setAvailability(1, Availability.UNAVAILABLE);

        Teacher t1 = new Teacher("Prof1", "Dupont", "a", "password", 2, 5, 2, weekAvailability1);
        Teacher t2 = new Teacher("Prof2", "Martin", "aa", "password", 2, 5, 2, weekAvailability2);

        Room r1 = new Room("A101");
        Room r2 = new Room("B202");
        Room r3 = new Room("C303");
        
        List<Room> rooms = Arrays.asList(r1, r2, r3);
        Course algorithmCourse = new Course("Algorithmes", 40, t1);
        Course databaseCourse = new Course("Base de Données",  30, t2);
        
        CoursePart algLecture = new CoursePart(CourseType.LECTURE, 2, 4);
        algLecture.setTeachers(Arrays.asList(t1));
        algLecture.setCompatibleRooms(Arrays.asList(r1, r3));
        algorithmCourse.setLecture(algLecture);
        
        CoursePart algTutorial = new CoursePart(CourseType.TUTORIAL, 2, 1);
        algTutorial.setTeachers(Arrays.asList(t1));
        algTutorial.setCompatibleRooms(Arrays.asList(r1)); 
        algorithmCourse.setTutorial(algTutorial);
        
        CoursePart bddLecture = new CoursePart(CourseType.LECTURE, 2, 10);
        bddLecture.setTeachers(Arrays.asList(t2));
        bddLecture.setCompatibleRooms(Arrays.asList(r3));
        databaseCourse.setLecture(bddLecture);
        
        CoursePart bddPractical = new CoursePart(CourseType.PRACTICAL, 3, 15);
        bddPractical.setTeachers(Arrays.asList(t2));
        bddPractical.setCompatibleRooms(Arrays.asList(r2));
        databaseCourse.setPractical(bddPractical);
        
        List<CoursePart> allCourseParts = new ArrayList<>();
        allCourseParts.addAll(algorithmCourse.getAllCourseParts());
        allCourseParts.addAll(databaseCourse.getAllCourseParts());
        
        List<Teacher> allTeachers = Arrays.asList(t1, t2);

        TimeTableSolver solver = new TimeTableSolver(allCourseParts, allTeachers, rooms, 7 * slotsPerDay);
        solver.solve();
    }
}