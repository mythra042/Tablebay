package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.room.Room;

import java.time.DayOfWeek;
import java.util.*;

public class TimeTableSolver {

    private final List<CoursePart> courses;
    private final List<Teacher> teachers;
    private final List<Room> rooms;
    private final int maxSlotsPerWeek;
    public final static int MAX_SLOT_PER_DAY = 21;
    
    private Model model;
    private List<ScheduledCoursePart> allScheduledParts;
    private Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap;

    public TimeTableSolver(List<CoursePart> courses, List<Teacher> teachers, List<Room> rooms, int maxSlotsPerWeek) {
        this.courses = courses;
        this.teachers = teachers;
        this.rooms = rooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
    }

// -------------------temp method for a better vizualisation---------------------------------
        private String getDayName(DayOfWeek day) {
            switch (day) {
                case MONDAY: return "Monday";
                case TUESDAY: return "Tuesday";
                case WEDNESDAY: return "Wednesday";
                case THURSDAY: return "Thursday";
                case FRIDAY: return "Friday";
                case SATURDAY: return "Saturday";
                case SUNDAY: return "Sunday";
                default: return "Jour inconnu";
            }
        }
        private String getTimeString(int timeSlot) {
            int hour = 8 + (timeSlot / 2);
            int minute = (timeSlot % 2) * 30;
            return String.format("%02d:%02d", hour, minute);
        }

// -------------------------------------------------------------------------
    public void solve() {
        initializeModel();
        createScheduledCourseParts();
        courseNoOverlap();
        teacherAvailability();
        teacherNoOverlap();
        roomsNoOverlap();
        
        solveAndDisplayResults();
    }
    
    private void initializeModel() {
        model = new Model("test Timetable");
        allScheduledParts = new ArrayList<>();
        coursePartsMap = new HashMap<>();
    }
    
    private void createScheduledCourseParts() {
        for (CoursePart cp : courses) {
            int nbSessions = cp.getNbSlots();
            List<ScheduledCoursePart> sessions = new ArrayList<>();
            
            for (int i = 0; i < nbSessions; i++) {
                String sessionId = cp.toString() + "_session" + (i + 1);
                
                IntVar startTime = model.intVar("start_" + sessionId, 0, maxSlotsPerWeek - 1);
                IntVar roomIndex = createRoomIndexVariable(cp, sessionId);
                
                ScheduledCoursePart scheduledPart = new ScheduledCoursePart(cp, startTime, roomIndex);
                sessions.add(scheduledPart);
                allScheduledParts.add(scheduledPart);
            }
            
            coursePartsMap.put(cp, sessions);
        }
    }
    
    private IntVar createRoomIndexVariable(CoursePart cp, String sessionId) {
        List<Room> compatibleRooms = cp.getCompatibleRooms();
        if (compatibleRooms != null && !compatibleRooms.isEmpty()) {
            int[] roomIndices = new int[compatibleRooms.size()];
            for (int j = 0; j < compatibleRooms.size(); j++) {
                int idx = rooms.indexOf(compatibleRooms.get(j));
                if (idx >= 0) {
                    roomIndices[j] = idx;
                }
            }
            return model.intVar("room_" + sessionId, roomIndices);
        } else {
            return model.intVar("room_" + sessionId, 0, rooms.size() - 1);
        }
    }
    
