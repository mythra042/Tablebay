package fr.univartois.cril.tablebay.model.solver;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.model.room.Room;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import org.chocosolver.solver.variables.IntVar;

@Entity
public class ScheduledCoursePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private CoursePart coursePart;
    private int computedSlot;
    private int computedRoom;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "scheduled_course_part_room",
        joinColumns = @JoinColumn(name = "scheduled_course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "room_id")
    )
    private List<Room> compatibleRooms = new ArrayList<>();
    

    @Transient
    @JsonIgnore
    private IntVar startTime;

    @Transient
    @JsonIgnore
    private IntVar roomIndex;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "scheduled_course_part_student_group",
        joinColumns = @JoinColumn(name = "scheduled_course_part_id"),
        inverseJoinColumns = @JoinColumn(name = "student_group_id")
    )
    private List<StudentGroup> groups = new ArrayList<>();
    

    public ScheduledCoursePart() {
    }


    public ScheduledCoursePart(CoursePart coursePart, IntVar startTime, IntVar roomIndex,List<Room> compatibleRooms) {
        this.coursePart = coursePart;
        this.startTime = startTime;
        this.roomIndex = roomIndex;
        this.compatibleRooms = compatibleRooms;
        if (coursePart.getGroups() != null) {
            this.groups.addAll(coursePart.getGroups());
        }
    }

    public void finalizeValues() {
        if (startTime != null && roomIndex != null) {
            this.computedSlot = startTime.getValue();
            this.computedRoom = roomIndex.getValue();
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public CoursePart getCoursePart() {
        return coursePart;
    }

    public void setCoursePart(CoursePart coursePart) {
        this.coursePart = coursePart;
    }

    public int getComputedSlot() {
        return computedSlot;
    }

    public void setComputedSlot(int computedSlot) {
        this.computedSlot = computedSlot;
    }

    public int getComputedRoom() {
        return computedRoom;
    }

    public void setComputedRoom(int computedRoom) {
        this.computedRoom = computedRoom;
    }

    public IntVar getStartTime() {
        return startTime;
    }

    public IntVar getRoomIndex() {
        return roomIndex;
    }

    public Room getRoom() {
        int index = roomIndex.getValue();
        if (index >= 0 && index < compatibleRooms.size()) {
            return compatibleRooms.get(index);
        }
        return null;
    }
    public List<Room> getCompatibleRooms() {
        return compatibleRooms;
    }
    
    public List<StudentGroup> getGroups() {
        return groups;
    }
    

    public void addGroup(StudentGroup group) {
        this.groups.add(group);
    }

    public void addGroups(List<StudentGroup> groups) {
        this.groups.addAll(groups);
    }
    public boolean hasGroup(StudentGroup group) {
        return this.groups.contains(group);
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ScheduledCoursePart{");
        sb.append("coursePart=").append(coursePart);
        sb.append(", startTime=").append(startTime.isInstantiated() ? startTime.getValue() : "unassigned");
        sb.append(", roomIndex=").append(roomIndex.isInstantiated() ? roomIndex.getValue() : "unassigned");
        sb.append(", groups=").append(groups);
        sb.append('}');
        return sb.toString();
    }
}
