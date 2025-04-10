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
    public final static int MAX_SLOT_PER_DAY =21;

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
        Model model = new Model("test Timetable");

        Map<CoursePart, ScheduledCoursePart> scheduledMap = new HashMap<>();
        for (CoursePart cp : courses) {
            IntVar startTime = model.intVar("start_" + cp.toString(), 0, maxSlotsPerWeek - 1);
            IntVar roomIndex;
            List<Room> compatibleRooms = cp.getCompatibleRooms();
            if (compatibleRooms != null && !compatibleRooms.isEmpty()) {
                int[] roomIndices = new int[compatibleRooms.size()];
                for (int i = 0; i < compatibleRooms.size(); i++) {
                    int idx = rooms.indexOf(compatibleRooms.get(i));
                    if (idx >= 0) {
                        roomIndices[i] = idx;
                    }
                }
                roomIndex = model.intVar("room_" + cp.toString(), roomIndices);
            } else {
                roomIndex = model.intVar("room_" + cp.toString(), 0, rooms.size() - 1);
            }
            
            scheduledMap.put(cp, new ScheduledCoursePart(cp, startTime, roomIndex));
        }

        for (Teacher teacher : teachers) {
            List<CoursePart> taughtCourses = new ArrayList<>();

            for (CoursePart cp : courses) {
                if (cp.getTeachers().contains(teacher)) {
                    taughtCourses.add(cp);
                }
            }

            // Constraint: A Teacher cannot have 2 courses at the same time
            for (int i = 0; i < taughtCourses.size(); i++) {
                for (int j = i + 1; j < taughtCourses.size(); j++) {
                    ScheduledCoursePart cp1 = scheduledMap.get(taughtCourses.get(i));
                    ScheduledCoursePart cp2 = scheduledMap.get(taughtCourses.get(j));

                    int dur1 = taughtCourses.get(i).getSlotDuration();
                    int dur2 = taughtCourses.get(j).getSlotDuration();

                    model.or(
                            model.arithm(cp1.getStartTime(), ">=", cp2.getStartTime(), "+", dur2),
                            model.arithm(cp2.getStartTime(), ">=", cp1.getStartTime(), "+", dur1)
                    ).post();
                }
            }

            // Constraint: A Teacher must be available
            for (CoursePart cp : taughtCourses) {
                ScheduledCoursePart scheduledCp = scheduledMap.get(cp);
                for (int startSlot = 0; startSlot <= maxSlotsPerWeek - cp.getSlotDuration(); startSlot++) {
                    boolean unavailableSlotFound = false;
                    for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
                        int slot = startSlot + offset;
                        if (!teacher.isAvailableForCourse(cp, slot)) {
                            unavailableSlotFound = true;
                            break;
                        }
                    }
                    if (unavailableSlotFound) {
                        model.arithm(scheduledCp.getStartTime(), "!=", startSlot).post();
                    }
                }
            }
        }
        // Constraint: A room cannot be used by 2 courses at the same time
        for (int i = 0; i < courses.size(); i++) {
            for (int j = i + 1; j < courses.size(); j++) {
                CoursePart cp1 = courses.get(i);
                CoursePart cp2 = courses.get(j);
                ScheduledCoursePart scp1 = scheduledMap.get(cp1);
                ScheduledCoursePart scp2 = scheduledMap.get(cp2);
                
                model.ifThen(
                    model.arithm(scp1.getRoomIndex(), "=", scp2.getRoomIndex()),
                    model.or(
                        model.arithm(scp1.getStartTime(), ">=", scp2.getStartTime(), "+", cp2.getSlotDuration()),
                        model.arithm(scp2.getStartTime(), ">=", scp1.getStartTime(), "+", cp1.getSlotDuration())
                    )
                );
            }
        }

        Solver solver = model.getSolver();
         if (solver.solve()) {
            System.out.println("Sat!");

            // Teacher
            for (Teacher teacher : teachers) {
                System.out.println("\n" + teacher.getName() + "'s timetable:");
                for (CoursePart course : courses) {
                    if (course.getTeachers().contains(teacher)) {
                        ScheduledCoursePart scheduledCoursePart = scheduledMap.get(course);
                        int startTime = scheduledCoursePart.getStartTime().getValue();
                        int roomIdx = scheduledCoursePart.getRoomIndex().getValue();
                        Room assignedRoom = rooms.get(roomIdx);
                        
                        int slotsPerDay = MAX_SLOT_PER_DAY;
                        int dayIndex = startTime / slotsPerDay;
                        int timeSlot = startTime % slotsPerDay;             
                        DayOfWeek day = DayOfWeek.of(dayIndex + 1);
                        String dayName = getDayName(day);
                        String timeString = getTimeString(timeSlot);
                        
                        System.out.println(course.toString() + " : " + dayName + "  " + timeString + 
                                         " (slot " + startTime + ") - Room: " + assignedRoom.getName());
                    }
                }
            }
            
            // Room
            System.out.println("\n--- Timetable by room ---");
            for (Room room : rooms) {
                System.out.println("\nRoom: " + room.getName());
                for (Map.Entry<CoursePart, ScheduledCoursePart> entry : scheduledMap.entrySet()) {
                    CoursePart cp = entry.getKey();
                    ScheduledCoursePart scp = entry.getValue();
                    
                    if (scp.getRoomIndex().getValue() == rooms.indexOf(room)) {
                        int startTime = scp.getStartTime().getValue();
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
                        
                        System.out.println(cp.toString() + " : " + dayName + " " + timeString + 
                                         " (slot " + startTime + ") - Teacher: " + teacherNames);
                    }
                }
            }
        } else {
            System.out.println("UNSAT!");
        }

}
}