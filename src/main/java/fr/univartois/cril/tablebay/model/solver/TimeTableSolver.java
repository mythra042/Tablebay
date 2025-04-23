package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;
import org.chocosolver.solver.variables.Task;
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
    public static final int MAX_SLOT_PER_DAY = 21;

    private Model model;
    private List<ScheduledCoursePart> allScheduledParts;
    private Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap;

    public TimeTableSolver(List<CoursePart> courses, List<Teacher> teachers, List<Room> rooms, int maxSlotsPerWeek) {
        this.courses = courses;
        this.teachers = teachers;
        this.rooms = rooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
    }

    private String getDayName(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "Monday";
            case TUESDAY -> "Tuesday";
            case WEDNESDAY -> "Wednesday";
            case THURSDAY -> "Thursday";
            case FRIDAY -> "Friday";
            case SATURDAY -> "Saturday";
            case SUNDAY -> "Sunday";
            default -> "Jour inconnu";
        };
    }

    private String getTimeString(int timeSlot) {
        int hour = 8 + (timeSlot / 2);
        int minute = (timeSlot % 2) * 30;
        return String.format("%02d:%02d", hour, minute);
    }

    public void solve() {
        initializeModel();
        createScheduledCourseParts();
        courseNoOverlap();
        //teacherAvailability();
        teacherNoOverlap();
        roomsNoOverlap();
        solveAndDisplayResults();
    }

    private void initializeModel() {
        model = new Model("test Timetable");
        allScheduledParts = new ArrayList<>();
        coursePartsMap = new HashMap<>();
    }

    // Old method when Teacher's availability where done in constraint
    // private void createScheduledCourseParts() {
    //     for (CoursePart cp : courses) {
    //         int nbSessions = cp.getNbSlots();
    //         List<ScheduledCoursePart> sessions = new ArrayList<>();

    //         for (int i = 0; i < nbSessions; i++) {
    //             String sessionId = cp.toString() + "_session" + (i + 1);
    //             IntVar startTime = model.intVar("start_" + sessionId, 0, maxSlotsPerWeek - 1);
    //             IntVar roomIndex = createRoomIndexVariable(cp, sessionId);

    //             ScheduledCoursePart scheduledPart = new ScheduledCoursePart(cp, startTime, roomIndex);
    //             sessions.add(scheduledPart);
    //             allScheduledParts.add(scheduledPart);
    //         }

    //         coursePartsMap.put(cp, sessions);
    //     }
    // }

    private void createScheduledCourseParts() {
        for (CoursePart cp : courses) {
            int nbSessions = cp.getNbSlots();
            List<ScheduledCoursePart> sessions = new ArrayList<>();
    
            for (int i = 0; i < nbSessions; i++) {
                String sessionId = cp.toString() + "_session" + (i + 1);
    
                List<Integer> validStartSlots = new ArrayList<>();
                for (int slot = 0; slot <= maxSlotsPerWeek - cp.getSlotDuration(); slot++) {
                    boolean available = true;
                    for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
                        int currentSlot = slot + offset;
                        for (Teacher teacher : cp.getTeachers()) {
                            if (!teacher.isAvailableForCourse(currentSlot)) {
                                available = false;
                                break;
                            }
                        }
                        if (!available) break;
                    }
                    if (available) validStartSlots.add(slot);
                }
    
                if (!validStartSlots.isEmpty()) {
                    int[] domain = validStartSlots.stream().mapToInt(Integer::intValue).toArray();
                    IntVar startTime = model.intVar("start_" + sessionId, domain);
                    IntVar roomIndex = createRoomIndexVariable(cp, sessionId);
        
                    ScheduledCoursePart scheduledPart = new ScheduledCoursePart(cp, startTime, roomIndex);
                    sessions.add(scheduledPart);
                    allScheduledParts.add(scheduledPart);
                }
            }
    
            coursePartsMap.put(cp, sessions);
        }
    }
    
    private IntVar createRoomIndexVariable(CoursePart cp, String sessionId) {
        List<Room> compatibleRooms = cp.getCompatibleRooms();
        if (compatibleRooms != null && !compatibleRooms.isEmpty()) {
            int[] roomIndices = compatibleRooms.stream()
                    .mapToInt(rooms::indexOf)
                    .filter(idx -> idx >= 0)
                    .toArray();
            return model.intVar("room_" + sessionId, roomIndices);
        } else {
            return model.intVar("room_" + sessionId, 0, rooms.size() - 1);
        }
    }

    private void courseNoOverlap() {
        for (CoursePart cp : courses) {
            List<ScheduledCoursePart> sessions = coursePartsMap.get(cp);
            Task[] tasks = new Task[sessions.size()];
            IntVar[] heights = new IntVar[sessions.size()];

            for (int i = 0; i < sessions.size(); i++) {
                IntVar start = sessions.get(i).getStartTime();
                int duration = cp.getSlotDuration();
                tasks[i] = model.taskVar(start, duration);
                heights[i] = model.intVar(1);
            }
            
            IntVar capacity = model.intVar(1);
            model.cumulative(tasks, heights, capacity, true).post();
        }
    }

    private void teacherNoOverlap() {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher);
            Task[] tasks = new Task[sessions.size()];
            IntVar[] heights = new IntVar[sessions.size()];
            for (int i = 0; i < sessions.size(); i++) {
                ScheduledCoursePart session = sessions.get(i);
                int duration = session.getCoursePart().getSlotDuration();
                tasks[i] = model.taskVar(session.getStartTime(), duration);
                
                heights[i] = model.intVar(1);
            }
            IntVar capacity = model.intVar(1);
            model.cumulative(tasks, heights, capacity, true).post();
        }
    }

    private List<ScheduledCoursePart> getSessionsForTeacher(Teacher teacher) {
        List<ScheduledCoursePart> result = new ArrayList<>();
        for (CoursePart cp : courses) {
            if (cp.getTeachers().contains(teacher)) {
                result.addAll(coursePartsMap.get(cp));
            }
        }
        return result;
    }

    private void teacherAvailability() {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher);
            for (ScheduledCoursePart part : sessions) {
                CoursePart cp = part.getCoursePart();
                for (int slot = 0; slot <= maxSlotsPerWeek - cp.getSlotDuration(); slot++) {
                    if (!isTeacherAvailableForSlot(teacher, cp, slot)) {
                        model.arithm(part.getStartTime(), "!=", slot).post();
                    }
                }
            }
        }
    }

    private boolean isTeacherAvailableForSlot(Teacher t, CoursePart cp, int startSlot) {
        for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
            if (!t.isAvailableForCourse( startSlot + offset)) return false;
        }
        return true;
    }

    private void roomsNoOverlap() {
        for (int i = 0; i < allScheduledParts.size(); i++) {
            for (int j = i + 1; j < allScheduledParts.size(); j++) {
                ScheduledCoursePart s1 = allScheduledParts.get(i);
                ScheduledCoursePart s2 = allScheduledParts.get(j);
                int dur1 = s1.getCoursePart().getSlotDuration();
                int dur2 = s2.getCoursePart().getSlotDuration();
                model.ifThen(
                    model.arithm(s1.getRoomIndex(), "=", s2.getRoomIndex()),
                    model.or(
                        model.arithm(s1.getStartTime(), ">=", s2.getStartTime(), "+", dur2),
                        model.arithm(s2.getStartTime(), ">=", s1.getStartTime(), "+", dur1)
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
                    displaySessionsForTeacher(course, coursePartsMap.get(course));
                }
            }
        }
    }

    private void displaySessionsForTeacher(CoursePart course, List<ScheduledCoursePart> sessions) {
        for (int i = 0; i < sessions.size(); i++) {
            ScheduledCoursePart session = sessions.get(i);
            int slot = session.getStartTime().getValue();
            Room room = rooms.get(session.getRoomIndex().getValue());
            String time = getTimeString(slot % MAX_SLOT_PER_DAY);
            String day = getDayName(DayOfWeek.of(slot / MAX_SLOT_PER_DAY + 1));
            System.out.println(course + " - Session " + (i + 1) + " : " + day + " " + time + " - Room: " + room.getName());
        }
    }

    private void displayRoomsTimetables() {
        for (Room room : rooms) {
            System.out.println("\nRoom: " + room.getName());
            List<ScheduledCoursePart> sessions = getRoomSessions(room);
            sessions.sort(Comparator.comparing(s -> s.getStartTime().getValue()));
            displaySessionsForRoom(sessions);
        }
    }

    private List<ScheduledCoursePart> getRoomSessions(Room room) {
        List<ScheduledCoursePart> sessions = new ArrayList<>();
        int roomIndex = rooms.indexOf(room);
        for (ScheduledCoursePart s : allScheduledParts) {
            if (s.getRoomIndex().getValue() == roomIndex) {
                sessions.add(s);
            }
        }
        return sessions;
    }

    private void displaySessionsForRoom(List<ScheduledCoursePart> sessions) {
        for (ScheduledCoursePart part : sessions) {
            CoursePart cp = part.getCoursePart();
            int slot = part.getStartTime().getValue();
            String time = getTimeString(slot % MAX_SLOT_PER_DAY);
            String day = getDayName(DayOfWeek.of(slot / MAX_SLOT_PER_DAY + 1));
            String teachers2 = String.join(", ", cp.getTeachers().stream().map(Teacher::getName).toList());
            int sessionIndex = coursePartsMap.get(cp).indexOf(part) + 1;

            System.out.println(cp + " - Session " + sessionIndex + " : " + day + " " + time + " - Teachers: " + teachers2);
        }
    }

    public List<ScheduledCoursePart> getAllScheduledParts() {
        return allScheduledParts;
    }
}
