package fr.univartois.cril.tablebay.model.course;

import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.slots.Availability;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.model.week.Week;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import java.time.DayOfWeek;

@Entity
public class CoursePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToMany
    @JoinTable(
        name = "parallel_course_parts",
        joinColumns = @JoinColumn(name = "course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "parallel_id")
    )
    private List<CoursePart> parallelCourseParts = new ArrayList<>();
    

    @Enumerated(EnumType.STRING)
    private CourseType type;

    @Enumerated(EnumType.STRING)
    private CoursePartOrder ordering;
    private int slotDuration;

    private int nbSlots;

    private boolean contiguous;


    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "course_part_room",
        joinColumns = @JoinColumn(name = "course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> compatibleRooms = new ArrayList<>();
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "course_part_group",
        joinColumns = @JoinColumn(name = "course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private List<StudentGroup> groups = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @ManyToOne
    private Course course;

    @ManyToOne
    private Week week;


    @Embedded
    private WeekAvailability availability = new WeekAvailability();
    
    // Default Constructor
    public CoursePart() {}

    public CoursePart(CourseType courseType, int duration, int nbSlots) {
        this.type = courseType;
        this.slotDuration = duration;
        this.nbSlots = nbSlots;
    }
    public CoursePart(CourseType courseType, int duration, int nbSlots,CoursePartOrder ordering) {
        this.type = courseType;
        this.slotDuration = duration;
        this.nbSlots = nbSlots;
        this.ordering=ordering;
    }
    public Long getId() {
        return id;
    }

    public CourseType getType() {
        return type;
    }

    public void setType(CourseType type) {
        this.type = type;
    }

    public int getSlotDuration() {
        return slotDuration;
    }

    public void setSlotDuration(int slotDuration) {
        this.slotDuration = slotDuration;
    }

    public Week getWeek() {
        return week;
    }
    
    public void setWeek(Week week) {
        this.week = week;
    }
    

    public int getNbSlots() {
        return nbSlots;
    }

    public void setNbSlots(int nbSlots) {
        this.nbSlots = nbSlots;
    }

    public List<Room> getCompatibleRooms() {
        return compatibleRooms;
    }

    public void setCompatibleRooms(List<Room> compatibleRooms) {
        this.compatibleRooms = compatibleRooms;
    }

    public void addCompatibleRoom(Room room) {
        this.compatibleRooms.add(room);
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public WeekAvailability getAvailability() {
            return availability;
        }
    
    public void setAvailability(WeekAvailability availability) {
        this.availability = availability;
    }

    public boolean isContiguous() {
        return contiguous;
    }

    public void setContiguous(boolean contiguous) {
        this.contiguous = contiguous;
    }

    public CoursePartOrder getOrder(){
        if(this.ordering==null){
            return CoursePartOrder.NONE;
        }
        else{
            return this.ordering;
        }
    }
    public void setOrder(CoursePartOrder ordering){
        this.ordering=ordering;
    }
    
    /**
     * Gets the set of student groups assigned to this course part
     * 
     * @return The set of student groups
     */
    public List<StudentGroup> getGroups() {
        return groups;
    }
    
    /**
     * Sets the student groups for this course part
     * 
     * @param groups The set of student groups
     */
    public void setGroups(List<StudentGroup> groups) {
        this.groups = groups;
    }
    
    /**
     * Adds a student group to this course part
     * 
     * @param group The student group to add
     */
    public void addGroup(StudentGroup group) {
        this.groups.add(group);
    }
    
    /**
     * Removes a student group from this course part
     * 
     * @param group The student group to remove
     * @return true if the group was removed, false if it wasn't present
     */
    public boolean removeGroup(StudentGroup group) {
        return this.groups.remove(group);
    }
    
    /**
     * Checks if this course part is available for a given slot index
     *
     * @param slotIndex The index of the slot to check
     * @param slotsPerDay The number of slots per day
     * @return true if available; false if unavailable or outside bounds
     * @throws IllegalArgumentException if the slot index is out of valid range
     */
    public boolean isAvailableForSlot(int slotIndex, int slotsPerDay) {
        if (availability == null) {
            return true;
        }
        
        if (slotIndex < 0 || slotIndex >= 7 * slotsPerDay) {
            throw new IllegalArgumentException("Invalid slot index: " + slotIndex);
        }

        DayOfWeek day = DayOfWeek.of((slotIndex / slotsPerDay) + 1);
        int indexInDay = slotIndex % slotsPerDay;

        var dayAvailability = availability.get(day);
        if (indexInDay >= dayAvailability.getAvailabilitySize()) {
            return false;
        }

        var slotAvailability = dayAvailability.getAvailability(indexInDay);
        return slotAvailability != Availability.UNAVAILABLE;
    }
    @Override
    public String toString() {
        return String.format("CoursePart{type=%s}", type);
    }
    public List<CoursePart> getParallelCourseParts() {
        return parallelCourseParts;
    }
    /**
     * Sets the list of parallel course parts for this course part.
     * Replaces the existing list with the provided list.
     *
     * @param parallelCourseParts the list of course parts that need to be taken in parallel with this course part
    */
    public void setParallelCourseParts(List<CoursePart> parallelCourseParts) {
        this.parallelCourseParts = parallelCourseParts;
    }

    /**
     * Adds a course part to the list of parallel course parts
     * This is a one-way relationship - the added course part will not automatically
     * have this course part added to its parallel list.
     *
     * @param coursePart the course part to add to the parallel course parts list
    */
    public void addParallelCoursePart(CoursePart coursePart) {
        if (!this.parallelCourseParts.contains(coursePart)) {
            this.parallelCourseParts.add(coursePart);
        }
    }
    
    /**
     * Adds a course part to the list of parallel course parts with a mutual relationship.
     *
     * @param coursePart the course part to establish a mutual parallel relationship with
    */
    public void addMutualParallelCoursePart(CoursePart coursePart) {
        if (!this.parallelCourseParts.contains(coursePart)) {
            this.parallelCourseParts.add(coursePart);
            if (!coursePart.getParallelCourseParts().contains(this)) {
                coursePart.addParallelCoursePart(this);
            }
        }
    }
}