package fr.univartois.cril.tablebay.model.tablebay;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CoursePartOrder;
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
        weekAvailability1.setWeekendsUnavailable();
        WeekAvailability weekAvailability2 = WeekAvailability.newRegularWeek(slotsPerDay);
        weekAvailability2.setWeekendsUnavailable();

        DayAvailability monday = weekAvailability1.get(DayOfWeek.MONDAY);
        monday.setAllAvailability(Availability.UNAVAILABLE);
        DayAvailability tuesday = weekAvailability1.get(DayOfWeek.TUESDAY);
        tuesday.setAllAvailability(Availability.UNAVAILABLE);
        DayAvailability wednesday = weekAvailability1.get(DayOfWeek.WEDNESDAY);
        wednesday.setAvailability(0, Availability.UNAVAILABLE);
        wednesday.setAvailability(1, Availability.UNAVAILABLE);

        WeekAvailability lectureAvailability = WeekAvailability.newRegularWeek(slotsPerDay);
        for (DayOfWeek day : DayOfWeek.values()) {
            DayAvailability dayAvail = lectureAvailability.get(day);
            for (int i = 16; i < slotsPerDay; i++) {
                dayAvail.setAvailability(i, Availability.UNAVAILABLE);
            }
        }
        lectureAvailability.setWeekendsUnavailable();
        lectureAvailability.get(DayOfWeek.MONDAY).setAllAvailability(Availability.UNAVAILABLE);
    
        WeekAvailability practicalAvailability = WeekAvailability.newRegularWeek(slotsPerDay);
        practicalAvailability.setWeekendsUnavailable();
        Teacher t1 = new Teacher("Prof1", "Dupont", "a", "password", 2, 5,  weekAvailability1,0);
        Teacher t2 = new Teacher("Prof2", "Martin", "aa", "password", 2, 5, weekAvailability2,50);

        Room r1 = new Room("A101");
        Room r2 = new Room("B202");
        Room r3 = new Room("C303");
        
        List<Room> rooms = Arrays.asList(r1, r2, r3);
        Course algorithmCourse = new Course("Algorithmes", 40, t1);
        Course databaseCourse = new Course("Base de Données",  30, t2);
        // ----- Algo
        CoursePart algLecture = new CoursePart(CourseType.LECTURE, 1, 4,CoursePartOrder.SECOND);
        algLecture.setTeacher(t1);
        algLecture.setCompatibleRooms(Arrays.asList(r1));
        algLecture.setAvailability(lectureAvailability);
        algorithmCourse.setLecture(algLecture);
        
        CoursePart algTutorial = new CoursePart(CourseType.TUTORIAL, 4, 2,CoursePartOrder.FIRST);
        algTutorial.setTeacher(t1);
        algTutorial.setCompatibleRooms(Arrays.asList(r1)); 
        algorithmCourse.setTutorial(algTutorial);

        CoursePart algPractical = new CoursePart(CourseType.PRACTICAL, 4, 2,CoursePartOrder.THIRD);
        algPractical.setTeacher(t1);
        algPractical.setCompatibleRooms(Arrays.asList(r1)); 
        algorithmCourse.setPractical(algPractical);
        // ---------------------------------------------------------------------

        // BDD
        CoursePart bddLecture = new CoursePart(CourseType.LECTURE, 1, 16);
        bddLecture.setTeacher(t2);
        bddLecture.setCompatibleRooms(Arrays.asList(r3));
        bddLecture.setAvailability(lectureAvailability);
        databaseCourse.setLecture(bddLecture);
        
        CoursePart bddPractical = new CoursePart(CourseType.PRACTICAL, 5, 2);
        bddPractical.setTeacher(t2);
        bddPractical.setCompatibleRooms(Arrays.asList(r2));
        bddPractical.setAvailability(practicalAvailability);
        databaseCourse.setPractical(bddPractical);
        
        // ---------------------------------------------------------------------
        List<CoursePart> allCourseParts = new ArrayList<>();
        allCourseParts.addAll(algorithmCourse.getAllCourseParts());
        allCourseParts.addAll(databaseCourse.getAllCourseParts());
        List<Teacher> allTeachers = Arrays.asList(t1, t2);

        TimeTableSolver solver = new TimeTableSolver(allCourseParts, allTeachers, rooms, 7 * slotsPerDay, new ArrayList<>());
        solver.solve();
    }
}
