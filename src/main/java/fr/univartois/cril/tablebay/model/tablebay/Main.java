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
        // Configuration de base
        int slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;
        int maxSlotsPerWeek = slotsPerDay * 5; // 5 jours par semaine
        
        // Disponibilité par défaut pour tous les jours de la semaine
        WeekAvailability defaultAvailability = WeekAvailability.newRegularWeek(slotsPerDay);
        
        // ===== SALLES =====
        List<Room> rooms = new ArrayList<>();
        
        // Amphithéâtres pour les CM
        Room amphi1 = new Room("Amphi A");
        Room amphi2 = new Room("Amphi B");
        
        // Salles de TD
        Room td1 = new Room("S101");
        Room td2 = new Room("S102");
        Room td3 = new Room("S103");
        Room td4 = new Room("S104");
        Room td5 = new Room("S105");
        
        // Salles de TP
        Room tp1 = new Room("Lab201");
        Room tp2 = new Room("Lab202");
        Room tp3 = new Room("Lab203");
        Room tp4 = new Room("Lab204");
        Room tp5 = new Room("Lab205");
        
        // Ajout des salles à la liste
        rooms.add(amphi1);
        rooms.add(amphi2);
        rooms.add(td1);
        rooms.add(td2);
        rooms.add(td3);
        rooms.add(td4);
        rooms.add(td5);
        rooms.add(tp1);
        rooms.add(tp2);
        rooms.add(tp3);
        rooms.add(tp4);
        rooms.add(tp5);
        
        // ===== ENSEIGNANTS =====
        List<Teacher> teachers = new ArrayList<>();
        
        // Création d'enseignants avec différentes disponibilités et charges
        Teacher martinProf = new Teacher("MARTIN", "Jean", "jean.martin@univ.fr", "password", 0, 5, defaultAvailability, 10);
        Teacher dupontProf = new Teacher("DUPONT", "Marie", "marie.dupont@univ.fr", "password", 0, 5, defaultAvailability, 100);
        Teacher durandProf = new Teacher("DURAND", "Thomas", "thomas.durand@univ.fr", "password", 0, 5, defaultAvailability, 100);
        Teacher lepicProf = new Teacher("LEPIC", "Sophie", "sophie.lepic@univ.fr", "password", 0, 5, defaultAvailability, 100);
        Teacher blancProf = new Teacher("BLANC", "Pierre", "pierre.blanc@univ.fr", "password", 0, 5, defaultAvailability, 100);
        
        // Ajout des enseignants à la liste
        teachers.add(martinProf);
        teachers.add(dupontProf);
        teachers.add(durandProf);
        teachers.add(lepicProf);
        teachers.add(blancProf);
        
        // ===== GROUPES D'ÉTUDIANTS =====
        // Licence 1
        StudentGroup L1 = new StudentGroup("L1-Informatique", GroupType.LECTURE);
        
        // Groupes de TD pour L1
        StudentGroup L1_TD1 = new StudentGroup("L1-TD1", GroupType.TUTORIAL);
        StudentGroup L1_TD2 = new StudentGroup("L1-TD2", GroupType.TUTORIAL);
        StudentGroup L1_TD3 = new StudentGroup("L1-TD3", GroupType.TUTORIAL);
        
        // Groupes de TP pour L1-TD1
        StudentGroup L1_TD1_TP1 = new StudentGroup("L1-TD1-TP1", GroupType.PRACTICAL);
        StudentGroup L1_TD1_TP2 = new StudentGroup("L1-TD1-TP2", GroupType.PRACTICAL);
        
        // Groupes de TP pour L1-TD2
        StudentGroup L1_TD2_TP1 = new StudentGroup("L1-TD2-TP1", GroupType.PRACTICAL);
        StudentGroup L1_TD2_TP2 = new StudentGroup("L1-TD2-TP2", GroupType.PRACTICAL);
        
        // Groupes de TP pour L1-TD3
        StudentGroup L1_TD3_TP1 = new StudentGroup("L1-TD3-TP1", GroupType.PRACTICAL);
        StudentGroup L1_TD3_TP2 = new StudentGroup("L1-TD3-TP2", GroupType.PRACTICAL);
        
        // Hiérarchie des groupes L1
        L1.addChildGroup(L1_TD1);
        L1.addChildGroup(L1_TD2);
        L1.addChildGroup(L1_TD3);
        
        L1_TD1.addChildGroup(L1_TD1_TP1);
        L1_TD1.addChildGroup(L1_TD1_TP2);
        
        L1_TD2.addChildGroup(L1_TD2_TP1);
        L1_TD2.addChildGroup(L1_TD2_TP2);
        
        L1_TD3.addChildGroup(L1_TD3_TP1);
        L1_TD3.addChildGroup(L1_TD3_TP2);
        
        // Licence 2
        StudentGroup L2 = new StudentGroup("L2-Informatique", GroupType.LECTURE);
        
        // Groupes de TD pour L2
        StudentGroup L2_TD1 = new StudentGroup("L2-TD1", GroupType.TUTORIAL);
        StudentGroup L2_TD2 = new StudentGroup("L2-TD2", GroupType.TUTORIAL);
        
        // Groupes de TP pour L2-TD1
        StudentGroup L2_TD1_TP1 = new StudentGroup("L2-TD1-TP1", GroupType.PRACTICAL);
        StudentGroup L2_TD1_TP2 = new StudentGroup("L2-TD1-TP2", GroupType.PRACTICAL);
        
        // Groupes de TP pour L2-TD2
        StudentGroup L2_TD2_TP1 = new StudentGroup("L2-TD2-TP1", GroupType.PRACTICAL);
        StudentGroup L2_TD2_TP2 = new StudentGroup("L2-TD2-TP2", GroupType.PRACTICAL);
        
        // Hiérarchie des groupes L2
        L2.addChildGroup(L2_TD1);
        L2.addChildGroup(L2_TD2);
        
        L2_TD1.addChildGroup(L2_TD1_TP1);
        L2_TD1.addChildGroup(L2_TD1_TP2);
        
        L2_TD2.addChildGroup(L2_TD2_TP1);
        L2_TD2.addChildGroup(L2_TD2_TP2);
        
        // Liste pour stocker toutes les parties de cours
        List<CoursePart> courseParts = new ArrayList<>();
        
        // ===== COURS DE PROGRAMMATION JAVA =====
        Course javaCourse = new Course("Programmation Java", 45, martinProf);
        
        // CM de Java pour L1
        CoursePart javaCM_L1 = new CoursePart(CourseType.LECTURE, 2, 5);
        javaCM_L1.setCourse(javaCourse);
        javaCM_L1.setTeacher(martinProf);
        javaCM_L1.setCompatibleRooms(rooms);
        javaCM_L1.addGroup(L1);
        courseParts.add(javaCM_L1);
        
        // TD de Java pour L1
        CoursePart javaTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        javaTD_L1_1.setCourse(javaCourse);
        javaTD_L1_1.setTeacher(martinProf);
        javaTD_L1_1.setCompatibleRooms(rooms);
        javaTD_L1_1.addCompatibleRoom(td2);
        javaTD_L1_1.addGroup(L1_TD1);
        courseParts.add(javaTD_L1_1);
        
        CoursePart javaTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        javaTD_L1_2.setCourse(javaCourse);
        javaTD_L1_2.setTeacher(dupontProf);
        javaTD_L1_2.addCompatibleRoom(td2);
        javaTD_L1_2.setCompatibleRooms(rooms);
        javaTD_L1_2.addGroup(L1_TD2);
        courseParts.add(javaTD_L1_2);
        
        CoursePart javaTD_L1_3 = new CoursePart(CourseType.TUTORIAL, 2, 8);
        javaTD_L1_3.setCourse(javaCourse);
        javaTD_L1_3.setTeacher(durandProf);
        javaTD_L1_3.setCompatibleRooms(rooms);
        javaTD_L1_3.addCompatibleRoom(td5);
        javaTD_L1_3.addGroup(L1_TD3);
        courseParts.add(javaTD_L1_3);
        
        // Les TD doivent être parallèles
        javaTD_L1_1.addMutualParallelCoursePart(javaTD_L1_2);
        javaTD_L1_1.addMutualParallelCoursePart(javaTD_L1_3);
        
        // TP de Java pour L1-TD1
        CoursePart javaTP_L1_TD1_1 = new CoursePart(CourseType.PRACTICAL, 2, 3);
        javaTP_L1_TD1_1.setCourse(javaCourse);
        javaTP_L1_TD1_1.setTeacher(martinProf);
        javaTP_L1_TD1_1.setCompatibleRooms(rooms);
        javaTP_L1_TD1_1.addCompatibleRoom(tp2);
        javaTP_L1_TD1_1.addGroup(L1_TD1_TP1);
        courseParts.add(javaTP_L1_TD1_1);
        
        CoursePart javaTP_L1_TD1_2 = new CoursePart(CourseType.PRACTICAL, 2, 3);
        javaTP_L1_TD1_2.setCourse(javaCourse);
        javaTP_L1_TD1_2.setTeacher(lepicProf);
        javaTP_L1_TD1_2.setCompatibleRooms(rooms);
        javaTP_L1_TD1_2.addCompatibleRoom(tp4);
        javaTP_L1_TD1_2.addGroup(L1_TD1_TP2);
        courseParts.add(javaTP_L1_TD1_2);
        
        // Les TP doivent être parallèles
        javaTP_L1_TD1_1.addMutualParallelCoursePart(javaTP_L1_TD1_2);
        
        // ===== COURS D'ALGORITHMES =====
        Course algoCourse = new Course("Algorithmes", 40, lepicProf);
        
        // CM d'Algorithmes pour L1
        CoursePart algoCM_L1 = new CoursePart(CourseType.LECTURE, 2, 5);
        algoCM_L1.setCourse(algoCourse);
        algoCM_L1.setTeacher(lepicProf);
        algoCM_L1.setCompatibleRooms(rooms);
        algoCM_L1.addGroup(L1);
        courseParts.add(algoCM_L1);
        
        // TD d'Algorithmes pour L1
        CoursePart algoTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        algoTD_L1_1.setCourse(algoCourse);
        algoTD_L1_1.setTeacher(lepicProf);
        algoTD_L1_1.setCompatibleRooms(rooms);
        algoTD_L1_1.addCompatibleRoom(td2);
        algoTD_L1_1.addGroup(L1_TD1);
        courseParts.add(algoTD_L1_1);
        
        CoursePart algoTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        algoTD_L1_2.setCourse(algoCourse);
        algoTD_L1_2.setTeacher(dupontProf);
        algoTD_L1_2.setCompatibleRooms(rooms);
        algoTD_L1_2.setCompatibleRooms(rooms);
        algoTD_L1_2.addGroup(L1_TD2);
        courseParts.add(algoTD_L1_2);
        
        CoursePart algoTD_L1_3 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        algoTD_L1_3.setCourse(algoCourse);
        algoTD_L1_3.setTeacher(martinProf);
        algoTD_L1_3.setCompatibleRooms(rooms);
        algoTD_L1_3.addCompatibleRoom(td5);
        algoTD_L1_3.addGroup(L1_TD3);
        courseParts.add(algoTD_L1_3);
        
        // Les TD doivent être parallèles
        algoTD_L1_1.addMutualParallelCoursePart(algoTD_L1_2);
        algoTD_L1_1.addMutualParallelCoursePart(algoTD_L1_3);
        algoTD_L1_2.addMutualParallelCoursePart(algoTD_L1_3);
        
        // ===== COURS DE BASE DE DONNÉES =====
        Course bddCourse = new Course("Bases de Données", 35, dupontProf);
        
        // CM de Base de Données pour L2
        CoursePart bddCM_L2 = new CoursePart(CourseType.LECTURE, 2, 4);
        bddCM_L2.setCourse(bddCourse);
        bddCM_L2.setTeacher(dupontProf);
        bddCM_L2.setCompatibleRooms(rooms);
        bddCM_L2.addGroup(L2);
        courseParts.add(bddCM_L2);
        
        // TD de Base de Données pour L2
        CoursePart bddTD_L2_1 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        bddTD_L2_1.setCourse(bddCourse);
        bddTD_L2_1.setTeacher(dupontProf);
        bddTD_L2_1.setCompatibleRooms(rooms);
        bddTD_L2_1.addCompatibleRoom(td2);
        bddTD_L2_1.addGroup(L2_TD1);
        courseParts.add(bddTD_L2_1);
        
        CoursePart bddTD_L2_2 = new CoursePart(CourseType.TUTORIAL, 2, 5 );
        bddTD_L2_2.setCourse(bddCourse);
        bddTD_L2_2.setTeacher(blancProf);
        bddTD_L2_2.setCompatibleRooms(rooms);
        bddTD_L2_2.setCompatibleRooms(rooms);
        bddTD_L2_2.addGroup(L2_TD2);
        courseParts.add(bddTD_L2_2);
        CoursePart bddTD_L2_4 = new CoursePart(CourseType.TUTORIAL, 2, 5 );
        bddTD_L2_2.setCourse(bddCourse);
        bddTD_L2_2.setTeacher(blancProf);
        bddTD_L2_2.setCompatibleRooms(rooms);
        bddTD_L2_2.setCompatibleRooms(rooms);
        bddTD_L2_2.addGroup(L2_TD2);
        courseParts.add(bddTD_L2_4);
        // Les TD doivent être parallèles
        bddTD_L2_1.addMutualParallelCoursePart(bddTD_L2_2);
        
        // TP de Base de Données pour L2
        CoursePart bddTP_L2_TD1_1 = new CoursePart(CourseType.PRACTICAL, 2, 1);
        bddTP_L2_TD1_1.setCourse(bddCourse);
        bddTP_L2_TD1_1.setTeacher(dupontProf);
        bddTP_L2_TD1_1.setCompatibleRooms(rooms);
        bddTP_L2_TD1_1.addGroup(L2_TD1_TP1);
        courseParts.add(bddTP_L2_TD1_1);
        CoursePart bddTP_L2_TD1_11 = new CoursePart(CourseType.PRACTICAL, 2, 3);
        bddTP_L2_TD1_1.setCourse(bddCourse);
        bddTP_L2_TD1_1.setTeacher(dupontProf);
        bddTP_L2_TD1_1.setCompatibleRooms(rooms);
        bddTP_L2_TD1_1.addGroup(L2_TD1_TP1);
        courseParts.add(bddTP_L2_TD1_11);
        CoursePart bddTP_L2_TD1_2 = new CoursePart(CourseType.PRACTICAL, 2, 1);
        bddTP_L2_TD1_2.setCourse(bddCourse);
        bddTP_L2_TD1_2.setTeacher(blancProf);
        bddTP_L2_TD1_2.setCompatibleRooms(rooms);
        bddTP_L2_TD1_2.addGroup(L2_TD1_TP2);
        courseParts.add(bddTP_L2_TD1_2);
        
        // Les TP doivent être parallèles
        bddTP_L2_TD1_1.addMutualParallelCoursePart(bddTP_L2_TD1_2);
        
        // ===== COURS DE MATHÉMATIQUES =====
        Course mathCourse = new Course("Mathématiques", 30, blancProf);
        
        // CM de Mathématiques pour L1
        CoursePart mathCM_L1 = new CoursePart(CourseType.LECTURE, 2, 1);
        mathCM_L1.setCourse(mathCourse);
        mathCM_L1.setTeacher(blancProf);
        mathCM_L1.setCompatibleRooms(rooms);
        mathCM_L1.addGroup(L1);
        courseParts.add(mathCM_L1);
        
        // TD de Mathématiques pour L1
        CoursePart mathTD_L1_1 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        mathTD_L1_1.setCourse(mathCourse);
        mathTD_L1_1.setTeacher(blancProf);
        mathTD_L1_1.setCompatibleRooms(rooms);
        mathTD_L1_1.addGroup(L1_TD1);
        courseParts.add(mathTD_L1_1);
        
        CoursePart mathTD_L1_2 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        mathTD_L1_2.setCourse(mathCourse);
        mathTD_L1_2.setTeacher(durandProf);
        mathTD_L1_2.setCompatibleRooms(rooms);
        mathTD_L1_2.addGroup(L1_TD2);
        courseParts.add(mathTD_L1_2);
        
        CoursePart mathTD_L1_3 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        mathTD_L1_3.setCourse(mathCourse);
        mathTD_L1_3.setTeacher(lepicProf);
        mathTD_L1_3.setCompatibleRooms(rooms);
        mathTD_L1_3.addGroup(L1_TD3);
        courseParts.add(mathTD_L1_3);
        
        // Les TD doivent être parallèles
        mathTD_L1_1.addMutualParallelCoursePart(mathTD_L1_2);
        mathTD_L1_1.addMutualParallelCoursePart(mathTD_L1_3);
        mathTD_L1_2.addMutualParallelCoursePart(mathTD_L1_3);
        
        // ===== COURS DE PROGRAMMATION WEB =====
        Course webCourse = new Course("Programmation Web", 38, durandProf);
        
        // CM de Programmation Web pour L2
        CoursePart webCM_L2 = new CoursePart(CourseType.LECTURE, 2, 1);
        webCM_L2.setCourse(webCourse);
        webCM_L2.setTeacher(durandProf);
        webCM_L2.setCompatibleRooms(rooms);
        webCM_L2.addGroup(L2);
        courseParts.add(webCM_L2);
        
        // TD de Programmation Web pour L2
        CoursePart webTD_L2_1 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        webTD_L2_1.setCourse(webCourse);
        webTD_L2_1.setTeacher(durandProf);
        webTD_L2_1.setCompatibleRooms(rooms);
        webTD_L2_1.addGroup(L2_TD1);
        courseParts.add(webTD_L2_1);
        
        CoursePart webTD_L2_2 = new CoursePart(CourseType.TUTORIAL, 2, 1);
        webTD_L2_2.setCourse(webCourse);
        webTD_L2_2.setTeacher(martinProf);
        webTD_L2_2.setCompatibleRooms(rooms);
        webTD_L2_2.addGroup(L2_TD2);
        courseParts.add(webTD_L2_2);
        
        // Les TD doivent être parallèles
        webTD_L2_1.addMutualParallelCoursePart(webTD_L2_2);
        
        // TP de Programmation Web pour L2
        CoursePart webTP_L2_TD1_1 = new CoursePart(CourseType.PRACTICAL, 2, 1);
        webTP_L2_TD1_1.setCourse(webCourse);
        webTP_L2_TD1_1.setTeacher(durandProf);
        webTP_L2_TD1_1.setCompatibleRooms(rooms);
        webTP_L2_TD1_1.addGroup(L2_TD1_TP1);
        courseParts.add(webTP_L2_TD1_1);
        
        CoursePart webTP_L2_TD1_2 = new CoursePart(CourseType.PRACTICAL, 2, 1);
        webTP_L2_TD1_2.setCourse(webCourse);
        webTP_L2_TD1_2.setTeacher(martinProf);
        webTP_L2_TD1_2.setCompatibleRooms(rooms);
        webTP_L2_TD1_2.addGroup(L2_TD1_TP2);
        courseParts.add(webTP_L2_TD1_2);
        
        // Les TP doivent être parallèles
        webTP_L2_TD1_1.addMutualParallelCoursePart(webTP_L2_TD1_2);
        List<Integer> blockedSlots = new ArrayList<>();
        long startTime = System.nanoTime();
        TimeTableSolver solver = new TimeTableSolver(courseParts, teachers, rooms, maxSlotsPerWeek, blockedSlots);
        solver.solve();
        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        int totalSlots = 0;
        for (CoursePart coursePart : courseParts) {
            totalSlots += coursePart.getNbSlots();
        }
        System.out.println("Temps de résolution : " + durationInMillis + " ms");
        System.out.println("Nb CoursePart : " + courseParts.size()); 
        System.out.println("Nb total de slots : " + totalSlots);
    }
}