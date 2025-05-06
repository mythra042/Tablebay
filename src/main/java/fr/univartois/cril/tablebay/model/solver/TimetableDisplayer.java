package fr.univartois.cril.tablebay.model.solver;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

            // Sort by start time before displaying
            teacherSessions.sort(Comparator.comparing(s -> s.getStartTime().getValue()));
            displaySessionsForTeacher(teacherSessions);
        }
    }

    /**
     * Displays session details for a specific teacher and course
     *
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
            
            // Build group string
            String groupsStr = getGroupsString(session);

            System.out.println(course + " - Session : " + day + " " + startTime + " - " + endTime +
                    " - Room: " + room.getName() +
                    " - Groups: " + groupsStr +
                    " (Duration: " + duration + " slots, " + (duration * 30) + " minutes)");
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
            String groupsStr = getGroupsString(part);

            System.out.println(cp + " - Session : " + day + " " + startTime + " - " + endTime +
                    " - Teacher: " + teacherName +
                    " - Groups: " + groupsStr +
                    " (Duration: " + duration + " slots, " + (duration * 30) + " minutes)");
        }
    }
    
    /**
     * Displays timetables for all student groups
     * For each group, shows all assigned course sessions with their time and room
     */
    public void displayGroupsTimetables(Map<StudentGroup, List<ScheduledCoursePart>> groupMap) {
        for (StudentGroup group : groupMap.keySet()) {
            System.out.println("\nGroup: " + group.getName() + " (" + group.getType() + ") timetable:");
            
            List<ScheduledCoursePart> groupSessions = groupMap.get(group);
            if (groupSessions != null && !groupSessions.isEmpty()) {
                // Sort by start time before displaying
                groupSessions.sort(Comparator.comparing(s -> s.getStartTime().getValue()));
                displaySessionsForGroup(group, groupSessions);
            } else {
                System.out.println("No sessions scheduled");
            }
        }
    }
    
    /**
     * Displays session details for a specific student group
     *
     * @param group The student group
     * @param sessions All sessions involving this group
     */
    private void displaySessionsForGroup(StudentGroup group, List<ScheduledCoursePart> sessions) {
        for (ScheduledCoursePart session : sessions) {
            CoursePart course = session.getCoursePart();
            int slot = session.getStartTime().getValue();
            Room room = rooms.get(session.getRoomIndex().getValue());
            int duration = course.getSlotDuration();
            String teacherName = course.getTeacher() != null ? course.getTeacher().getName() : "No teacher assigned";

            String startTime = getTimeString(slot % maxSlotPerDay);
            String endTime = getEndTimeString(slot % maxSlotPerDay, duration);
            String day = getDayName(DayOfWeek.of(slot / maxSlotPerDay + 1));

            System.out.println(course + " - Session : " + day + " " + startTime + " - " + endTime +
                    " - Room: " + room.getName() +
                    " - Teacher: " + teacherName +
                    " (Duration: " + duration + " slots, " + (duration * 30) + " minutes)");
        }
    }
    
    /**
     * Gets a formatted string of groups for a session
     * 
     * @param session The scheduled course part
     * @return A string containing the names of all groups in the session
     */
    private String getGroupsString(ScheduledCoursePart session) {
        StringBuilder groupsStr = new StringBuilder();
        List<StudentGroup> groups = session.getGroups();
        
        if (groups != null && !groups.isEmpty()) {
            // Utiliser un HashSet pour éliminer les doublons
            Set<StudentGroup> uniqueGroups = new HashSet<>(groups);
            List<StudentGroup> sortedUniqueGroups = new ArrayList<>(uniqueGroups);
            
            // Optionnel: Tri des groupes pour un affichage cohérent
            sortedUniqueGroups.sort(Comparator.comparing(StudentGroup::getName));
            
            int i = 0;
            for (StudentGroup group : sortedUniqueGroups) {
                groupsStr.append(group.getName());
                if (i < sortedUniqueGroups.size() - 1) {
                    groupsStr.append(", ");
                }
                i++;
            }
        } else {
            groupsStr.append("No groups assigned");
        }
        
        return groupsStr.toString();
    }
}