    private void courseNoOverlap() {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
            
            for (int i = 0; i < sessions.size(); i++) {
                for (int j = i + 1; j < sessions.size(); j++) {
                    ScheduledCoursePart session1 = sessions.get(i);
                    ScheduledCoursePart session2 = sessions.get(j);
                    int duration = cp.getSlotDuration();
                    
                    model.or(
                        model.arithm(session1.startTime, ">=", session2.startTime, "+", duration),
                        model.arithm(session2.startTime, ">=", session1.startTime, "+", duration)
                    ).post();
                }
            }
        }
    }
    
    private void teacherNoOverlap() {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> teacherSessions = getSessionsForTeacher(teacher);
            
            for (int i = 0; i < teacherSessions.size(); i++) {
                for (int j = i + 1; j < teacherSessions.size(); j++) {
                    ScheduledCoursePart session1 = teacherSessions.get(i);
                    ScheduledCoursePart session2 = teacherSessions.get(j);
                    
                    int dur1 = session1.coursePart.getSlotDuration();
                    int dur2 = session2.coursePart.getSlotDuration();
                    
                    model.or(
                        model.arithm(session1.startTime, ">=", session2.startTime, "+", dur2),
                        model.arithm(session2.startTime, ">=", session1.startTime, "+", dur1)
                    ).post();
                }
            }
        }
    }
    
    private List<ScheduledCoursePart> getSessionsForTeacher(Teacher teacher) {
        List<ScheduledCoursePart> teacherSessions = new ArrayList<>();
        
        for (CoursePart cp : courses) {
            if (cp.getTeachers().contains(teacher)) {
                teacherSessions.addAll(coursePartsMap.get(cp));
            }
        }
        
        return teacherSessions;
    }
    
    private void teacherAvailability() {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> teacherSessions = getSessionsForTeacher(teacher);
            
            for (ScheduledCoursePart scheduledPart : teacherSessions) {
                CoursePart cp = scheduledPart.coursePart;
                
                for (int startSlot = 0; startSlot <= maxSlotsPerWeek - cp.getSlotDuration(); startSlot++) {
                    if (!isTeacherAvailableForSlot(teacher, cp, startSlot)) {
                        model.arithm(scheduledPart.startTime, "!=", startSlot).post();
                    }
                }
            }
        }
    }
    
    private boolean isTeacherAvailableForSlot(Teacher teacher, CoursePart cp, int startSlot) {
        for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
            int slot = startSlot + offset;
            if (!teacher.isAvailableForCourse(cp, slot)) {
                return false;
            }
        }
        return true;
    }
    
    private void roomsNoOverlap() {
        for (int i = 0; i < allScheduledParts.size(); i++) {
            for (int j = i + 1; j < allScheduledParts.size(); j++) {
                ScheduledCoursePart part1 = allScheduledParts.get(i);
                ScheduledCoursePart part2 = allScheduledParts.get(j);
                
                int dur1 = part1.coursePart.getSlotDuration();
                int dur2 = part2.coursePart.getSlotDuration();
                
                model.ifThen(
                    model.arithm(part1.roomIndex, "=", part2.roomIndex),
                    model.or(
                        model.arithm(part1.startTime, ">=", part2.startTime, "+", dur2),
                        model.arithm(part2.startTime, ">=", part1.startTime, "+", dur1)
                    )
                );
            }
        }
    }
    
    private void solveAndDisplayResults() {
        Solver solver = model.getSolver();
        if (solver.solve()) {
            System.out.println("Sat!");
            displayTeachersTimetables();
            displayRoomsTimetables();
        } else {
            System.out.println("UNSAT!");
        }
    }
    
    private void displayTeachersTimetables() {
        for (Teacher teacher : teachers) {
            System.out.println("\n" + teacher.getName() + "'s timetable:");
            
            for (CoursePart course : courses) {
                if (course.getTeachers().contains(teacher)) {
                    List<ScheduledCoursePart> sessions = coursePartsMap.get(course);
                    displaySessionsForTeacher(course, sessions);
                }
            }
        }
    }
    
    private void displaySessionsForTeacher(CoursePart course, List<ScheduledCoursePart> sessions) {
        for (int i = 0; i < sessions.size(); i++) {
            ScheduledCoursePart session = sessions.get(i);
            int startTime = session.startTime.getValue();
            int roomIdx = session.roomIndex.getValue();
            Room assignedRoom = rooms.get(roomIdx);
            
            int slotsPerDay = MAX_SLOT_PER_DAY;
            int dayIndex = startTime / slotsPerDay;
            int timeSlot = startTime % slotsPerDay;             
            DayOfWeek day = DayOfWeek.of(dayIndex + 1);
            String dayName = getDayName(day);
            String timeString = getTimeString(timeSlot);
            
            System.out.println(course.toString() + " - Session " + (i + 1) + 
                            " : " + dayName + "  " + timeString + 
                            " (slot " + startTime + ") - Room: " + assignedRoom.getName());
        }
    }
    
    private void displayRoomsTimetables() {
        System.out.println("\n--- Timetable by room ---");
        for (Room room : rooms) {
            System.out.println("\nRoom: " + room.getName());
            
            List<ScheduledCoursePart> roomSessions = getRoomSessions(room);
            roomSessions.sort(Comparator.comparing(part -> part.startTime.getValue()));
            
            displaySessionsForRoom(roomSessions);
        }
    }
    
    private List<ScheduledCoursePart> getRoomSessions(Room room) {
        List<ScheduledCoursePart> roomSessions = new ArrayList<>();
        for (ScheduledCoursePart part : allScheduledParts) {
            if (part.roomIndex.getValue() == rooms.indexOf(room)) {
                roomSessions.add(part);
            }
        }
        return roomSessions;
    }
    
    private void displaySessionsForRoom(List<ScheduledCoursePart> roomSessions) {
        for (ScheduledCoursePart part : roomSessions) {
            CoursePart cp = part.coursePart;
            
            int startTime = part.startTime.getValue();
            int slotsPerDay = MAX_SLOT_PER_DAY;
            int dayIndex = startTime / slotsPerDay;
            int timeSlot = startTime % slotsPerDay;             
            DayOfWeek day = DayOfWeek.of(dayIndex + 1);
            String dayName = getDayName(day);
            String timeString = getTimeString(timeSlot);
            
            StringBuilder teacherNames = new StringBuilder();
            for (int i = 0; i < cp.getTeachers().size(); i++) {
                if (i > 0) teacherNames.append(", ");
                teacherNames.append(cp.getTeachers().get(i).getName());
            }
            
            List<ScheduledCoursePart> courseSessions = coursePartsMap.get(cp);
            int sessionIndex = courseSessions.indexOf(part) + 1;
            
            System.out.println(cp.toString() + " - Session " + sessionIndex + 
                            " : " + dayName + " " + timeString + 
                            " (slot " + startTime + ") - Teacher: " + teacherNames);
        }
    }
}