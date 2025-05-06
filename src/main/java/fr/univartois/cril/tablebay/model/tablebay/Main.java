package fr.univartois.cril.tablebay.model.tablebay;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CoursePartOrder;
import fr.univartois.cril.tablebay.model.group.GroupType;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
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

        // Create availabilities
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
        
        // Create teachers
        Teacher t1 = new Teacher("Prof1", "Dupont", "a", "password", 2, 5, weekAvailability1, 50);
        Teacher t2 = new Teacher("Prof2", "Martin", "aa", "password", 2, 5, weekAvailability2, 50);
        Teacher t3 = new Teacher("Prof3", "Bernard", "ab", "password", 2, 5, weekAvailability2, 40);

        // Create rooms 
        Room r1 = new Room("A101");
        Room r2 = new Room("B202");
        Room r3 = new Room("C303");
        Room r4 = new Room("D404");
        
        List<Room> rooms = Arrays.asList(r1, r2, r3, r4);
        
        // Create student groups
        // LECTURE
        StudentGroup infoG1 = new StudentGroup("INFO-G1", GroupType.LECTURE);
        StudentGroup infoG2 = new StudentGroup("INFO-G2", GroupType.LECTURE);
        
        // TUTO groups
        StudentGroup tdG1 = new StudentGroup("TD-G1", GroupType.TUTORIAL);
        StudentGroup tdG2 = new StudentGroup("TD-G2", GroupType.TUTORIAL);
        StudentGroup tdG3 = new StudentGroup("TD-G3", GroupType.TUTORIAL);
        StudentGroup tdG4 = new StudentGroup("TD-G4", GroupType.TUTORIAL);
        
        // PRAC groups
        StudentGroup tpG1 = new StudentGroup("TP-G1", GroupType.PRACTICAL);
        StudentGroup tpG2 = new StudentGroup("TP-G2", GroupType.PRACTICAL);
        StudentGroup tpG3 = new StudentGroup("TP-G3", GroupType.PRACTICAL);
        StudentGroup tpG4 = new StudentGroup("TP-G4", GroupType.PRACTICAL);
        StudentGroup tpG5 = new StudentGroup("TP-G5", GroupType.PRACTICAL);
        StudentGroup tpG6 = new StudentGroup("TP-G6", GroupType.PRACTICAL);
        StudentGroup tpG7 = new StudentGroup("TP-G7", GroupType.PRACTICAL);
        StudentGroup tpG8 = new StudentGroup("TP-G8", GroupType.PRACTICAL);
        
        infoG1.addChildGroup(tdG1);
        infoG1.addChildGroup(tdG2);
        
        infoG2.addChildGroup(tdG3);
        infoG2.addChildGroup(tdG4);
        
        tdG1.addChildGroup(tpG1);
        tdG1.addChildGroup(tpG2);
        
        tdG2.addChildGroup(tpG3);
        tdG2.addChildGroup(tpG4);
        
        tdG3.addChildGroup(tpG5);
        tdG3.addChildGroup(tpG6);
        
        tdG4.addChildGroup(tpG7);
        tdG4.addChildGroup(tpG8);
        
        // Create courses
        Course algorithmCourse = new Course("Algorithmes", 40, t1);
        Course databaseCourse = new Course("Base de Données", 30, t2);
        Course mathCourse = new Course("Mathématiques", 25, t3);
        
        // ----- Algo
        CoursePart algLecture = new CoursePart(CourseType.LECTURE, 1, 4, CoursePartOrder.SECOND);
        algLecture.setTeacher(t1);
        algLecture.setCompatibleRooms(Arrays.asList(r1, r2));
        algLecture.setAvailability(lectureAvailability);
        
        List<StudentGroup> algLectureGroups = new ArrayList<>();
        algLectureGroups.add(infoG1);
        algLectureGroups.add(infoG2);
        algLecture.setGroups(algLectureGroups);
        
        algorithmCourse.setLecture(algLecture);
        
        CoursePart algTutorial = new CoursePart(CourseType.TUTORIAL, 4, 2, CoursePartOrder.FIRST);
        algTutorial.setTeacher(t1);
        algTutorial.setCompatibleRooms(Arrays.asList(r1, r2, r3));
        
        List<StudentGroup> algTutorialGroups = new ArrayList<>();
        algTutorialGroups.add(tdG1);
        algTutorialGroups.add(tdG2);
        algTutorialGroups.add(tdG3);
        algTutorialGroups.add(tdG4);
        algTutorial.setGroups(algTutorialGroups); 
        
        algorithmCourse.setTutorial(algTutorial);

        CoursePart algPractical = new CoursePart(CourseType.PRACTICAL, 8, 2, CoursePartOrder.THIRD);
        algPractical.setTeacher(t1);
        algPractical.setCompatibleRooms(Arrays.asList(r1, r2, r3, r4));
        
        List<StudentGroup> algPracticalGroups = new ArrayList<>();
        algPracticalGroups.add(tpG1);
        algPracticalGroups.add(tpG2);
        algPracticalGroups.add(tpG3);
        algPractical.setGroups(algPracticalGroups);
        
        algorithmCourse.setPractical(algPractical);
        
        // BDD
        CoursePart bddLecture = new CoursePart(CourseType.LECTURE, 1, 4);
        bddLecture.setTeacher(t2);
        bddLecture.setCompatibleRooms(Arrays.asList(r2, r3));
        bddLecture.setAvailability(lectureAvailability);
        
        List<StudentGroup> bddLectureGroups = new ArrayList<>();
        bddLectureGroups.add(infoG1);
        bddLectureGroups.add(infoG2);
        bddLecture.setGroups(bddLectureGroups);
        
        databaseCourse.setLecture(bddLecture);
        
        CoursePart bddPractical = new CoursePart(CourseType.PRACTICAL, 4, 2);
        bddPractical.setTeacher(t2);
        bddPractical.setCompatibleRooms(Arrays.asList(r2, r4));
        bddPractical.setAvailability(practicalAvailability);
        
        List<StudentGroup> bddPracticalGroups = new ArrayList<>();
        bddPracticalGroups.add(tpG1);
        bddPracticalGroups.add(tpG2);
        bddPracticalGroups.add(tpG3);
        bddPracticalGroups.add(tpG4);
        bddPractical.setGroups(bddPracticalGroups); 
        
        databaseCourse.setPractical(bddPractical);
        
        CoursePart mathLecture = new CoursePart(CourseType.LECTURE, 1, 3);
        mathLecture.setTeacher(t3);
        mathLecture.setCompatibleRooms(Arrays.asList(r1, r3));
        mathLecture.setAvailability(lectureAvailability);
        
        List<StudentGroup> mathLectureGroups = new ArrayList<>();
        mathLectureGroups.add(infoG1);
        mathLectureGroups.add(infoG2);
        mathLecture.setGroups(mathLectureGroups);
        
        mathCourse.setLecture(mathLecture);
        
        CoursePart mathTutorial = new CoursePart(CourseType.TUTORIAL, 4, 2);
        mathTutorial.setTeacher(t3);
        mathTutorial.setCompatibleRooms(Arrays.asList(r2, r4));
        
        List<StudentGroup> mathTutorialGroups = new ArrayList<>();
        mathTutorialGroups.add(tdG1);
        mathTutorialGroups.add(tdG2);
        mathTutorialGroups.add(tdG3);
        mathTutorialGroups.add(tdG4);
        mathTutorial.setGroups(mathTutorialGroups);
        
        mathCourse.setTutorial(mathTutorial);
        
        // ---------------------------------------------------------------------
        List<CoursePart> allCourseParts = new ArrayList<>();
        allCourseParts.addAll(algorithmCourse.getAllCourseParts());
        allCourseParts.addAll(databaseCourse.getAllCourseParts());
        allCourseParts.addAll(mathCourse.getAllCourseParts());
        List<Teacher> allTeachers = Arrays.asList(t1, t2, t3);

        TimeTableSolver solver = new TimeTableSolver(allCourseParts, allTeachers, rooms, 7 * slotsPerDay, new ArrayList<>());
        solver.solve();
    }
}