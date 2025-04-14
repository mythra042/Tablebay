package fr.univartois.cril.tablebay.model.course;

import java.util.ArrayList;
import java.util.List;

import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

public class CoursePart {
	
	private CourseType type;
	
	private int slotDuration;
	
	private int nbSlots;
	
	private List<Room> compatibleRooms;
	
	private List<Teacher> teachers;

    public CoursePart( CourseType courseType, int duration,int nbSlots) {
        this.type = courseType;
        this.slotDuration = duration;
		this.teachers = new ArrayList<>();
		this.nbSlots=nbSlots;
    }
	public List<Teacher> getTeachers() {
		return teachers;
	}
	
	public void setTeachers(List<Teacher> teachers) {
		this.teachers = teachers;
	}
	
	public int getSlotDuration() {
		return slotDuration;
	}

	public List<Room> getCompatibleRooms() {
		if (compatibleRooms == null) {
			compatibleRooms = new ArrayList<>();
		}
		return compatibleRooms;
	}
	
	public void setCompatibleRooms(List<Room> compatibleRooms) {
		this.compatibleRooms = compatibleRooms;
	}

	public int getNbSlots() {
		return nbSlots;
	}
	
	public void setNbSlots(int nbSlots) {
		this.nbSlots = nbSlots;
	}

	public CourseType getType() {
		return type;
	}
	public void addCompatibleRoom(Room room) {
		if (compatibleRooms == null) {
			compatibleRooms = new ArrayList<>();
		}
		compatibleRooms.add(room);
	}

	public boolean courseTypeMatches(CoursePart cp, CourseType type) {
		return cp.getType() == type;
	}
	@Override
	public String toString() {
		return String.format("CoursePart{type=%s}", type);
	}
	
}
