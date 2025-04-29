package fr.univartois.cril.tablebay.model.solver;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class TimetableDisplayer {
    private final List<Room> rooms;
    private final int maxSlotPerDay;

    public TimetableDisplayer(List<Room> rooms, int maxSlotPerDay) {
        this.rooms = rooms;
        this.maxSlotPerDay = maxSlotPerDay;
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
            default -> "Unknown Day";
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
     * Displays timetables for all teachers
     * For each teacher, shows all assigned course sessions with their time and room
     */
    public void displayTeachersTimetables(List<Teacher> teachers, List<CoursePart> courses,
                                          Map<CoursePart, List<ScheduledCoursePart>> coursePartsMap) {
        for (Teacher teacher : teachers) {
            System.out.println("\n" + teacher.getName() + "'s timetable:");
            List<ScheduledCoursePart> teacherSessions = new ArrayList<>();

            for (CoursePart course : courses) {
                if (course.getTeacher() != null && course.getTeacher().equals(teacher)) {
                    List<ScheduledCoursePart> sessions = coursePartsMap.get(course);
                    if (sessions != null) {
                        teacherSessions.addAll(sessions);
                    }
                }
            }

            // TRIER par heure de début avant d'afficher
            teacherSessions.sort(Comparator.comparing(s -> s.getStartTime().getValue()));
            displaySessionsForTeacher(teacherSessions);
        }
    }

    /**
     * Displays session details for a specific teacher and course
     *
     * @param course The course part to display sessions for
     * @param sessions The scheduled sessions of the course part
     */
    private void displaySessionsForTeacher(List<ScheduledCoursePart> sessions) {
        for (ScheduledCoursePart session : sessions) {
            CoursePart course = session.getCoursePart();
            int slot = session.getStartTime().getValue();
            Room room = rooms.get(session.getRoomIndex().getValue());
            int duration = course.getSlotDuration();

            String startTime = getTimeString(slot % maxSlotPerDay);
            String endTime = getEndTimeString(slot % maxSlotPerDay, duration);
            String day = getDayName(DayOfWeek.of(slot / maxSlotPerDay + 1));

            System.out.println(course + " - Session : " + day + " " + startTime + " - " + endTime +
                    " - Room: " + room.getName() +
                    " (Durée: " + duration + " créneaux, " + (duration * 30) + " minutes)");
        }
    }
    /**
     * Displays timetables for all rooms
     * For each room, shows all scheduled sessions with their time and teacher.
     */
    public void displayRoomsTimetables(List<ScheduledCoursePart> allScheduledParts) {
        for (Room room : rooms) {
            System.out.println("\nRoom: " + room.getName());
            List<ScheduledCoursePart> sessions = getRoomSessions(room, allScheduledParts);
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
    private List<ScheduledCoursePart> getRoomSessions(Room room, List<ScheduledCoursePart> allScheduledParts) {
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
            int duration = cp.getSlotDuration();

            String startTime = getTimeString(slot % maxSlotPerDay);
            String endTime = getEndTimeString(slot % maxSlotPerDay, duration);
            String day = getDayName(DayOfWeek.of(slot / maxSlotPerDay + 1));
            String teacherName = cp.getTeacher() != null ? cp.getTeacher().getName() : "No teacher assigned";

            System.out.println(cp + " - Session : " + day + " " + startTime + " - " + endTime +
                    " - Teacher: " + teacherName +
                    " (Durée: " + duration + " créneaux, " + (duration * 30) + " minutes)");
        }
    }
}
