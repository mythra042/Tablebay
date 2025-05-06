package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

import java.util.ArrayList;
import java.util.List;

public class ScheduledCoursePartFactory {
    private final Model model;
    private final List<Room> allRooms;
    private final int maxSlotsPerWeek;
    private final int maxSlotsPerDay;
    private final List<Integer> blockedSlots;

    /**
     * Creates a new factory for scheduled course parts
     * 
     * @param model The constraint solver model
     * @param allRooms List of all available rooms
     * @param maxSlotsPerWeek Maximum number of time slots in a week
     * @param maxSlotsPerDay Maximum number of time slots in a day
     * @param blockedSlots List of unavailable time slots
     */
    public ScheduledCoursePartFactory(Model model, List<Room> allRooms, int maxSlotsPerWeek, 
                                     int maxSlotsPerDay, List<Integer> blockedSlots) {
        this.model = model;
        this.allRooms = allRooms;
        this.maxSlotsPerWeek = maxSlotsPerWeek;
        this.maxSlotsPerDay = maxSlotsPerDay;
        this.blockedSlots = blockedSlots;
    }

    /**
     * Creates scheduled course parts for a course part
     * 
     * @param coursePart The course part to schedule
     * @return A list of scheduled course parts
     */
    public List<ScheduledCoursePart> createScheduledCourseParts(CoursePart coursePart) {
        List<ScheduledCoursePart> result = new ArrayList<>();
        
        // Get constraints for the course part
        Teacher teacher = coursePart.getTeacher();
        List<Room> compatibleRooms = getCompatibleRooms(coursePart);
        List<StudentGroup> groups = coursePart.getGroups();
        
        // Create one scheduled part for each required session
        for (int i = 0; i < coursePart.getNbSlots(); i++) {
            ScheduledCoursePart scheduledPart = createSingleScheduledPart(coursePart, teacher, compatibleRooms, i);
            
            // Add groups to the scheduled part
            if (groups != null && !groups.isEmpty()) {
                scheduledPart.addGroups(groups);
            }
            
            result.add(scheduledPart);
        }
        
        return result;
    }

    /**
     * Creates a single scheduled course part with appropriate constraints
     * 
     * @param coursePart The course part
     * @param teacher The teacher
     * @param compatibleRooms List of compatible rooms
     * @param sessionIndex Index of this session within the course part
     * @return A new ScheduledCoursePart
     */
    private ScheduledCoursePart createSingleScheduledPart(CoursePart coursePart, Teacher teacher, 
                                                        List<Room> compatibleRooms, int sessionIndex) {
        String varName = String.format("%s_S%d", coursePart.toString(), sessionIndex);
        
        IntVar startTime = model.intVar(varName + "_start", 0, maxSlotsPerWeek - 1);
        
        IntVar roomIndex = model.intVar(varName + "_room", 0, compatibleRooms.size() - 1);
        
        for (Integer blockedSlot : blockedSlots) {
            model.arithm(startTime, "!=", blockedSlot).post();
        }
        
        addCoursePartAvailabilityConstraints(coursePart, startTime);
        
        if (teacher != null) {
            addTeacherAvailabilityConstraints(teacher, startTime);
        }
        
        return new ScheduledCoursePart(coursePart, startTime, roomIndex, compatibleRooms);
    }

    /**
     * Gets the list of rooms compatible with this course part
     * 
     * @param coursePart The course part
     * @return List of compatible rooms
     */
    private List<Room> getCompatibleRooms(CoursePart coursePart) {
        List<Room> compatibleRooms = coursePart.getCompatibleRooms();
        
        // If no specific rooms are defined, use all available rooms
        if (compatibleRooms == null || compatibleRooms.isEmpty()) {
            return new ArrayList<>(allRooms);
        }
        
        return compatibleRooms;
    }

    /**
     * Adds constraints based on course part availability
     * 
     * @param coursePart The course part
     * @param startTime The start time variable
     */
    private void addCoursePartAvailabilityConstraints(CoursePart coursePart, IntVar startTime) {
        for (int slot = 0; slot < maxSlotsPerWeek; slot++) {
            if (!coursePart.isAvailableForSlot(slot, maxSlotsPerDay)) {
                model.arithm(startTime, "!=", slot).post();
            }
        }
    }

    /**
     * Adds constraints based on teacher availability
     * 
     * @param teacher The teacher
     * @param startTime The start time variable
     */
    private void addTeacherAvailabilityConstraints(Teacher teacher, IntVar startTime) {
        for (int slot = 0; slot < maxSlotsPerWeek; slot++) {
            if (!teacher.isAvailableForCourse(slot)) {
                model.arithm(startTime, "!=", slot).post();
            }
        }
    }
}