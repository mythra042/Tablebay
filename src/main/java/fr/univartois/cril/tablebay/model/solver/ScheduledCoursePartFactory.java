package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.util.ArrayList;
import java.util.List;

public class ScheduledCoursePartFactory {
    private final Model model;
    private final List<Room> rooms;
    private final int maxSlotsPerWeek;
    private final int maxSlotPerDay;
    private final List<Integer> blockedSlots;


    public ScheduledCoursePartFactory(Model model, List<Room> rooms, int maxSlotsPerWeek, int maxSlotPerDay, List<Integer> blockedSlots) {
        this.model = model;
        this.rooms = rooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
        this.maxSlotPerDay = maxSlotPerDay;
        this.blockedSlots = blockedSlots;
    }

    public List<ScheduledCoursePart> createScheduledCourseParts(CoursePart cp) {
        int nbSessions = cp.getNbSlots();
        List<ScheduledCoursePart> sessions = new ArrayList<>();

        for (int i = 0; i < nbSessions; i++) {
            String sessionId = cp.toString() + "_session" + (i + 1);
            List<Integer> validStartSlots = findValidStartSlots(cp);

            if (!validStartSlots.isEmpty()) {
                int[] domain = validStartSlots.stream().mapToInt(Integer::intValue).toArray();
                IntVar startTime = model.intVar("start_" + sessionId, domain);
                IntVar roomIndex = createRoomIndexVariable(cp, sessionId);
    
                ScheduledCoursePart scheduledPart = new ScheduledCoursePart(cp, startTime, roomIndex);
                sessions.add(scheduledPart);
            }
        }
        
        return sessions;
    }

    private List<Integer> findValidStartSlots(CoursePart cp) {
        List<Integer> validStartSlots = new ArrayList<>();
    
        for (int slot = 0; slot <= maxSlotsPerWeek - cp.getSlotDuration(); slot++) {
            boolean available = true;
    
            for (int offset = 0; offset < cp.getSlotDuration(); offset++) {
                int currentSlot = slot + offset;
    
                Teacher teacher = cp.getTeacher();
                boolean teacherUnavailable = (teacher != null && !teacher.isAvailableForCourse(currentSlot));
                boolean courseUnavailable = !cp.isAvailableForSlot(currentSlot, maxSlotPerDay);
                boolean blocked = blockedSlots.contains(currentSlot); // 🆕
    
                if (teacherUnavailable || courseUnavailable || blocked) {
                    available = false;
                    break;
                }
            }
    
            if (available) validStartSlots.add(slot);
        }
    
        return validStartSlots;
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
}
