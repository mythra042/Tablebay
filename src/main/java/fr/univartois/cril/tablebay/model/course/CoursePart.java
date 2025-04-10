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

    public CoursePart( CourseType courseType, int duration) {
        this.type = courseType;
        this.slotDuration = duration;
		this.teachers = new ArrayList<>();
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
	
	public void addCompatibleRoom(Room room) {
		if (compatibleRooms == null) {
			compatibleRooms = new ArrayList<>();
		}
		compatibleRooms.add(room);
	}

	@Override
	public String toString() {
		return String.format("CoursePart{type=%s}", type);
	}
	
}
