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

    /**
     * Constructs a TimeTableSolver with the specified courses, teachers, rooms, and maximum slots per week
     * @param courses List of course parts to be scheduled
     * @param teachers List of available teachers
     * @param rooms List of available rooms
     * @param maxSlotsPerWeek Maximum number of time slots available per week
     */
    public TimeTableSolver(List<CoursePart> courses, List<Teacher> teachers, List<Room> rooms, int maxSlotsPerWeek) {
        this.courses = courses;
        this.teachers = teachers;
        this.rooms = rooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
    }

    /**
     * Converts a DayOfWeek enum to its corresponding string name
     * @param day The day of week to convert
     * @return The name of the day as a string
     */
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
    private String getEndTimeString(int startSlot, int duration) {
        int endSlot = startSlot + duration;
        int hour = 8 + (endSlot / 2);
        int minute = (endSlot % 2) * 30;
        return String.format("%02d:%02d", hour, minute);
    }
    /**
     * Initiates the solving process:
     * 1. Initializes the model
     * 2. Creates ScheduledCoursePArt
     * 3. Adds constraints to prevent course overlaps
     * 4. Adds constraints to prevent teacher overlaps
     * 5. Adds constraints to prevent room overlaps
     * 6. Solves the model and displays results
     */
    public void solve() {
        initializeModel();
        createScheduledCourseParts();
        courseNoOverlap();
        //teacherAvailability();
        teacherNoOverlap();
        roomsNoOverlap();
        solveAndDisplayResults();
    }

    /**
     * Initializes the constraint solver model and data structures.
     */
    private void initializeModel() {
        model = new Model("test Timetable");
        allScheduledParts = new ArrayList<>();
        coursePartsMap = new HashMap<>();
    }

    /**
     * Creates scheduled course parts considering teacher and course availability
     * For each course part, it generates the necessary scheduled sessions with
     * appropriate domain constraints on start times and room assignments
     */
    private void createScheduledCourseParts() {
        for (CoursePart cp : courses) {
            int nbSessions = cp.getNbSlots();
            List<ScheduledCoursePart> sessions = new ArrayList<>();
    
            for (int i = 0; i < nbSessions; i++) {
                String sessionId = cp.toString() + "_session" + (i + 1);
    
                List<Integer> validStartSlots = new ArrayList<>();
                for (int slot = 0; slot <= maxSlotsPerWeek - cp.getSlotDuration(); slot++) {
                    boolean available = true;
                    
                    // loop over all slot belonging to the Course
                    for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
                        int currentSlot = slot + offset;
                        
                        // Teacher availability 
                        Teacher teacher = cp.getTeacher();
                        if (teacher != null && !teacher.isAvailableForCourse(currentSlot)) {
                            available = false;
                            break;
                        }
                        
                        // CoursePart Availability
                        if (!cp.isAvailableForSlot(currentSlot, MAX_SLOT_PER_DAY)) {
                            available = false;
                            break;
                        }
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

    /**
     * Creates a room index variable for a course part with appropriate domain constraints
     * If the course part has specific compatible rooms, only those room indices are used
     * @param cp The course part for which to create a room index variable
     * @param sessionId The session identifier for naming the variable
     * @return An integer variable representing possible room indices
     */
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

    /**
     * Adds constraints to prevent overlapping sessions for the same course part
     * Uses cumulative constraints to ensure that sessions of the same course don't overlap
     */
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


    /**
     * Adds constraints to prevent a teacher from being scheduled for overlapping sessions
     * For each teacher, creates cumulative constraints to ensure they only teach one course at a time
     */
    private void teacherNoOverlap() {
        for (Teacher teacher : teachers) {
            List<ScheduledCoursePart> sessions = getSessionsForTeacher(teacher);
            if (sessions.isEmpty()) continue;
            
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


    /**
     * Gets all scheduled course parts assigned to a specific teacher
     * @param teacher The teacher to find sessions for
     * @return A list of scheduled course parts assigned to the teacher
     */
    private List<ScheduledCoursePart> getSessionsForTeacher(Teacher teacher) {
        List<ScheduledCoursePart> result = new ArrayList<>();
        for (CoursePart cp : courses) {
            if (cp.getTeacher() != null && cp.getTeacher().equals(teacher)) {
                result.addAll(coursePartsMap.get(cp));
            }
        }
        return result;
    }

    /** NOT USED since we're checking availability direclty in variables's domain
     * Adds constraints based on teacher availability
     * For each teacher and their assigned courses, restricts start times to periods
     * when the teacher is available.
     */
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

    /**
     * Checks if a teacher is available for all slots needed by a course part starting at a given slot
     * @param t The teacher to check availability for
     * @param cp The course part to schedule
     * @param startSlot The potential starting slot
     * @return true if the teacher is available for all required slots, false otherwise
     */
    private boolean isTeacherAvailableForSlot(Teacher t, CoursePart cp, int startSlot) {
        for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
            if (!t.isAvailableForCourse(startSlot + offset)) return false;
        }
        return true;
    }

    /**
     * Adds constraints to prevent room conflicts
     * Ensures that no two sessions use the same room at overlapping times
     */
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

    /**
     * Solves the constraint model and displays the resulting timetables
     * If a solution is found, displays timetables for teachers and rooms
     * Else it just display UNSAT
     */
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

    /**
     * Displays timetables for all teachers
     * For each teacher, shows all assigned course sessions with their time and room
     */
    private void displayTeachersTimetables() {
        for (Teacher teacher : teachers) {
            System.out.println("\n" + teacher.getName() + "'s timetable:");
            for (CoursePart course : courses) {
                if (course.getTeacher() != null && course.getTeacher().equals(teacher)) {
                    displaySessionsForTeacher(course, coursePartsMap.get(course));
                }
            }
        }
    }

    /**
     * Displays session details for a specific teacher and course
     *
     * @param course The course part to display sessions for
     * @param sessions The scheduled sessions of the course part
     */
    private void displaySessionsForTeacher(CoursePart course, List<ScheduledCoursePart> sessions) {
        for (int i = 0; i < sessions.size(); i++) {
            ScheduledCoursePart session = sessions.get(i);
            int slot = session.getStartTime().getValue();
            Room room = rooms.get(session.getRoomIndex().getValue());
            int duration;
            duration = course.getSlotDuration();
            String startTime = getTimeString(slot % MAX_SLOT_PER_DAY);
            String endTime = getEndTimeString(slot % MAX_SLOT_PER_DAY, duration);
            String day = getDayName(DayOfWeek.of(slot / MAX_SLOT_PER_DAY + 1));
            
            System.out.println(course + " - Session " + (i + 1) + " : " + day + " " + startTime + " - " + endTime + 
                            " - Room: " + room.getName() + 
                            " (Durée: " + duration + " créneaux, " + (duration * 30) + " minutes)");
        }
    }
    /**
     * Displays timetables for all rooms
     * For each room, shows all scheduled sessions with their time and teacher.
     */
    private void displayRoomsTimetables() {
        for (Room room : rooms) {
            System.out.println("\nRoom: " + room.getName());
            List<ScheduledCoursePart> sessions = getRoomSessions(room);
            sessions.sort(Comparator.comparing(s -> s.getStartTime().getValue()));
            displaySessionsForRoom(sessions);
        }
    }

    /**
     * Gets all scheduled sessions assigned to a specific room
     *
     * @param room The room to find sessions for
     * @return A list of ScheduledCoursePart assigned to the room
     */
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

    /**
     * Displays session details for a specific room
     *
     * @param sessions The scheduled sessions assigned to the room
     */
    private void displaySessionsForRoom(List<ScheduledCoursePart> sessions) {
        for (ScheduledCoursePart part : sessions) {
            CoursePart cp = part.getCoursePart();
            int slot = part.getStartTime().getValue();
            int duration;
            duration = cp.getSlotDuration();
            String startTime = getTimeString(slot % MAX_SLOT_PER_DAY);
            String endTime = getEndTimeString(slot % MAX_SLOT_PER_DAY, duration);
            String day = getDayName(DayOfWeek.of(slot / MAX_SLOT_PER_DAY + 1));
            String teacherName = cp.getTeacher() != null ? cp.getTeacher().getName() : "No teacher assigned";
            int sessionIndex = coursePartsMap.get(cp).indexOf(part) + 1;
    
            System.out.println(cp + " - Session " + sessionIndex + " : " + day + " " + startTime + " - " + endTime + 
                            " - Teacher: " + teacherName +
                            " (Durée: " + duration + " créneaux, " + (duration * 30) + " minutes)");
        }
    }

    /**
     * Returns all scheduled course parts generated by the solver
     *
     * @return A list of all scheduled course parts
     */
    public List<ScheduledCoursePart> getAllScheduledParts() {
        return allScheduledParts;
    }
}