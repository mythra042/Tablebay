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

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        int slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;
        int maxSlotsPerWeek = slotsPerDay * 5;
        
        WeekAvailability defaultAvailability = WeekAvailability.newRegularWeek(slotsPerDay);
        
        List<Room> rooms = new ArrayList<>();
        Room room1 = new Room("P301");
        Room room2 = new Room("P302");
        Room room3 = new Room("P303");
        Room room4 = new Room("P304");
        Room room5 = new Room("P305");
        Room room6 = new Room("P306");
        Room room7 = new Room("P307");
        Room room8 = new Room("P308");
        
        rooms.add(room1);
        rooms.add(room2);
        rooms.add(room3);
        rooms.add(room4);
        rooms.add(room5);
        rooms.add(room6);
        rooms.add(room7);
        rooms.add(room8);
        
        List<Teacher> teachers = new ArrayList<>();
        Teacher t1 = new Teacher("t1", "Durand", "math@univ.fr", "password", 0, 7, defaultAvailability,100);
        Teacher t2 = new Teacher("t2", "Martin", "info@univ.fr", "password", 0, 7, defaultAvailability,100);
        Teacher t3 = new Teacher("t3", "Blanc", "phys@univ.fr", "password", 0, 7, defaultAvailability,100);
        Teacher t4 = new Teacher("t4", "Noir", "chimie@univ.fr", "password", 0, 7, defaultAvailability,100);
        Teacher t5 = new Teacher("t5", "Smith", "anglais@univ.fr", "password", 0, 7, defaultAvailability,100);
        Teacher t6 = new Teacher("t6", "Vert", "bio@univ.fr", "password", 0, 7, defaultAvailability,100);
        
        teachers.add(t1);
        teachers.add(t2);
        teachers.add(t3);
        teachers.add(t4);
        teachers.add(t5);
        teachers.add(t6);
        
        StudentGroup l1 = new StudentGroup("L1", GroupType.LECTURE);
        StudentGroup l2 = new StudentGroup("L2", GroupType.LECTURE);
        
        StudentGroup l1td1 = new StudentGroup("L1-TD1", GroupType.TUTORIAL);
        StudentGroup l1td2 = new StudentGroup("L1-TD2", GroupType.TUTORIAL);
        
        StudentGroup l1td1tp1 = new StudentGroup("L1-TD1-TP1", GroupType.PRACTICAL);
        StudentGroup l1td1tp2 = new StudentGroup("L1-TD1-TP2", GroupType.PRACTICAL);
        
        StudentGroup l1td2tp1 = new StudentGroup("L1-TD2-TP1", GroupType.PRACTICAL);
        StudentGroup l1td2tp2 = new StudentGroup("L1-TD2-TP2", GroupType.PRACTICAL);
        
        l1td1.addChildGroup(l1td1tp1);
        l1td1.addChildGroup(l1td1tp2);
        
        l1td2.addChildGroup(l1td2tp1);
        l1td2.addChildGroup(l1td2tp2);
        
        StudentGroup l2td1 = new StudentGroup("L2-TD1", GroupType.TUTORIAL);
        StudentGroup l2td2 = new StudentGroup("L2-TD2", GroupType.TUTORIAL);
        
        List<CoursePart> courseParts = new ArrayList<>();
        
        Course mathCourse = new Course("Mathématiques", 30, t1);
        
        CoursePart mathCM_L1 = new CoursePart(CourseType.LECTURE, 2, 1, CoursePartOrder.FIRST);
        mathCM_L1.setCourse(mathCourse);
        mathCM_L1.setTeacher(t1);
        mathCM_L1.addCompatibleRoom(room1);
        mathCM_L1.addCompatibleRoom(room2);
        mathCM_L1.addGroup(l1);
        l1.addChildGroup(l1td1);
        l1.addChildGroup(l1td2);
        l1.addChildGroup(l1td1tp1);
        l1.addChildGroup(l1td1tp2);

        courseParts.add(mathCM_L1);
        
        CoursePart mathTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        mathTD_L1_1.setCourse(mathCourse);
        mathTD_L1_1.setTeacher(t1);
        mathTD_L1_1.addCompatibleRoom(room3);
        mathTD_L1_1.addCompatibleRoom(room4);
        mathTD_L1_1.addGroup(l1td1);
        courseParts.add(mathTD_L1_1);
        
        CoursePart mathTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        mathTD_L1_2.setCourse(mathCourse);
        mathTD_L1_2.setTeacher(t4);
        mathTD_L1_2.addCompatibleRoom(room3);
        mathTD_L1_2.addCompatibleRoom(room4);
        mathTD_L1_2.addGroup(l1td2);
        courseParts.add(mathTD_L1_2);
        
        mathTD_L1_1.addMutualParallelCoursePart(mathTD_L1_2);
        
        CoursePart mathTP_L1_TD1_1 = new CoursePart(CourseType.PRACTICAL, 2, 1, CoursePartOrder.THIRD);
        mathTP_L1_TD1_1.setCourse(mathCourse);
        mathTP_L1_TD1_1.setTeacher(t1);
        mathTP_L1_TD1_1.addCompatibleRoom(room6);
        mathTP_L1_TD1_1.addCompatibleRoom(room7);
        mathTP_L1_TD1_1.addGroup(l1td1tp1);
        courseParts.add(mathTP_L1_TD1_1);
        
        CoursePart mathTP_L1_TD1_2 = new CoursePart(CourseType.PRACTICAL, 2, 1, CoursePartOrder.THIRD);
        mathTP_L1_TD1_2.setCourse(mathCourse);
        mathTP_L1_TD1_2.setTeacher(t6); 
        mathTP_L1_TD1_2.addCompatibleRoom(room6);
        mathTP_L1_TD1_2.addCompatibleRoom(room7);
        mathTP_L1_TD1_2.addGroup(l1td1tp2);
        courseParts.add(mathTP_L1_TD1_2);
        
        mathTP_L1_TD1_1.addMutualParallelCoursePart(mathTP_L1_TD1_2);
        
        Course infoCourse = new Course("Informatique", 40, t2);
        
        CoursePart infoCM_L1 = new CoursePart(CourseType.LECTURE, 2, 1, CoursePartOrder.FIRST);
        infoCM_L1.setCourse(infoCourse);
        infoCM_L1.setTeacher(t2);
        infoCM_L1.addCompatibleRoom(room1);
        infoCM_L1.addCompatibleRoom(room2);
        infoCM_L1.addGroup(l1);
        courseParts.add(infoCM_L1);
        
        CoursePart infoTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        infoTD_L1_1.setCourse(infoCourse);
        infoTD_L1_1.setTeacher(t2);
        infoTD_L1_1.addCompatibleRoom(room3);
        infoTD_L1_1.addCompatibleRoom(room5);
        infoTD_L1_1.addGroup(l1td1);
        courseParts.add(infoTD_L1_1);
        
        CoursePart infoTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        infoTD_L1_2.setCourse(infoCourse);
        infoTD_L1_2.setTeacher(t5); 
        infoTD_L1_2.addCompatibleRoom(room4);
        infoTD_L1_2.addCompatibleRoom(room5);
        infoTD_L1_2.addGroup(l1td2);
        courseParts.add(infoTD_L1_2);
        
        infoTD_L1_1.addMutualParallelCoursePart(infoTD_L1_2);
        
        Course physCourse = new Course("Physique", 25, t3);
        
        CoursePart physCM_L2 = new CoursePart(CourseType.LECTURE, 2, 1, CoursePartOrder.FIRST);
        physCM_L2.setCourse(physCourse);
        physCM_L2.setTeacher(t3);
        physCM_L2.addCompatibleRoom(room1);
        physCM_L2.addCompatibleRoom(room2);
        physCM_L2.addGroup(l2);
        courseParts.add(physCM_L2);
        
        CoursePart physTD_L2_1 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        physTD_L2_1.setCourse(physCourse);
        physTD_L2_1.setTeacher(t3);
        physTD_L2_1.addCompatibleRoom(room3);
        physTD_L2_1.addCompatibleRoom(room4);
        physTD_L2_1.addGroup(l2td1);
        courseParts.add(physTD_L2_1);
        
        CoursePart physTD_L2_2 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.SECOND);
        physTD_L2_2.setCourse(physCourse);
        physTD_L2_2.setTeacher(t1); 
        physTD_L2_2.addCompatibleRoom(room3);
        physTD_L2_2.addCompatibleRoom(room5);
        physTD_L2_2.addGroup(l2td2);
        courseParts.add(physTD_L2_2);
        
        physTD_L2_1.addMutualParallelCoursePart(physTD_L2_2);
        
        Course anglaisCourse = new Course("Anglais", 20, t5);
        
        CoursePart anglaisTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.FIRST);
        anglaisTD_L1_1.setCourse(anglaisCourse);
        anglaisTD_L1_1.setTeacher(t5);
        anglaisTD_L1_1.addCompatibleRoom(room3);
        anglaisTD_L1_1.addCompatibleRoom(room4);
        anglaisTD_L1_1.addGroup(l1td1);
        courseParts.add(anglaisTD_L1_1);
        
        CoursePart anglaisTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.FIRST);
        anglaisTD_L1_2.setCourse(anglaisCourse);
        anglaisTD_L1_2.setTeacher(t6); 
        anglaisTD_L1_2.addCompatibleRoom(room3);
        anglaisTD_L1_2.addCompatibleRoom(room5);
        anglaisTD_L1_2.addGroup(l1td2);
        courseParts.add(anglaisTD_L1_2);
        
        anglaisTD_L1_1.addMutualParallelCoursePart(anglaisTD_L1_2);
        
        CoursePart anglaisTD_L2_1 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.FIRST);
        anglaisTD_L2_1.setCourse(anglaisCourse);
        anglaisTD_L2_1.setTeacher(t5);
        anglaisTD_L2_1.addCompatibleRoom(room3);
        anglaisTD_L2_1.addCompatibleRoom(room4);
        anglaisTD_L2_1.addGroup(l2td1);
        courseParts.add(anglaisTD_L2_1);
        
        CoursePart anglaisTD_L2_2 = new CoursePart(CourseType.TUTORIAL, 2, 1, CoursePartOrder.FIRST);
        anglaisTD_L2_2.setCourse(anglaisCourse);
        anglaisTD_L2_2.setTeacher(t2); 
        anglaisTD_L2_2.addCompatibleRoom(room4);
        anglaisTD_L2_2.addCompatibleRoom(room5);
        anglaisTD_L2_2.addGroup(l2td2);
        courseParts.add(anglaisTD_L2_2);
        
        anglaisTD_L2_1.addMutualParallelCoursePart(anglaisTD_L2_2);
        
        List<Integer> blockedSlots = new ArrayList<>();
        
        TimeTableSolver solver = new TimeTableSolver(courseParts, teachers, rooms, maxSlotsPerWeek, blockedSlots);
        solver.solve();

    }
}